package org.polyfrost.compose.minecraft.compat.controlify

//? if controlify || controlify4 {
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import org.polyfrost.compose.host.controller.ControllerGuide
import org.polyfrost.compose.minecraft.platform.HostEvents
import org.polyfrost.compose.minecraft.screen.ComposeScreen

/** Draws the button guide. Collecting the hints walks the semantics tree, so the lines are kept until the next client tick. */
internal class ScreenGuide {
    private class Line(val text: MutableComponent, var width: Int)

    private var lines = emptyList<Line>()
    private var tick = -1L
    private var screenWidth = -1
    private var placement = ControllerGuide.Hidden

    fun draw(screen: ComposeScreen, graphics: GuiGraphicsExtractor, hints: () -> List<Component>) {
        val placement = screen.controllerGuide
        if (placement == ControllerGuide.Hidden) return
        val font = Minecraft.getInstance().font
        if (tick != HostEvents.tick || screenWidth != screen.width || this.placement != placement) {
            lines = wrap(hints(), screen.width - MARGIN * 2) { font.width(it) }
            tick = HostEvents.tick
            screenWidth = screen.width
            this.placement = placement
        }
        val top = placement == ControllerGuide.TopLeft || placement == ControllerGuide.TopRight
        lines.forEachIndexed { index, line ->
            val x = when (placement) {
                ControllerGuide.BottomCenter -> (screen.width - line.width) / 2
                ControllerGuide.BottomRight, ControllerGuide.TopRight -> screen.width - line.width - MARGIN
                else -> MARGIN
            }
            val row = if (top) index else lines.size - 1 - index
            val y = if (top) MARGIN + row * (font.lineHeight + LINE_GAP)
            else screen.height - MARGIN - font.lineHeight - row * (font.lineHeight + LINE_GAP)
            //? if >= 26.1 {
            graphics.text(font, line.text, x, y, -1, true)
            //?} else
            //graphics.drawString(font, line.text, x, y, -1, true)
        }
    }

    private fun wrap(hints: List<Component>, maxWidth: Int, width: (Component) -> Int): List<Line> {
        val lines = ArrayList<Line>()
        for (hint in hints) {
            val hintWidth = width(hint)
            val line = lines.lastOrNull()
            if (line != null && line.width + SPACING + hintWidth <= maxWidth) {
                line.text.append(GAP).append(hint)
                line.width += SPACING + hintWidth
            } else {
                lines += Line(Component.empty().append(hint), hintWidth)
            }
        }
        for (line in lines) line.width = width(line.text)
        return lines
    }

    companion object {
        private const val MARGIN = 4
        private const val LINE_GAP = 2
        private const val SPACING = 12

        private val GAP: Component = Component.literal("   ")

        val SELECT: Component = Component.translatableWithFallback("polycompose.controller.select", "Select")
        val BACK: Component = Component.translatable("gui.back")
        val SCROLL: Component = Component.translatableWithFallback("polycompose.controller.scroll", "Scroll")
        val CURSOR: Component = Component.translatableWithFallback("polycompose.controller.cursor", "Cursor")

        fun hint(glyph: Component, label: Component): Component = Component.empty().append(glyph).append(" ").append(label)
    }
}
//?}
