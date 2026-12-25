package org.polyfrost.compose.minecraft.compat.controlify.v4

//? if controlify4 {
import dev.isxander.controlify.impl.ingame.ControllerPlayerMovement
import dev.isxander.controlify.impl.ingame.DualInput
import java.lang.reflect.Field
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Input
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.compose.minecraft.platform.McScreens

internal object GameplayCapture {
    @JvmField
    val LAYER: Identifier = Identifier.fromNamespaceAndPath("polycompose", "gameplay_capture")

    @JvmField
    val PAUSE: Identifier = Identifier.fromNamespaceAndPath("controlify", "pause")

    private val dualInputs: List<Field> by lazy {
        runCatching { DualInput::class.java.declaredFields.onEach { it.isAccessible = true }.toList() }.getOrDefault(emptyList())
    }

    fun blocksGameplay(): Boolean = Controllers.isGameplayCaptured && McScreens.current() == null

    fun releaseSneak() {
        if (!blocksGameplay()) return
        for (input in controllerInputs(Minecraft.getInstance().player?.input)) {
            val keys = input.keyPresses
            if (keys.shift()) input.keyPresses = Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), false, keys.sprint())
        }
    }

    private fun controllerInputs(input: Any?): List<ControllerPlayerMovement> = when (input) {
        is ControllerPlayerMovement -> listOf(input)
        is DualInput -> dualInputs.mapNotNull { runCatching { it.get(input) }.getOrNull() as? ControllerPlayerMovement }
        else -> emptyList()
    }
}
//?}
