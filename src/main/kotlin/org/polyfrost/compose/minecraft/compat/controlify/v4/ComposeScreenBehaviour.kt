package org.polyfrost.compose.minecraft.compat.controlify.v4

//? if controlify4 {
import dev.isxander.controlify.api.action.ActionAccessor
import dev.isxander.controlify.api.action.BuiltinActions
import dev.isxander.controlify.api.controller.Controller
import dev.isxander.controlify.api.gui.font.ActionGlyphs
import dev.isxander.controlify.api.screenop.ScreenBehaviour
import dev.isxander.controlify.api.screenop.ScreenContext
import dev.isxander.controlify.api.screenop.SnapPoint
import dev.isxander.controlify.impl.controller.ControllerImpl
import java.util.function.Consumer
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import org.polyfrost.compose.host.controller.ControllerButton
import org.polyfrost.compose.host.controller.ControllerGuide
import org.polyfrost.compose.host.controller.NavigationDirection
import org.polyfrost.compose.minecraft.compat.controlify.ControllerBridge
import org.polyfrost.compose.minecraft.screen.ComposeScreen
import org.polyfrost.compose.minecraft.screen.ScreenNavigator

internal class ComposeScreenBehaviour(private val context: ScreenContext<out ComposeScreen>) : ScreenBehaviour {
    private class Direction(val action: ActionAccessor, val direction: NavigationDirection) {
        var held = false
    }

    private val directions = listOf(
        Direction(BuiltinActions.GUI_NAVI_UP, NavigationDirection.Up),
        Direction(BuiltinActions.GUI_NAVI_DOWN, NavigationDirection.Down),
        Direction(BuiltinActions.GUI_NAVI_LEFT, NavigationDirection.Left),
        Direction(BuiltinActions.GUI_NAVI_RIGHT, NavigationDirection.Right),
    )

    private val screen: ComposeScreen
        get() = context.screen()

    override fun handleNavigation(controller: Controller, next: Runnable) {
        if (!context.isVirtualMouseEnabled) {
            ScreenNavigator.trackFromControlify(screen)
            navigate(controller)
            switchTabs(controller)
        }
        next.run()
    }

    private fun navigate(controller: Controller) {
        val wasHeld = directions.map { it.held }
        for (direction in directions) direction.held = direction.action.on(controller).latch().isLatchActive
        for ((i, direction) in directions.withIndex()) {
            if (!direction.action.on(controller).pulse().consumeAllPulses()) continue
            if (!wasHeld[i]) MixedInput.usedController()
            if (ScreenNavigator.move(screen, direction.direction)) context.notifyNavigation(controller)
            return
        }
    }

    private fun switchTabs(controller: Controller) {
        for (button in ComposeGuiActions.TAB_BUTTONS) {
            if (!ComposeGuiActions.justPressed(controller, button) || screen.controllerButton(button)) continue
            ScreenNavigator.cycleFocus(screen, button)
            return
        }
    }

    override fun handleInteraction(controller: Controller, next: Runnable) {
        if (context.isVirtualMouseEnabled) interactCursor(controller) else interact(controller)
        next.run()
    }

    private fun interactCursor(controller: Controller) {
        val back = BuiltinActions.GUI_BACK.on(controller)
        val backPressed = back.pulse().consumeAllPulses()
        if (!screen.swallowControllerPress(backPressed || back.latch().isLatchActive) && backPressed) back()
    }

    private fun back() {
        ScreenNavigator.back(screen) { context.playClickSound() }
    }

    private fun interact(controller: Controller) {
        val press = BuiltinActions.GUI_PRESS.on(controller)
        val back = BuiltinActions.GUI_BACK.on(controller)
        val pressed = press.pulse().consumeAllPulses()
        val backPressed = back.pulse().consumeAllPulses()
        val guarded = screen.swallowControllerPress(pressed || backPressed || press.latch().isLatchActive || back.latch().isLatchActive)
        if (!guarded && pressed && !ComposeKeyboard.tryOpen(screen, controller)) screen.controllerPress()
        if (!guarded && backPressed) back()
        if (!guarded) {
            for (button in ComposeGuiActions.ACTION_BUTTONS) {
                if (ComposeGuiActions.justPressed(controller, button)) ScreenNavigator.press(screen, button)
            }
        }
        ScreenNavigator.scroll(screen, ComposeGuiActions.scroll(controller))
    }

