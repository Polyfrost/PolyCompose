package org.polyfrost.compose.skiko

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import org.jetbrains.annotations.ApiStatus
import org.polyfrost.compose.backend.PolyCompose
import org.polyfrost.compose.host.OversampledSvgPainter

@ApiStatus.Internal
public class SvgElement(internal val bytes: ByteArray)

@ApiStatus.Internal
public fun ByteArray.toImageBitmap(resourceDensity: Int, targetDensity: Int): ImageBitmap {
    PolyCompose.install()
    val image = decodeToImageBitmap()
    if (resourceDensity <= targetDensity) return image
    val scale = targetDensity.toFloat() / resourceDensity
    val size = IntSize((image.width * scale).toInt().coerceAtLeast(1), (image.height * scale).toInt().coerceAtLeast(1))
    return ImageBitmap(size.width, size.height).also { Canvas(it).drawImageRect(image, dstSize = size, paint = Paint()) }
}

@ApiStatus.Internal
public fun ByteArray.toSvgElement(): SvgElement = SvgElement(this)

@ApiStatus.Internal
public fun SvgElement.toSvgPainter(density: Density): Painter = OversampledSvgPainter(bytes, 1f, null, density.density)
