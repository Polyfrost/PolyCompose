@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.minecraft.screen

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.FrameRecomposer
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.scene.CanvasLayersComposeScene
import androidx.compose.ui.scene.ComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CoroutineExceptionHandler
import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.host.ComposeOptions
import org.polyfrost.compose.minecraft.PolyComposeClient

private class SceneMotionScale(private val options: ComposeOptions) : MotionDurationScale {
    override val scaleFactor: Float get() = options.animationScale
}

internal class SceneHandle private constructor(
    val scene: ComposeScene,
    val recomposer: FrameRecomposer,
    private val failure: AtomicReference<Throwable?>,
    private val dispatcher: SceneDispatcher,
) : AutoCloseable {
    var closed = false
        private set

    private var appliedW = -1
    private var appliedH = -1
    private var appliedDensity = 0f

    fun runQueued() = dispatcher.runQueued()

    fun rethrow() {
        // A failed effect only reaches the handler through queued work
        runQueued()
        failure.get()?.let { throw it }
    }

    inline fun <T> guard(input: Boolean, onFailure: (SceneFailure) -> Unit, block: () -> T): T? {
        runQueued()
        val failedBefore = failure.get() != null
        return try {
            val result = block()
            rethrow()
            result
        } catch (t: Throwable) {
            runQueued()
            // a failed recomposition is only recorded, and can make the layout after it throw as well
            onFailure(SceneFailure(failure.get() ?: t, input && !failedBefore))
            null
        }
    }

    fun resize(w: Int, h: Int, density: Float): Boolean {
        if (w == appliedW && h == appliedH && density == appliedDensity) return false
        scene.density = Density(density)
        scene.size = IntSize(w, h)
        appliedW = w
        appliedH = h
        appliedDensity = density
        return true
    }

    override fun close() {
        closed = true
        OpenScenes.remove(this)
        try {
            scene.close()
        } catch (t: Throwable) {
            LOGGER.debug("Ignoring failure while closing a Compose scene", t)
        }
        try {
            recomposer.close()
        } catch (t: Throwable) {
            LOGGER.debug("Ignoring failure while closing a Compose recomposer", t)
        }
        try {
            runQueued()
        } catch (t: Throwable) {
            LOGGER.debug("Ignoring failure in the last work of a Compose scene", t)
        }
    }

    companion object {
        private val LOGGER = LogManager.getLogger("PolyCompose/Scene")

        fun create(
            platformContext: PlatformContext,
            options: ComposeOptions,
            invalidate: () -> Unit,
            onRecompose: () -> Unit,
        ): SceneHandle {
            PolyComposeClient.start()
            val failure = AtomicReference<Throwable?>()
            val handler = CoroutineExceptionHandler { _, t -> failure.compareAndSet(null, t) }
            val dispatcher = SceneDispatcher()
            val recomposer = FrameRecomposer(dispatcher + handler + SceneMotionScale(options), onRecompose)
            val scene = try {
                CanvasLayersComposeScene(
                    frameRecomposer = recomposer,
                    platformContext = platformContext,
                    invalidateLayout = invalidate,
                    invalidateDraw = invalidate,
                )
            } catch (t: Throwable) {
                runCatching { recomposer.close() }.exceptionOrNull()?.let(t::addSuppressed)
                throw t
            }
            return SceneHandle(scene, recomposer, failure, dispatcher).also(OpenScenes::add)
        }
    }
}
