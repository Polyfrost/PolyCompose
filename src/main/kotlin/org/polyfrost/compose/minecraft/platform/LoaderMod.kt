package org.polyfrost.compose.minecraft.platform

internal class LoaderMod(val id: String, val description: String, private val reader: (String) -> ByteArray?) {
    fun read(path: String): ByteArray? = runCatching { reader(path) }.getOrNull()
}
