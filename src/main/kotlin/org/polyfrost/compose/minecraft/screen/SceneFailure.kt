package org.polyfrost.compose.minecraft.screen

/**
 * Why a [ComposeScreen] has to rebuild its scene.
 *
 * @property cause the first thing that was thrown, wherever it came from: composition, layout, drawing, an effect or a popup
 * @property duringInput whether it was thrown while the scene handled a click, scroll, key press or mouse move. That's
 * mostly an input handler, but a layout that was still pending runs then too
 */
class SceneFailure internal constructor(val cause: Throwable, val duringInput: Boolean)
