package org.polyfrost.compose.minecraft.compat

//? if controlify || controlify4 {
import java.lang.reflect.Proxy
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.LanguageAdapter
import net.fabricmc.loader.api.ModContainer
import net.fabricmc.loader.api.metadata.version.VersionPredicate
import org.apache.logging.log4j.LogManager

/**
 * Controlify 3 and 4 load the same entrypoint key with different interfaces, so only the entrypoint written for the installed version is created.
 * The other one becomes a no-op, because Controlify 3 crashes when an entrypoint fails to load.
 */
class ControlifyEntrypointAdapter : LanguageAdapter {
    override fun <T : Any> create(mod: ModContainer, value: String, type: Class<T>): T {
        val supported = if (".v4." in value) ">=4.0.0" else "<4.0.0-"
        val installed = FabricLoader.getInstance().getModContainer("controlify").orElse(null)?.metadata?.version
        if (installed != null && VersionPredicate.parse(supported).test(installed)) return LanguageAdapter.getDefault().create(mod, value, type)
        LogManager.getLogger("PolyCompose/Controlify").debug("Skipping {}, it needs Controlify {}", value, supported)
        val inert = Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { proxy, method, args ->
            when (method.name) {
                "equals" -> proxy === args[0]
                "hashCode" -> System.identityHashCode(proxy)
                "toString" -> "Inert $value"
                else -> null
            }
        }
        return type.cast(inert)
    }
}
//?}
