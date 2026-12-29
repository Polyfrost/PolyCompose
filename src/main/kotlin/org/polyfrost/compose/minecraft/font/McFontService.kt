package org.polyfrost.compose.minecraft.font

import org.polyfrost.compose.minecraft.platform.BackgroundTasks
import org.polyfrost.compose.render.PolyFont
import org.polyfrost.compose.render.PolyGlyphPage
//? if >= 1.21.8 {
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import org.polyfrost.compose.host.ComposeHost
import org.polyfrost.compose.host.HostCallbacks
import org.polyfrost.compose.mc.McFontQueue
import org.polyfrost.compose.minecraft.platform.HostEvents
import org.polyfrost.compose.minecraft.render.blaze.BitmapTextures
import org.polyfrost.compose.render.FontManager
import org.polyfrost.compose.render.PolyBitmap
//?}

internal object McFontService {
    @JvmStatic
    fun init() {
        installEngines()
        //? if >= 1.21.8 {
        McResourceFont.initGlyphs()
        McFontQueue.measureWidth = { text, scale -> (gameFont()?.width(text) ?: 0) * scale }
        McFontQueue.measureLiteralWidth = { text, scale ->
            (gameFont()?.width(FormattedCharSequence.forward(text, Style.EMPTY)) ?: 0) * scale
        }
        HostEvents.onResourcesReloaded {
            FontManager.invalidateMetrics()
            HostCallbacks.each(ComposeHost.fontListeners, "fonts changed listener") { it.run() }
        }
        //?} else {
        /*McResourceFont.init()
        *///?}
    }

    //? if >= 1.21.8 {
    val hasGameFont: Boolean get() = gameFont() != null

    private fun gameFont(): Font? = Minecraft.getInstance()?.font

    //?}
    private fun installEngines() {
        PolyFont.engine = StbFonts
        PolyGlyphPage.rasterizer = StbFonts
        BackgroundTasks.submit(StbFonts::warmEmoji)
        //? if >= 1.21.8
        PolyBitmap.decoder = BitmapTextures.decoder
    }
}
