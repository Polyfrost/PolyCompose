package org.polyfrost.compose.effect

import org.polyfrost.compose.host.ComposeOptions

@JvmInline
internal value class LiquidSettings(val bits: Int) {
    val reducedTransparency: Boolean get() = bits and TRANSPARENCY != 0
    val increasedContrast: Boolean get() = bits and CONTRAST != 0
    val reducedMotion: Boolean get() = bits and MOTION != 0

    companion object {
        private const val TRANSPARENCY = 1
        private const val CONTRAST = 2
        private const val MOTION = 4

        fun of(options: ComposeOptions): LiquidSettings = LiquidSettings(
            (if (options.reducedTransparency) TRANSPARENCY else 0) or (if (options.increasedContrast) CONTRAST else 0) or (if (options.reducedMotion) MOTION else 0),
        )
    }
}
