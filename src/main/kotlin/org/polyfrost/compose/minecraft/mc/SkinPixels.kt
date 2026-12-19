package org.polyfrost.compose.minecraft.mc

//? if >= 26.4 {
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.resources.Identifier
import org.polyfrost.compose.render.PolyBitmap

/**
 * CPU copies of downloaded skins, which 26.4 doesn't keep once a texture is uploaded.
 * A copy is taken when the download finishes and dropped when the game releases the texture.
 */
object SkinPixels {
    private const val SKIN_PATH_PREFIX = "skins/"

    private val copies = HashMap<Identifier, PolyBitmap>()

    @JvmStatic
    fun register(location: Identifier, image: NativeImage) {
        if (!location.path.startsWith(SKIN_PATH_PREFIX)) return
        val bitmap = McPlayerFaces.fromNative(image) ?: return
        synchronized(copies) { copies[location] = bitmap }
        McPlayerFaces.skinDownloaded(location.toString())
    }

    @JvmStatic
    fun release(location: Identifier) {
        synchronized(copies) { copies.remove(location) }
    }

    @JvmStatic
    fun releaseAll() {
        synchronized(copies) { copies.clear() }
    }

    internal fun get(location: Identifier): PolyBitmap? = synchronized(copies) { copies[location] }
}
//?}
