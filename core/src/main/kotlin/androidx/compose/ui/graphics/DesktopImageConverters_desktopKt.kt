@file:JvmName("DesktopImageConverters_desktopKt")

package androidx.compose.ui.graphics

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.polyfrost.compose.backend.PolyCompose
import org.polyfrost.compose.backend.PolyImageBitmap
import org.polyfrost.compose.render.PolyBitmap
import java.awt.Graphics
import java.awt.Image
import java.awt.image.AbstractMultiResolutionImage
import java.awt.image.BufferedImage
import kotlin.math.roundToInt

public fun BufferedImage.toComposeImageBitmap(): ImageBitmap = PolyImageBitmap(PolyBitmap.fromAwt(this))

public fun BufferedImage.toPainter(): Painter = BitmapPainter(toComposeImageBitmap())

public fun ImageBitmap.toAwtImage(): BufferedImage {
    val pixels = IntArray(width * height)
    readPixels(pixels)
    return BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB).also { it.setRGB(0, 0, width, height, pixels, 0, width) }
}

public fun Painter.toAwtImage(density: Density, layoutDirection: LayoutDirection, size: Size = intrinsicSize): Image {
    require(size.isSpecified) { "Cannot convert Painter with unspecified size. Please set size explicitly." }
    return PainterImage(this, density, layoutDirection, size.width.toInt(), size.height.toInt())
}

@PublishedApi
internal fun BufferedImage.asPainter(): Painter = toPainter()

@PublishedApi
internal fun BufferedImage.toComposeBitmap(): ImageBitmap = toComposeImageBitmap()

@PublishedApi
internal fun ImageBitmap.asAwtImage(): BufferedImage = toAwtImage()

@PublishedApi
internal fun Painter.asAwtImage(density: Density, layoutDirection: LayoutDirection, size: Size = intrinsicSize): Image =
    toAwtImage(density, layoutDirection, size)

private class PainterImage(
    private val painter: Painter,
    private val density: Density,
    private val layoutDirection: LayoutDirection,
    private val width: Int,
    private val height: Int,
) : AbstractMultiResolutionImage() {
    private val base by lazy { render(width, height) }
    private val scaled by lazy { render((width * density.density).roundToInt(), (height * density.density).roundToInt()) }

    override fun getBaseImage(): Image = base
    override fun getGraphics(): Graphics = base.graphics
    override fun getResolutionVariant(destImageWidth: Double, destImageHeight: Double): Image = render(destImageWidth.toInt(), destImageHeight.toInt())
    override fun getResolutionVariants(): List<Image> = if (painter is BitmapPainter) listOf(base) else listOf(base, scaled)

    private fun render(width: Int, height: Int): BufferedImage {
        PolyCompose.install()
        val bitmap = ImageBitmap(width, height)
        val size = Size(width.toFloat(), height.toFloat())
        CanvasDrawScope().draw(density, layoutDirection, Canvas(bitmap), size) { with(painter) { draw(size) } }
        return bitmap.toAwtImage()
    }
}
