package org.polyfrost.compose.minecraft.platform

import java.nio.file.Files
import java.nio.file.Path

//? if forgelike {
/*import net.neoforged.fml.loading.FMLLoader
import net.neoforged.fml.loading.FMLPaths
*///?} else {
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
//?}

internal object Loader {
    //? if neoforge {
    /*const val NAME = "neoforge"
    private const val LOADER_ID = NAME
    *///?} elif forge {
    /*const val NAME = "forge"
    private const val LOADER_ID = NAME
    *///?} elif ornithe {
    /*const val NAME = "ornithe"
    private const val LOADER_ID = "fabricloader"
    *///?} else {
    const val NAME = "fabric"
    private const val LOADER_ID = "fabricloader"
    //?}

    val version: String? get() = modVersion(LOADER_ID)

    //? if forgelike {
    /*val gameDir: Path get() = FMLPaths.GAMEDIR.get()

    val configDir: Path get() = FMLPaths.CONFIGDIR.get()

    //? if >= 1.21.9 {
    /^private val infos get() = FMLLoader.getCurrent().loadingModList.mods
    ^///?} else
    private val infos get() = FMLLoader.getLoadingModList().mods

    private fun info(id: String) = infos.firstOrNull { it.modId == id }

    fun modName(id: String): String? = info(id)?.displayName

    fun modVersion(id: String): String? = info(id)?.version?.toString()

    fun isModLoaded(id: String): Boolean = info(id) != null

    fun mods(): List<LoaderMod> = infos.map { info ->
        LoaderMod(info.modId, "${info.displayName} (${info.modId} ${info.version})") { path ->
            //? if >= 1.21.9 {
            /^info.owningFile.file.contents.readFile(path)
            ^///?} else
            info.owningFile.file.findResource(path).takeIf(Files::isRegularFile)?.let(Files::readAllBytes)
        }
    }
    *///?} else {
    val gameDir: Path get() = FabricLoader.getInstance().gameDir

    val configDir: Path get() = FabricLoader.getInstance().configDir

    private fun metadata(id: String) = FabricLoader.getInstance().getModContainer(id).map { it.metadata }.orElse(null)

    fun modName(id: String): String? = metadata(id)?.name

    fun modVersion(id: String): String? = metadata(id)?.version?.friendlyString

    fun isModLoaded(id: String): Boolean = FabricLoader.getInstance().isModLoaded(id)

    fun mods(): List<LoaderMod> = FabricLoader.getInstance().allMods.map { mod ->
        val root = rootOf(mod).metadata
        LoaderMod(root.id, "${root.name} (${root.id} ${root.version.friendlyString})") { path ->
            mod.findPath(path).map(Files::readAllBytes).orElse(null)
        }
    }

    private fun rootOf(mod: ModContainer): ModContainer = generateSequence(mod) { it.containingMod.orElse(null) }.last()
    //?}
}
