package org.polyfrost.compose.host

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

public class FocusRingStyle(
    public val color: Color,
    public val halo: Color? = null,
    public val width: Dp = 1.dp,
    public val gap: Dp = 0.dp,
    public val cornerRadius: Dp = 0.dp,
) {
    public companion object {
        @JvmField
        public val Default: FocusRingStyle = FocusRingStyle(Color.White, Color.Black)
    }
}
