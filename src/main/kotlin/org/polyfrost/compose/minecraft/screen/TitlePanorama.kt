package org.polyfrost.compose.minecraft.screen

//? if < 1.20.5 && > 1.8.9 {
/*import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.renderer.PanoramaRenderer
import org.polyfrost.compose.minecraft.mc.McResources

internal object TitlePanorama {
    private const val OVERLAY_WIDTH = 16
    private const val OVERLAY_HEIGHT = 128
    private val OVERLAY = McResources.location(McResources.DEFAULT_NAMESPACE, "textures/gui/title/background/panorama_overlay.png")

    private var renderer: PanoramaRenderer? = null

    @JvmStatic
    fun capture(screen: Screen?) {
        if (screen is TitleScreen) renderer = screen.panorama
    }

    fun draw(ctx: GuiGraphicsExtractor, width: Int, height: Int, tickDelta: Float) {
        val panorama = renderer ?: PanoramaRenderer(TitleScreen.CUBE_MAP).also { renderer = it }
        panorama.render(tickDelta, 1f)
        RenderSystem.enableBlend()
        ctx.blit(OVERLAY, 0, 0, width, height, 0f, 0f, OVERLAY_WIDTH, OVERLAY_HEIGHT, OVERLAY_WIDTH, OVERLAY_HEIGHT)
        RenderSystem.disableBlend()
    }
}
*///?}
