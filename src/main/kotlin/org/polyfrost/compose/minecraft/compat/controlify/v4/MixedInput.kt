package org.polyfrost.compose.minecraft.compat.controlify.v4

//? if controlify4 {
import dev.isxander.controlify.api.InputMode
import dev.isxander.controlify.api.controller.Controller
import dev.isxander.controlify.api.screenop.ScreenContext
import net.minecraft.client.Minecraft
import org.polyfrost.compose.host.ComposeHost
import org.polyfrost.compose.host.GameInputLayer
import org.polyfrost.compose.host.KeyState
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.compose.minecraft.platform.McScreens
import org.polyfrost.compose.minecraft.platform.McWindow

internal object MixedInput : GameInputLayer {
    private const val GRACE_TICKS = 10

    private var mode: InputMode = InputMode.KEYBOARD_MOUSE
    private var observer: AutoCloseable? = null
    private var quietTicks = 0
    private var cursorX = Double.NaN
    private var cursorY = Double.NaN
    private var cursorScreen: Any? = null
    private var pressed = false
    private val presses = ControllerInputs.Presses(ControllerInputs.ACTIVE_THRESHOLD)

    @Volatile
    var screen: ScreenContext<*>? = null

    override val order: Int
        get() = Int.MAX_VALUE

    override fun consumeKey(key: Int, state: KeyState): Boolean {
        if (state == KeyState.Pressed) usedKeyboardMouse()
        return false
    }

    override fun consumeButton(button: Int, pressed: Boolean): Boolean {
        if (pressed && pointerIsReal()) usedKeyboardMouse()
        return false
    }

    override fun consumeScroll(x: Double, y: Double): Boolean {
        if (pointerIsReal()) usedKeyboardMouse()
        return false
    }

    fun onModeChanged(mode: InputMode) {
        this.mode = mode
        Controllers.reportActive(mode.isController)
        if (mode == InputMode.MIXED) {
            quietTicks = 0
            rebaseCursor()
            if (observer == null) observer = ComposeHost.addGameInput(this)
        } else {
            observer?.close()
            observer = null
        }
    }

    fun notePresses(controller: Controller) {
        val tapped = presses.drain(controller).isNotEmpty()
        if (!tapped || mode != InputMode.MIXED || !McWindow.isActive()) return
        pressed = true
        quietTicks = 0
        Controllers.reportActive(true)
    }

    fun onControllerUpdate(controller: Controller) {
        notePresses(controller)
        val pressed = this.pressed
        this.pressed = false
        if (mode != InputMode.MIXED) return
        if (pressed || McWindow.isActive() && ControllerInputs.activeInputs(controller).isNotEmpty()) {
            quietTicks = 0
        } else if (quietTicks < GRACE_TICKS) {
            quietTicks++
        }
        val moved = cursorMoved()
        if (pressed) {
            Controllers.reportActive(true)
        } else if (moved && pointerIsReal()) {
            usedKeyboardMouse()
        }
    }

    private fun usedKeyboardMouse() {
        if (mode != InputMode.MIXED) return
        pressed = false
        presses.clear()
        Controllers.reportActive(false)
    }

    private fun pointerIsReal(): Boolean = quietTicks >= GRACE_TICKS || screen?.isVirtualMouseEnabled != true

    private fun cursorMoved(): Boolean {
        val current = McScreens.current()
        val mouse = Minecraft.getInstance().mouseHandler
        //? if >= 26.4 {
        val x = mouse.xpos
        val y = mouse.ypos
        //?} else {
        /*val x = mouse.xpos()
        val y = mouse.ypos()
        *///?}
        val moved = current === cursorScreen && !cursorX.isNaN() && (x != cursorX || y != cursorY)
        cursorScreen = current
        cursorX = x
        cursorY = y
        return moved
    }

    private fun rebaseCursor() {
        cursorScreen = McScreens.current()
        cursorX = Double.NaN
        cursorY = Double.NaN
    }
}
//?}
