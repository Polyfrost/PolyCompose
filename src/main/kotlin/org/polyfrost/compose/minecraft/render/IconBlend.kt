package org.polyfrost.compose.minecraft.render

//? if = 1.8.9 {
/*import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.opengl.GL11

/^* Blending for item icons drawn into a transparent target, where see-through layers must add to the alpha below them. ^/
object IconBlend {
    @JvmField
    var active = false

    @JvmStatic
    fun apply() {
        forceNextBlendChange()
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
    }

    private fun forceNextBlendChange() = reset()

    fun reset() {
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
    }
}
*///?}
