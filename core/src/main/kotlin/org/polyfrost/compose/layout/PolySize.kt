package org.polyfrost.compose.layout

// public API; a sealed interface would break binary compatibility
@Suppress("AbstractClassCanBeInterface")
public sealed class PolySize {

    public object Wrap : PolySize()

    public data class Px(val value: Float) : PolySize()

    public data class Percent(val value: Float) : PolySize()

    public object Fill : PolySize()
}
