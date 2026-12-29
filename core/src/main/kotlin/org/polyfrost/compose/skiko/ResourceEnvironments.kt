@file:OptIn(InternalResourceApi::class)

package org.polyfrost.compose.skiko

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import org.jetbrains.annotations.ApiStatus
import org.jetbrains.compose.resources.ComposeEnvironment
import org.jetbrains.compose.resources.DefaultComposeEnvironment
import org.jetbrains.compose.resources.DensityQualifier
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.LanguageQualifier
import org.jetbrains.compose.resources.LocalComposeEnvironment
import org.jetbrains.compose.resources.RegionQualifier
import org.jetbrains.compose.resources.ResourceEnvironment
import org.jetbrains.compose.resources.ScriptQualifier
import org.jetbrains.compose.resources.ThemeQualifier
import java.util.Locale

@ApiStatus.Internal
public object ResourceLanguage {
    @Volatile
    public var source: () -> String? = { null }

    private val seen = mutableStateOf<String?>(null)

    private val environment = object : ComposeEnvironment {
        @Composable
        override fun rememberEnvironment(): ResourceEnvironment {
            val base = DefaultComposeEnvironment.rememberEnvironment()
            return remember(base, seen.value) { environmentOf(base.theme, base.density) }
        }
    }

    public fun refresh() {
        seen.value = source()
    }

    public fun provided(): ProvidedValue<*> = LocalComposeEnvironment provides environment

    internal fun environmentOf(theme: ThemeQualifier, density: DensityQualifier): ResourceEnvironment {
        val tag = source()?.takeIf { it.isNotBlank() }?.let(::tagOf) ?: Locale.getDefault().let { Tag(it.language, it.script, it.country) }
        return ResourceEnvironment(LanguageQualifier(tag.language), ScriptQualifier(tag.script), RegionQualifier(tag.region), theme, density)
    }

    private class Tag(val language: String, val script: String = "", val region: String = "")

    private val renamed = mapOf(
        "zh_cn" to Tag("zh", "Hans", "CN"),
        "zh_hk" to Tag("zh", "Hant", "HK"),
        "zh_tw" to Tag("zh", "Hant", "TW"),
        "sr_sp" to Tag("sr", "Cyrl", "RS"),
        "sr_cs" to Tag("sr", "Latn", "RS"),
        "no_no" to Tag("nb", region = "NO"),
        "val_es" to Tag("ca", region = "ES"),
        "esan" to Tag("es"),
        "enp" to Tag("en"),
        "enws" to Tag("en"),
        "lol_us" to Tag("en"),
    )

    private fun tagOf(code: String): Tag {
        val id = code.lowercase(Locale.ROOT)
        renamed[id]?.let { return it }
        val parts = id.split('_')
        val place = parts.getOrElse(1) { "" }
        return if (place.length == 4) Tag(parts[0], place.replaceFirstChar { it.uppercaseChar() }, parts.getOrElse(2) { "" }.uppercase(Locale.ROOT))
        else Tag(parts[0], region = place.uppercase(Locale.ROOT))
    }
}

@ApiStatus.Internal
public fun getSystemEnvironment(): ResourceEnvironment = ResourceLanguage.environmentOf(ThemeQualifier.DARK, DensityQualifier.MDPI)
