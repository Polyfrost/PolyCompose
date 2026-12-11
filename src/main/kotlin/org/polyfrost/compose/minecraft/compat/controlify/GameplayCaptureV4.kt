package org.polyfrost.compose.minecraft.compat.controlify

//? if controlify4 {
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.compose.minecraft.platform.McScreens

internal object GameplayCapture {
    fun blocksGameplay(): Boolean = Controllers.isGameplayCaptured && McScreens.current() == null
}
//?}
