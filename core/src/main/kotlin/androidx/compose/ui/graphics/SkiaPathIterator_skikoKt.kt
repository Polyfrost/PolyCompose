@file:JvmName("SkiaPathIterator_skikoKt")

package androidx.compose.ui.graphics

@PublishedApi
@JvmName("PathIterator")
internal fun newPathIterator(
    path: Path,
    conicEvaluation: PathIterator.ConicEvaluation = PathIterator.ConicEvaluation.AsQuadratics,
    tolerance: Float = 0.25f,
): PathIterator = PathIterator(path, conicEvaluation, tolerance)
