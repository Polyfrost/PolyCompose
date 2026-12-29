package org.polyfrost.compose.render

import com.twelvemonkeys.imageio.plugins.bmp.ICOImageReaderSpi
import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi
import org.jetbrains.annotations.ApiStatus
import java.awt.color.ColorSpace
import java.awt.image.BufferedImage
import java.awt.image.ComponentColorModel
import java.awt.image.Raster
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import javax.imageio.spi.IIORegistry
import javax.imageio.stream.MemoryCacheImageInputStream

public class PolyBitmap(public val width: Int, public val height: Int, public val pixels: ByteArray) {
    init {
        require(width > 0 && height > 0 && pixels.size.toLong() == width.toLong() * height * 4) { "bad bitmap ${width}x$height, ${pixels.size} bytes" }
    }

    @get:ApiStatus.Internal
    public var lineage: Any? = null
        internal set

    public fun interface Decoder {
        public fun decode(bytes: ByteArray): PolyBitmap?
    }

    public companion object {
        private val awtDecoder = Decoder { bytes -> runCatching { ImageIO.read(MemoryCacheImageInputStream(ByteArrayInputStream(bytes)))?.let(::fromAwt) }.getOrNull() }

        @JvmStatic
        public var decoder: Decoder = awtDecoder

        @JvmStatic
        public fun decode(bytes: ByteArray): PolyBitmap? = decoder.decode(bytes) ?: if (decoder !== awtDecoder) awtDecoder.decode(bytes) else null

        @JvmStatic
        public fun registerImageReaders() {
            val registry = IIORegistry.getDefaultInstance()
            registry.registerServiceProvider(WebPImageReaderSpi())
            registry.registerServiceProvider(ICOImageReaderSpi())
        }

        @JvmStatic
        public fun fromResource(path: String, loader: ClassLoader? = null): PolyBitmap? =
            ((loader ?: PolyBitmap::class.java.classLoader)?.getResourceAsStream(path) ?: PolyBitmap::class.java.getResourceAsStream(path))
                ?.use { decode(it.readBytes()) }

        @JvmStatic
        public fun fromAwt(img: BufferedImage): PolyBitmap {
            val w = img.width
            val h = img.height
            val model = img.colorModel
            if (model is ComponentColorModel && model.colorSpace.type == ColorSpace.TYPE_GRAY && !model.isAlphaPremultiplied) {
                return fromGray(img.raster, model.getComponentSize(0), w, h)
            }
            val argb = img.getRGB(0, 0, w, h, null, 0, w)
            val px = ByteArray(w * h * 4)
            for (i in argb.indices) {
                val c = argb[i]
                px[i * 4] = (c shr 16).toByte(); px[i * 4 + 1] = (c shr 8).toByte(); px[i * 4 + 2] = c.toByte(); px[i * 4 + 3] = (c ushr 24).toByte()
            }
            return PolyBitmap(w, h, px)
        }

        // Java treats gray as linear light, so getRGB returns brighter colors than the file has.
        private fun fromGray(raster: Raster, bits: Int, w: Int, h: Int): PolyBitmap {
            val samples = raster.getSamples(0, 0, w, h, 0, null as IntArray?)
            val px = ByteArray(w * h * 4)
            for (i in samples.indices) {
                val c = (samples[i] shr (bits - 8)).toByte()
                px[i * 4] = c; px[i * 4 + 1] = c; px[i * 4 + 2] = c; px[i * 4 + 3] = -1
            }
            if (raster.numBands > 1) {
                raster.getSamples(0, 0, w, h, 1, samples)
                for (i in samples.indices) px[i * 4 + 3] = (samples[i] shr (bits - 8)).toByte()
            }
            return PolyBitmap(w, h, px)
        }
    }
}

public enum class FilterQuality { None, Low, Medium, High }
