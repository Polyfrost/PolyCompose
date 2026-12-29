package org.polyfrost.compose.text

import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.annotations.ApiStatus
import org.polyfrost.compose.backend.LoadedFace
import org.polyfrost.compose.render.FontManager
import org.polyfrost.compose.render.u16
import org.polyfrost.compose.render.u32
import java.io.File
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import java.util.Locale
import java.util.TreeMap
import kotlin.math.abs

internal class SfntInfo(val weight: Int, val italic: Boolean, val width: Int, val families: Set<String>) {
    companion object {
        private const val COLLECTION = 0x74746366
        private const val NORMAL_WIDTH = 5
        private const val BOLD_WEIGHT = 700
        private const val FAMILY = 1
        private const val TYPOGRAPHIC_FAMILY = 16
        private const val MACINTOSH = 1

        fun faceCount(font: ByteBuffer): Int = if (font.u32(0) == COLLECTION) font.u32(8) else 1

        fun read(font: ByteBuffer, index: Int = 0): SfntInfo {
            val start = if (font.u32(0) == COLLECTION) font.u32(12 + index * 4) else 0
            val tables = HashMap<String, Int>()
            for (i in 0 until font.u16(start + 4)) {
                val record = start + 12 + i * 16
                tables[String(CharArray(4) { font.get(record + it).toInt().toChar() })] = font.u32(record + 8)
            }
            val macStyle = font.u16(tables.getValue("head") + 44)
            val os2 = tables["OS/2"]
            return SfntInfo(
                weight = os2?.let { font.u16(it + 4) }?.takeIf { it in 1..1000 } ?: if (macStyle and 1 != 0) BOLD_WEIGHT else FontManager.NORMAL_WEIGHT,
                italic = macStyle and 2 != 0 || os2 != null && font.u16(os2 + 62) and 1 != 0,
                width = os2?.let { font.u16(it + 6) } ?: NORMAL_WIDTH,
                families = tables["name"]?.let { families(font, it) }.orEmpty(),
            )
        }

        private fun families(font: ByteBuffer, table: Int): Set<String> {
            val strings = table + font.u16(table + 4)
            val out = HashSet<String>()
            for (i in 0 until font.u16(table + 2)) {
                val record = table + 6 + i * 12
                val name = font.u16(record + 6)
                if (name != FAMILY && name != TYPOGRAPHIC_FAMILY) continue
                val bytes = ByteArray(font.u16(record + 8)) { font.get(strings + font.u16(record + 10) + it) }
                out += String(bytes, if (font.u16(record) == MACINTOSH) Charsets.ISO_8859_1 else Charsets.UTF_16BE).lowercase(Locale.ROOT)
            }
            return out
        }
    }
}

@ApiStatus.Internal
public object SystemFonts {
    private class Face(val file: File, val index: Int, val info: SfntInfo)

    private const val NORMAL_WIDTH = 5
    private const val MAX_DEPTH = 5
    private val extensions = setOf("ttf", "otf", "ttc", "otc")
    private val os = System.getProperty("os.name")

    public val directories: List<File> = run {
        val home = System.getProperty("user.home")
        when {
            os.startsWith("Windows") -> listOfNotNull(
                File(System.getenv("WINDIR") ?: "C:\\Windows", "Fonts"),
                System.getenv("LOCALAPPDATA")?.let { File(it, "Microsoft\\Windows\\Fonts") },
            )

            os.startsWith("Mac") -> listOf(File("/System/Library/Fonts"), File("/Library/Fonts"), File(home, "Library/Fonts"))

            else -> listOf(File("/usr/share/fonts"), File("/usr/local/share/fonts"), File(home, ".local/share/fonts"), File(home, ".fonts"))
        }
    }

    private class Generic(val family: String, val filePrefix: String)

    private val timesNewRoman = Generic("Times New Roman", "times")
    private val consolas = Generic("Consolas", "consola")
    private val comicSans = Generic("Comic Sans MS", "comic")

