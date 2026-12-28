package org.polyfrost.compose.minecraft.mc

import kotlin.jvm.optionals.getOrNull
import net.minecraft.client.Minecraft
import org.polyfrost.compose.render.PolyBitmap

//? if > 1.8.9 {
import net.minecraft.resources.Identifier
//?} else {
/*import java.nio.ByteBuffer
import javax.imageio.ImageIO
import javax.imageio.stream.MemoryCacheImageInputStream
import net.minecraft.server.packs.resources.ResourceManager
import net.ornithemc.osl.core.api.util.NamespacedIdentifier
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers
*///?}

internal object McResources {
    const val DEFAULT_NAMESPACE = "minecraft"

    fun namespace(id: String): String = if (':' in id) id.substringBefore(':') else DEFAULT_NAMESPACE

    fun path(id: String): String = id.substringAfter(':')

    //~ if = 1.8.9 ': Identifier' -> ': NamespacedIdentifier'
    fun location(namespace: String, path: String): Identifier =
        //? if = 1.8.9 {
        /*NamespacedIdentifiers.from(namespace, path)
        *///?} elif < 1.21 {
        /*Identifier(namespace, path)
        *///?} else
        Identifier.fromNamespaceAndPath(namespace, path)

    fun read(namespace: String, path: String): ByteArray? = runCatching {
        //~ if = 1.8.9 'Minecraft.getInstance().resourceManager' -> 'ResourceManager.client()'
        val manager = Minecraft.getInstance().resourceManager
        manager.getResource(location(namespace, path)).getOrNull()?.open()?.use { it.readAllBytes() }
    }.getOrNull()

    //? if > 1.8.9 {
    fun decode(bytes: ByteArray): PolyBitmap? = PolyBitmap.decode(bytes)
    //?} else {
    /*// The game loads its textures with getRGB, which brightens gray ones, so they have to look the same here.
    fun decode(bytes: ByteArray): PolyBitmap? {
        val image = runCatching { ImageIO.read(MemoryCacheImageInputStream(bytes.inputStream())) }.getOrNull() ?: return null
        val rgba = ByteBuffer.allocate(image.width * image.height * 4)
        for (argb in image.getRGB(0, 0, image.width, image.height, null, 0, image.width)) rgba.putInt(argb.rotateLeft(8))
        return PolyBitmap(image.width, image.height, rgba.array())
    }
    *///?}

    fun image(namespace: String, path: String): PolyBitmap? = read(namespace, path)?.let(::decode)

    fun crop(source: PolyBitmap, x: Int, y: Int, w: Int, h: Int): PolyBitmap? {
        if (w <= 0 || h <= 0 || x < 0 || y < 0 || x + w > source.width || y + h > source.height) return null
        if (x == 0 && y == 0 && w == source.width && h == source.height) return source
        val out = ByteArray(w * h * 4)
        for (row in 0 until h) System.arraycopy(source.pixels, ((y + row) * source.width + x) * 4, out, row * w * 4, w * 4)
        return PolyBitmap(w, h, out)
    }
}
