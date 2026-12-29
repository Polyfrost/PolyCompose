@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.render

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.platform.PlatformShader

public fun PolyColor.toComposeBrush(): Brush = if (chroma) ChromaBrush(rawArgb, chromaSpeed) else SolidColor(Color(rawArgb))

internal class ChromaShader(val color: PolyColor) : PlatformShader

internal class ChromaBrush(val base: Int, val speed: Float) : ShaderBrush() {
    private val color = PolyColor(base, true, speed)

    fun argb(): Int = color.argb

    override fun createShader(size: Size): Shader = Shader(ChromaShader(color))

    override fun equals(other: Any?): Boolean = other is ChromaBrush && other.base == base && other.speed == speed
    override fun hashCode(): Int = base * 31 + speed.hashCode()
    override fun toString(): String = "ChromaBrush(${Integer.toHexString(base)}, $speed)"
}
