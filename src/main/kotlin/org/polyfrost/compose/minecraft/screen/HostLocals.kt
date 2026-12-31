package org.polyfrost.compose.minecraft.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import org.polyfrost.compose.host.ComposeOptions
import org.polyfrost.compose.host.LocalComposeOptions
import org.polyfrost.compose.host.LocalMaxDensity
import org.polyfrost.compose.minecraft.platform.HostUriHandler
import org.polyfrost.compose.minecraft.platform.SystemClipboard
import org.polyfrost.compose.minecraft.platform.SystemClipboardManager
import org.polyfrost.compose.skiko.ResourceLanguage

@OptIn(InternalComposeUiApi::class)
@Composable
internal fun ProvideHostLocals(options: ComposeOptions, content: @Composable () -> Unit) {
    // LocalClipboardManager is still provided for code that reads the deprecated local
    @Suppress("DEPRECATION")
    CompositionLocalProvider(
        LocalComposeOptions provides options,
        LocalSystemTheme provides if (options.isDarkTheme) SystemTheme.Dark else SystemTheme.Light,
        LocalClipboardManager provides SystemClipboardManager,
        LocalClipboard provides SystemClipboard,
        LocalUriHandler provides HostUriHandler,
        LocalMaxDensity provides providedMaxDensity(),
        ResourceLanguage.provided(),
        content = content,
    )
}
