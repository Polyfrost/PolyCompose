package org.polyfrost.compose.minecraft.platform

internal object LoadedMods {
    @JvmStatic
    fun isLoaded(id: String): Boolean = Loader.isModLoaded(id)

    @JvmStatic
    fun name(id: String): String? = Loader.modName(id)
}