    private val generics: Map<String, List<Generic>> = when {
        os.startsWith("Mac") -> mapOf(
            FontFamily.Serif.name to listOf(Generic("Times", "times"), timesNewRoman),
            FontFamily.Monospace.name to listOf(Generic("Menlo", "menlo"), Generic("Courier", "courier")),
            FontFamily.Cursive.name to listOf(Generic("Apple Chancery", "applechancery"), Generic("Snell Roundhand", "snellroundhand")),
        )

        os.startsWith("Linux") -> mapOf(
            FontFamily.Serif.name to listOf(Generic("Noto Serif", "notoserif"), Generic("DejaVu Serif", "dejavuserif"), timesNewRoman),
            FontFamily.Monospace.name to listOf(Generic("Noto Sans Mono", "notosansmono"), Generic("DejaVu Sans Mono", "dejavusansmono"), consolas),
            FontFamily.Cursive.name to listOf(comicSans),
        )

        else -> mapOf(
            FontFamily.Serif.name to listOf(timesNewRoman),
            FontFamily.Monospace.name to listOf(consolas),
            FontFamily.Cursive.name to listOf(comicSans),
        )
    }

    private val genericFaces: Map<String, List<Face>> by lazy {
        val prefixes = generics.values.flatten().map { it.filePrefix }
        val faces = index(files().filter { file -> file.name.lowercase(Locale.ROOT).replace(" ", "").let { name -> prefixes.any(name::startsWith) } })
        generics.mapValues { (_, families) -> families.firstNotNullOfOrNull { faces[it.family.lowercase(Locale.ROOT)] }.orEmpty() }
    }

    private val families: Map<String, List<Face>> by lazy { index(files()) }

    private fun index(files: Sequence<File>): Map<String, List<Face>> {
        val found = HashMap<String, MutableList<Face>>()
        for (faces in files.toList().parallelStream().map { runCatching { read(it) }.getOrDefault(emptyList()) }.toList()) {
            for (face in faces) for (family in face.info.families) found.getOrPut(family) { ArrayList() } += face
        }
        return found
    }

    public fun files(): Sequence<File> = directories.asSequence().filter { it.isDirectory }
        .flatMap { it.walkTopDown().maxDepth(MAX_DEPTH) }.filter { it.extension.lowercase(Locale.ROOT) in extensions }

    private fun read(file: File): List<Face> {
        val font = FileChannel.open(file.toPath(), StandardOpenOption.READ).use { it.map(FileChannel.MapMode.READ_ONLY, 0, it.size()) }
        return List(SfntInfo.faceCount(font)) { Face(file, it, SfntInfo.read(font, it)) }
    }

    internal fun findGeneric(family: String, weight: Int, italic: Boolean): LoadedFace? =
        if (family in generics) load(genericFaces[family].orEmpty(), weight, italic) else null

    internal fun find(family: String, weight: Int, italic: Boolean): LoadedFace? =
        load(families[family.lowercase(Locale.ROOT)].orEmpty(), weight, italic)

    private fun load(faces: List<Face>, weight: Int, italic: Boolean): LoadedFace? {
        if (faces.isEmpty()) return null
        val width = faces.minOf { abs(it.info.width - NORMAL_WIDTH) }
        val matching = faces.filter { abs(it.info.width - NORMAL_WIDTH) == width }
        val weights = TreeMap<Int, Face>()
        for (face in matching.filter { it.info.italic == italic }.ifEmpty { matching }) weights.putIfAbsent(face.info.weight, face)
        val face = FontManager.closestWeight(weights, weight) ?: return null
        val key = "system:${face.file.path}#${face.index}"
        FontManager.registerOnce(key) { bytes(face) }
        return LoadedFace(key, face.info.weight, face.info.italic)
    }

    private fun bytes(face: Face): ByteArray {
        val bytes = face.file.readBytes()
        if (face.index > 0) bytes.copyInto(bytes, 12, 12 + face.index * 4, 16 + face.index * 4)
        return bytes
    }
}
