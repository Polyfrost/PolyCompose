package org.polyfrost.compose.text

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.platform.FileFont
import androidx.compose.ui.text.platform.LoadedFont
import androidx.compose.ui.text.platform.ResourceFont
import androidx.compose.ui.text.platform.SystemFont
import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.backend.LoadedFace
import org.polyfrost.compose.backend.PolyFontSource
import org.polyfrost.compose.render.FontManager
import java.nio.ByteBuffer
import java.util.Collections
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap

internal object FontKeys {
    private val fingerprints = Collections.synchronizedMap(WeakHashMap<ByteArray, String>())

    fun of(identity: String, data: ByteArray): String =
        "$identity:${fingerprints.getOrPut(data) { "${data.size}-${data.contentHashCode().toUInt().toString(16)}" }}"

    fun of(identity: String, getData: () -> ByteArray): String = "$identity:${getData.javaClass.name}"
}

internal fun readFontResource(name: String): ByteArray {
    val path = name.removePrefix("/")
    val own = PolyFontSource::class.java.classLoader
    val loader = Thread.currentThread().contextClassLoader ?: own
    return (loader.getResourceAsStream(path) ?: own.getResourceAsStream(path))?.use { it.readBytes() } ?: error("font resource not found: $name")
}

@OptIn(ExperimentalTextApi::class)
internal object StandardFonts {
    private val logger by lazy { LogManager.getLogger("PolyCompose") }
    private val reported = ConcurrentHashMap.newKeySet<String>()

    fun load(font: Font): Any? = try {
        when (font) {
            is PolyFontSource -> font.register()

            is McFonts.Source -> font.key

            is FileFont -> register("file:${font.file.absolutePath}") { font.file.readBytes() }

            is ResourceFont -> register("res:${font.name}") { readFontResource(font.name) }

            is LoadedFont -> font.data.let { data -> register("bytes:${FontKeys.of(font.identity, data)}") { data } }

            is SystemFont -> SystemFonts.find(font.identity, font.weight.weight, font.style == FontStyle.Italic)
                ?: null.also { report(font.identity) { logger.warn("The system has no font named {}, using the default font", font.identity) } }

            else -> null.also { report(font.javaClass.name) { logger.warn("Can't load fonts of type {}", font.javaClass.name) } }
        }
    } catch (e: Exception) {
        report(font.toString()) { logger.warn("Can't load {}, using the default font", font, e) }
        null
    }

    private inline fun report(what: String, log: () -> Unit) {
        if (reported.add(what)) runCatching(log)
    }

    private inline fun register(key: String, bytes: () -> ByteArray): LoadedFace {
        val info = SfntInfo.read(ByteBuffer.wrap(FontManager.registerOnce(key, bytes)))
        return LoadedFace(key, info.weight, info.italic)
    }
}
