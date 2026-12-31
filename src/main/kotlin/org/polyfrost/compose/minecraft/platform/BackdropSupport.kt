package org.polyfrost.compose.minecraft.platform

import org.polyfrost.compose.minecraft.render.gl.GlEffects
import org.polyfrost.compose.minecraft.render.gl.GlHost

object BackdropSupport {
    internal var pipelineFailed = false

    @JvmStatic
    val isAvailable: Boolean
        get() = unavailableReason == null

    @JvmStatic
    val unavailableReason: String?
        get() = when {
            GlHost.vanillaPipeline -> "VulkanMod replaces the GUI pipeline"
            pipelineFailed || GlEffects.unavailable -> "Backdrop effects failed on this graphics driver"
            else -> null
        }
}
