import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.commons.ClassRemapper
import org.objectweb.asm.commons.Remapper
import java.io.ByteArrayOutputStream
import java.time.LocalDateTime
import java.util.jar.JarFile
import java.util.jar.Manifest
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("org.ow2.asm:asm-commons:9.10.1") }
}

@CacheableTask
abstract class MergeLibraries : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val jars: ConfigurableFileCollection

    @get:Input
    abstract val skipped: ListProperty<String>

    @get:Input
    abstract val relocations: MapProperty<String, String>

    @get:Input
    abstract val attributes: MapProperty<String, String>

    @get:OutputFile
    abstract val output: RegularFileProperty

    @TaskAction
    fun merge() {
        val skipped = skipped.get().map(::Regex)
        val relocations = relocations.get()
        val remapper = object : Remapper(Opcodes.ASM9) {
            override fun map(internalName: String): String = relocate(internalName, relocations)
        }
        val needles = relocations.keys.map { it.toByteArray() }
        val entries = sortedMapOf<String, ByteArray>()
        for (jar in jars) {
            ZipFile(jar).use { zip ->
                for (entry in zip.entries()) {
                    if (entry.isDirectory || skipped.any { it.matches(entry.name) }) continue
                    val name = relocate(entry.name, relocations)
                    if (name in entries) continue
                    val bytes = zip.getInputStream(entry).use { it.readBytes() }
                    entries[name] = if (name.endsWith(".class") && needles.any { bytes.contains(it) }) remap(bytes, remapper) else bytes
                }
            }
        }
        val manifest = Manifest()
        manifest.mainAttributes.putValue("Manifest-Version", "1.0")
        for ((key, value) in attributes.get()) manifest.mainAttributes.putValue(key, value)
        ZipOutputStream(output.get().asFile.outputStream().buffered()).use { out ->
            store(out, JarFile.MANIFEST_NAME, ByteArrayOutputStream().also(manifest::write).toByteArray())
            for ((name, bytes) in entries) store(out, name, bytes)
        }
    }

    private fun relocate(name: String, relocations: Map<String, String>): String {
        for ((from, to) in relocations) if (name.startsWith(from)) return to + name.removePrefix(from)
        return name
    }

    private fun remap(bytes: ByteArray, remapper: Remapper): ByteArray {
        val writer = ClassWriter(0)
        ClassReader(bytes).accept(ClassRemapper(writer, remapper), 0)
        return writer.toByteArray()
    }

    private fun store(out: ZipOutputStream, name: String, bytes: ByteArray) {
        val entry = ZipEntry(name)
        entry.method = ZipEntry.STORED
        entry.size = bytes.size.toLong()
        entry.crc = CRC32().also { it.update(bytes) }.value
        entry.setTimeLocal(LocalDateTime.of(1980, 2, 1, 0, 0))
        out.putNextEntry(entry)
        out.write(bytes)
        out.closeEntry()
    }

    private fun ByteArray.contains(needle: ByteArray): Boolean {
        outer@ for (i in 0..size - needle.size) {
            for (j in needle.indices) if (this[i + j] != needle[j]) continue@outer
            return true
        }
        return false
    }
}

tasks.register<MergeLibraries>("mergeLibraries") {
    dependsOn("verifySkikoRemap")
    val version = project.property("mod.version").toString()
    jars.from(project.extra["mergedLibraries"])
    skipped = listOf(
        "META-INF/MANIFEST\\.MF",
        "META-INF/(versions|services|maven|proguard)/.*",
        "META-INF/kotlinx-atomicfu.*",
        "(.*/)?module-info\\.class",
        "org/jspecify/.*",
    )
    relocations = mapOf("kotlinx/atomicfu/" to "org/polyfrost/compose/shadow/atomicfu/")
    attributes = mapOf(
        "FMLModType" to "GAMELIBRARY",
        "Automatic-Module-Name" to "org.polyfrost.polycompose.libraries",
        "Implementation-Version" to version,
    )
    output = layout.buildDirectory.file("mergedLibraries/polycompose-libraries-$version.jar")
}
