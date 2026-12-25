package org.polyfrost.compose.minecraft.mc

//? if < 1.21.4 {
/*//? if = 1.8.9 {
/^import java.awt.image.BufferedImage
^///?} else {
import com.mojang.blaze3d.platform.NativeImage
//?}

// A downloaded texture that keeps the head cut out of its image, since the image is gone once it's uploaded
internal interface HeadTexture {
    // the loader adds this interface even when the mixin didn't apply
    fun `polycompose$getHead`(): SkinHead? = null

    companion object {
        //? if = 1.8.9 {
        /^@JvmStatic
        fun read(image: BufferedImage): SkinHead? = McPlayerFaces.fromBuffered(image)?.let(McPlayerFaces::headOf)
        ^///?} else {
        @JvmStatic
        fun read(image: NativeImage): SkinHead? = McPlayerFaces.fromNative(image)?.let(McPlayerFaces::headOf)
        //?}
    }
}
*///?}
