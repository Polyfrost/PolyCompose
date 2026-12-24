package org.polyfrost.compose.minecraft.mc

//? if >= 26.4 {
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.resources.Identifier

/**
 * CPU copies of the heads of skins, which 26.4 doesn't keep once a texture is uploaded.
 * Vanilla downloads are copied when they finish. Mods that register their own skin textures call [register] with the
 * same location first. Copies are kept for the session like vanilla.
 */
object SkinHeads {
    private val heads = HashMap<Identifier, SkinHead>()

    @JvmStatic
    fun register(location: Identifier, image: NativeImage) {
        val head = McPlayerFaces.fromNative(image)?.let(McPlayerFaces::headOf) ?: return
        synchronized(heads) { heads[location] = head }
        McPlayerFaces.skinDownloaded(location.toString())
    }

    internal fun get(location: Identifier): SkinHead? = synchronized(heads) { heads[location] }
}
//?}
