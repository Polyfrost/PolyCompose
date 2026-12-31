package org.polyfrost.compose.host.controller

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics

public enum class ControllerAxes {
    Horizontal,
    Vertical,
    Both,
    ;

    public fun covers(direction: FocusDirection): Boolean = when (this) {
        Horizontal -> direction == FocusDirection.Left || direction == FocusDirection.Right

        Vertical -> direction == FocusDirection.Up || direction == FocusDirection.Down

        Both -> direction == FocusDirection.Left || direction == FocusDirection.Right ||
            direction == FocusDirection.Up || direction == FocusDirection.Down
    }
}

internal val ControllerArrowsKey: SemanticsPropertyKey<ControllerAxes> = SemanticsPropertyKey("ControllerArrows")

internal val HidesFocusRingKey: SemanticsPropertyKey<Unit> = SemanticsPropertyKey("HidesFocusRing")

internal val FocusScopeKey: SemanticsPropertyKey<Unit> = SemanticsPropertyKey("ControllerFocusScope")

public fun Modifier.controllerFocusScope(enabled: Boolean = true): Modifier =
    if (enabled) semantics { this[FocusScopeKey] = Unit } else this

public fun Modifier.hidesFocusRing(): Modifier = semantics { this[HidesFocusRingKey] = Unit }

public fun Modifier.controllerArrows(axes: ControllerAxes = ControllerAxes.Both): Modifier =
    semantics { this[ControllerArrowsKey] = axes }
