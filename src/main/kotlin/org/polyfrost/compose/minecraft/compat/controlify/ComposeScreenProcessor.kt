package org.polyfrost.compose.minecraft.compat.controlify

//? if controlify {
/*import androidx.compose.ui.geometry.Offset
import dev.isxander.controlify.Controlify
import dev.isxander.controlify.api.bind.InputBindingSupplier
import dev.isxander.controlify.bindings.ControlifyBindings
import dev.isxander.controlify.controller.ControllerEntity
import dev.isxander.controlify.controller.input.ControllerStateView
import dev.isxander.controlify.controller.input.GamepadInputs
import dev.isxander.controlify.screenop.ScreenProcessor
import dev.isxander.controlify.virtualmouse.VirtualMouseHandler
import java.util.Optional
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import org.polyfrost.compose.host.controller.ControllerButton
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.compose.host.controller.NavigationDirection
import org.polyfrost.compose.minecraft.screen.ComposeScreen
import org.polyfrost.compose.minecraft.screen.ScreenNavigator

internal class ComposeScreenProcessor(screen: ComposeScreen) : ScreenProcessor<ComposeScreen>(screen) {
    private class Direction(val binding: InputBindingSupplier, val dpad: Identifier, val direction: NavigationDirection)

    private val directions = listOf(
        Direction(ControlifyBindings.GUI_NAVI_UP, GamepadInputs.DPAD_UP_BUTTON, NavigationDirection.Up),
        Direction(ControlifyBindings.GUI_NAVI_DOWN, GamepadInputs.DPAD_DOWN_BUTTON, NavigationDirection.Down),
        Direction(ControlifyBindings.GUI_NAVI_LEFT, GamepadInputs.DPAD_LEFT_BUTTON, NavigationDirection.Left),
        Direction(ControlifyBindings.GUI_NAVI_RIGHT, GamepadInputs.DPAD_RIGHT_BUTTON, NavigationDirection.Right),
    )

    private val guide = ScreenGuide()

    override fun handleComponentNavOverride(controller: ControllerEntity): Boolean = false

    override fun handleComponentButtonOverride(controller: ControllerEntity): Boolean = false

    override fun handleComponentNavigation(controller: ControllerEntity) {
        ScreenNavigator.trackFromControlify(screen)
        val input = controller.input().orElse(null) ?: return
        val now = input.stateNow()
        val then = input.stateThen()
        val canRepeat = holdRepeatHelper.canNavigate()
        for (direction in directions) {
            val binding = direction.binding.onOrNull(controller)
            if (binding?.digitalNow() != true && !now.isButtonDown(direction.dpad)) continue
            val wasDown = binding?.digitalPrev() == true || then.isButtonDown(direction.dpad)
            if (wasDown && !canRepeat) return
            if (!wasDown) {
                holdRepeatHelper.reset()
                MixedInput.usedController()
            }
            if (ScreenNavigator.move(screen, direction.direction)) {
                holdRepeatHelper.onNavigate()
                input.notifyGuiPressOutputsOfNavigate()
            }
            return
        }
    }

    override fun handleButtons(controller: ControllerEntity) {
        val press = ControlifyBindings.GUI_PRESS.on(controller)
        val back = ControlifyBindings.GUI_BACK.on(controller)
        val pressed = press.guiPressed().get()
        val backPressed = back.guiPressed().get()
        val guarded = screen.swallowControllerPress(pressed || backPressed || press.digitalNow() || back.digitalNow())
        if (!guarded && pressed && !ComposeKeyboard.tryOpen(screen, controller)) screen.controllerPress()
        if (!guarded && backPressed) ScreenNavigator.back(screen) { playClackSound() }
        if (!guarded) {
            for (button in ComposeGuiBindings.ACTION_BUTTONS) {
                if (ComposeGuiBindings.justPressed(controller, button)) ScreenNavigator.press(screen, button)
            }
        }
        ScreenNavigator.scroll(screen, stickScroll(controller))
    }

    override fun handleTabNavigation(controller: ControllerEntity) {
        if (Controlify.instance().virtualMouseHandler().isVirtualMouseEnabled) return
        val state = controller.input().orElse(null)
        for (button in ComposeGuiBindings.TAB_BUTTONS) {
            val pressed = ComposeGuiBindings.justPressed(controller, button) ||
                state != null && fallbackTrigger(button, state.stateNow(), state.stateThen())
            if (!pressed || screen.controllerButton(button)) continue
            ScreenNavigator.cycleFocus(screen, button)
            return
        }
    }

    override fun render(
        controller: ControllerEntity,
        graphics: GuiGraphicsExtractor,
        tickDelta: Float,
        vmouse: Optional<VirtualMouseHandler>,
    ) {
        if (vmouse.isPresent || !Controllers.isActive || !controller.settings().generic.guide.showScreenGuides) return
        guide.draw(screen, graphics) { hints(controller) }
    }

    private fun hints(controller: ControllerEntity): List<Component> {
        val hints = ArrayList<Component>()
        hints += ScreenGuide.hint(ControlifyBindings.GUI_PRESS.inputGlyph(), ScreenGuide.SELECT)
        hints += ScreenGuide.hint(ControlifyBindings.GUI_BACK.inputGlyph(), ScreenGuide.BACK)
        for (hint in screen.controllerHints()) {
            val glyph = ComposeGuiBindings.glyph(controller, hint.button) ?: continue
            hints += ScreenGuide.hint(glyph, Component.literal(hint.label))
        }
        hints += ScreenGuide.hint(ControlifyBindings.GUI_SECONDARY_NAVI_DOWN.inputGlyph(), ScreenGuide.SCROLL)
        hints += ScreenGuide.hint(ControlifyBindings.VMOUSE_TOGGLE.inputGlyph(), ScreenGuide.CURSOR)
        return hints
    }

    private fun fallbackTrigger(button: ControllerButton, now: ControllerStateView, then: ControllerStateView): Boolean {
        if (ComposeGuiBindings.hasBinding(button)) return false
        val axis = when (button) {
            ControllerButton.LEFT_TRIGGER -> GamepadInputs.LEFT_TRIGGER_AXIS
            ControllerButton.RIGHT_TRIGGER -> GamepadInputs.RIGHT_TRIGGER_AXIS
            else -> return false
        }
        return now.getAxisState(axis) > TRIGGER_THRESHOLD && then.getAxisState(axis) <= TRIGGER_THRESHOLD
    }

    private fun stickScroll(controller: ControllerEntity): Offset {
        val x = ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).analogueNow() -
            ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).analogueNow()
        val y = ControlifyBindings.GUI_SECONDARY_NAVI_DOWN.on(controller).analogueNow() -
            ControlifyBindings.GUI_SECONDARY_NAVI_UP.on(controller).analogueNow()
        return Offset(x, y)
    }

    private companion object {
        const val TRIGGER_THRESHOLD = 0.5f
    }
}
*///?}