    override fun collectSnapPoints(output: Consumer<SnapPoint>, next: Runnable) {
        ControllerBridge.collectSnapPoints(screen) { (it as? SnapPoint)?.let(output::accept) }
        next.run()
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, tickDelta: Float, controller: Controller, next: Runnable) {
        next.run()
        if (context.isVirtualMouseEnabled || !showScreenGuides(controller)) return
        val placement = screen.controllerGuide
        if (placement == ControllerGuide.Hidden) return
        val font = Minecraft.getInstance().font
        val hints = ArrayList<Component>()
        hints += hint(ActionGlyphs.action(BuiltinActions.GUI_PRESS), SELECT)
        hints += hint(ActionGlyphs.action(BuiltinActions.GUI_BACK), BACK)
        for (hint in screen.controllerHints()) {
            val glyph = ComposeGuiActions.glyph(controller, hint.button) ?: continue
            hints += hint(glyph, Component.literal(hint.label))
        }
        ComposeGuiActions.scrollDown?.let { hints += hint(ActionGlyphs.action(it), SCROLL) }
        hints += hint(ActionGlyphs.action(VMOUSE_TOGGLE), CURSOR)
        val lines = wrap(hints, screen.width - GUIDE_MARGIN * 2) { font.width(it) }
        val top = placement == ControllerGuide.TopLeft || placement == ControllerGuide.TopRight
        lines.forEachIndexed { index, line ->
            val width = font.width(line)
            val x = when (placement) {
                ControllerGuide.BottomCenter -> (screen.width - width) / 2
                ControllerGuide.BottomRight, ControllerGuide.TopRight -> screen.width - width - GUIDE_MARGIN
                else -> GUIDE_MARGIN
            }
            val row = if (top) index else lines.size - 1 - index
            val y = if (top) GUIDE_MARGIN + row * (font.lineHeight + GUIDE_LINE_GAP)
            else screen.height - GUIDE_MARGIN - font.lineHeight - row * (font.lineHeight + GUIDE_LINE_GAP)
            graphics.text(font, line, x, y, -1, true)
        }
    }

    private fun showScreenGuides(controller: Controller): Boolean {
        if (guideSettingBroken) return true
        return try {
            (controller as? ControllerImpl)?.settings()?.generic?.guide?.showScreenGuides ?: true
        } catch (_: LinkageError) {
            guideSettingBroken = true
            true
        }
    }

    private fun hint(glyph: Component, label: Component): Component = Component.empty().append(glyph).append(" ").append(label)

    private fun wrap(hints: List<Component>, maxWidth: Int, width: (Component) -> Int): List<Component> {
        val lines = ArrayList<MutableComponent>()
        var current: MutableComponent? = null
        var currentWidth = 0
        for (hint in hints) {
            val hintWidth = width(hint)
            val line = current
            if (line != null && currentWidth + GUIDE_SPACING + hintWidth <= maxWidth) {
                line.append(GAP).append(hint)
                currentWidth += GUIDE_SPACING + hintWidth
            } else {
                current = Component.empty().append(hint).also { lines += it }
                currentWidth = hintWidth
            }
        }
        return lines
    }

    private companion object {
        const val GUIDE_MARGIN = 4
        const val GUIDE_LINE_GAP = 2
        const val GUIDE_SPACING = 12

        @Volatile
        var guideSettingBroken = false

        val VMOUSE_TOGGLE: Identifier = Identifier.fromNamespaceAndPath("controlify", "vmouse_toggle")

        val SELECT: Component = Component.translatableWithFallback("polycompose.controller.select", "Select")
        val BACK: Component = Component.translatable("gui.back")
        val SCROLL: Component = Component.translatableWithFallback("polycompose.controller.scroll", "Scroll")
        val CURSOR: Component = Component.translatableWithFallback("polycompose.controller.cursor", "Cursor")
        val GAP: Component = Component.literal("   ")
    }
}
//?}
