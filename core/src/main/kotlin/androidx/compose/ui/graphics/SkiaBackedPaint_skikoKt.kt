@file:JvmName("SkiaBackedPaint_skikoKt")

package androidx.compose.ui.graphics

@PublishedApi
@JvmName("Paint")
internal fun newPaint(): Paint = Paint()

@PublishedApi
@JvmName("isSupported-s9anfk8")
internal fun isBlendModeSupported(blendMode: BlendMode): Boolean = blendMode.isSupported()
