package org.polyfrost.compose.minecraft.hud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.lifecycle.Lifecycle.State
import java.util.concurrent.atomic.AtomicInteger
import org.polyfrost.compose.host.ComposeOptions
import org.polyfrost.compose.minecraft.platform.HostEvents
import org.polyfrost.compose.minecraft.platform.McWindow
import org.polyfrost.compose.minecraft.platform.RenderThread
import org.polyfrost.compose.minecraft.screen.SceneOwner
import org.polyfrost.compose.minecraft.screen.positiveOrOne

//? if > 1.8.9 {
import net.minecraft.client.gui.GuiGraphicsExtractor
//?}

open class HudLayer(
    val id: String,
    val options: ComposeOptions = ComposeOptions.Default,
    private val content: @Composable () -> Unit,
) : AutoCloseable {

    var visible: Boolean = true
        set(value) {
            field = value
            if (!value) RenderThread.execute(::stopInput)
        }

    var acceptsInput: Boolean = true
        set(value) {
            field = value
            if (!value) RenderThread.execute(::stopInput)
        }

    var scale: Float = 1f

    var isolated: Boolean = false

    var order: Int = REGISTRATIONS.getAndIncrement()

    val density: Float
        get() = hudBaseDensity() * scaleFactor

    val pixelRatio: Float
        get() = try {
            positiveOrOne(McWindow.pixelRatio())
        } catch (_: Throwable) {
            1f
        }

    internal val scaleFactor: Float
        get() {
            val scale = scale
            return if (scale > 0f && scale.isFinite()) scale else 1f
        }

    private var resolvedSharedScene: SharedHudScene? = null

    internal val sharedScene: SharedHudScene
        get() = resolvedSharedScene ?: SharedHudScene.of(options).also { resolvedSharedScene = it }

    internal var owner = SceneOwner()
        private set
    private var drawnFrame = 0L

    internal val slot = HudSlot(this, order)
    private var isolatedScene: IsolatedHudScene? = null

    @Volatile
    private var closed = false
    private var warnedClosed = false

    internal val ownerName: String
        get() = if (javaClass == HudLayer::class.java) content.javaClass.name else javaClass.name

    internal var drawSeq = 0L
        private set

    @Composable
    // open API method; renaming it would break subclasses
    @Suppress("ComposableNaming")
    protected open fun decorate(content: @Composable () -> Unit) {
        options.Decorate(this, content)
    }

    private val placedContent = movableContentOf { decorate { content() } }

    @Composable
    internal fun LayerContent() {
        placedContent()
    }

    //? if > 1.8.9 {
    fun draw(graphics: GuiGraphicsExtractor): Boolean {
        if (!drawable()) return false
        drawSeq = HudInput.nextDrawSeq()
        val joined = joinShared()
        if (!resume()) return false
        return if (joined) sharedScene.draw(slot, graphics) else isolatedScene().draw(graphics)
    }
    //?} else {
    /*
    fun draw(): Boolean {
        if (!drawable()) return false
        drawSeq = HudInput.nextDrawSeq()
        val joined = joinShared()
        if (!resume()) return false
        return if (joined) sharedScene.draw(slot) else isolatedScene().draw()
    }
    *///?}

    override fun close() {
        closed = true
        RenderThread.execute {
            owner.close {
                closeIsolated()
                sharedScene.detach(slot)
            }
        }
    }

    internal fun replaceOwner(): SceneOwner {
        val failed = owner
        owner = failed.afterFailure()
        return failed
    }

    private fun resume(): Boolean {
        drawnFrame = HostEvents.frame
        if (owner.state == State.RESUMED) return true
        HudWatch.add(this)
        return moveOwner(State.RESUMED)
    }

    internal fun pauseIfIdle(now: Long): Boolean {
        val drawn = HostEvents.frame - drawnFrame <= IDLE_FRAMES || now - slot.calledAt < HudPointer.INPUT_STALE_NANOS
        if (visible && !closed && drawn) return false
        stopInput()
        moveOwner(State.CREATED)
        return true
    }

    private fun moveOwner(state: State): Boolean =
        try {
            owner.moveTo(state)
            true
        } catch (t: Throwable) {
            if (slot.attached) sharedScene.fail(t) else isolatedScene().fail(t)
            false
        }

    private fun drawable(): Boolean {
        if (closed) {
            if (!warnedClosed) {
                warnedClosed = true
                HudSceneBase.LOGGER.warn("HUD layer '{}' ({}) was drawn after close(); the draw was skipped", id, ownerName)
            }
            return false
        }
        if (!RenderThread.check(this, "HudLayer.draw")) return false
        slot.calledAt = System.nanoTime()
        return visible
    }

    private fun joinShared(): Boolean {
        val join = shared && !isolated && probationOver() && sharedScene.admit(slot)
        if (join) closeIsolated() else sharedScene.detach(slot)
        return join
    }

    private fun probationOver(): Boolean {
        val until = slot.probationUntil
        if (until == 0L) return true
        if (System.nanoTime() - until < 0 || isolatedScene?.failing == true) return false
        slot.probationUntil = 0L
        return true
    }

    private fun isolatedScene(): IsolatedHudScene = isolatedScene ?: IsolatedHudScene(this).also { isolatedScene = it }

    private fun closeIsolated() {
        val scene = isolatedScene ?: return
        isolatedScene = null
        scene.close()
    }

    internal val inputTarget: HudInputTarget?
        get() = if (slot.attached) sharedScene else isolatedScene

    private fun stopInput() {
        val isolated = isolatedScene
        isolated?.stopInput()
        if (isolated?.textFocused == true) isolated.releaseFocus()
        if (slot.attached && slot.hasFocus && sharedScene.textFocused) sharedScene.releaseFocus()
    }

    internal val takingInput: Boolean
        get() = visible && acceptsInput && inputTarget?.takingInput == true

    interface InputScreen

    companion object {
        private val REGISTRATIONS = AtomicInteger()
        private const val IDLE_FRAMES = 5L

        @JvmStatic
        internal var shared: Boolean = System.getProperty("polycompose.hud.shared")?.toBoolean() ?: true
    }
}
