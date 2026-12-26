package org.polyfrost.compose.minecraft.render

//? if >= 1.21.5 && < 26.1 {
/*import com.mojang.blaze3d.systems.GpuDevice
import com.mojang.blaze3d.textures.GpuTexture
//? if neoforge {
/^import net.neoforged.neoforge.client.blaze3d.validation.ValidationGpuDevice
import net.neoforged.neoforge.client.blaze3d.validation.ValidationGpuTexture

internal fun GpuDevice.unwrapped(): GpuDevice = if (this is ValidationGpuDevice) realDevice else this

internal fun GpuTexture.unwrapped(): GpuTexture = if (this is ValidationGpuTexture) realTexture else this
^///?} else {
internal fun GpuDevice.unwrapped(): GpuDevice = this

internal fun GpuTexture.unwrapped(): GpuTexture = this
//?}
*///?}
