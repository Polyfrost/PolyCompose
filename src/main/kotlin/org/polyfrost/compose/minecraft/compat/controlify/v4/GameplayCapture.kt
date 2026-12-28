package org.polyfrost.compose.minecraft.compat.controlify.v4

//? if controlify4 {
import dev.isxander.controlify.api.action.BuiltinActionLayers
import dev.isxander.controlify.impl.action.ActionImpl
import dev.isxander.controlify.impl.action.proxy.ActionProxyManagerImpl
import dev.isxander.controlify.impl.controller.ControllerImpl
import dev.isxander.controlify.impl.ingame.ControllerPlayerMovement
import dev.isxander.controlify.impl.ingame.DualInput
import java.lang.reflect.Field
import java.util.TreeSet
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Input
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.compose.minecraft.platform.McScreens

internal object GameplayCapture {
    @JvmField
    val LAYER: Identifier = Identifier.fromNamespaceAndPath("polycompose", "gameplay_capture")

    private val PAUSE: Identifier = Identifier.fromNamespaceAndPath("controlify", "pause")

    private val dualInputs: List<Field> by lazy {
        runCatching { DualInput::class.java.declaredFields.onEach { it.isAccessible = true }.toList() }.getOrDefault(emptyList())
    }

    // Only Controlify 4.1 and newer have this field
    private val sneakToggled: Field? by lazy { toggle("sneakToggled") }

    private val sprintToggled: Field? by lazy { toggle("sprintToggled") }

    private fun toggle(name: String): Field? =
        runCatching { ControllerPlayerMovement::class.java.getDeclaredField(name).apply { isAccessible = true } }.getOrNull()

    fun blocksGameplay(): Boolean = Controllers.isGameplayCaptured && McScreens.current() == null

    /** Actions that press a key stay in the capture layer, so a hold that began before the capture lasts until its release. */
    @JvmStatic
    fun staysReachable(action: Identifier): Boolean = action == PAUSE || pressesKey(action)

    @JvmStatic
    fun pressTargets(targets: Set<ActionImpl>): Set<ActionImpl> =
        if (blocksGameplay()) targets.filterNotTo(TreeSet()) { pressesKey(it.spec().id()) } else targets

    private fun pressesKey(action: Identifier): Boolean =
        ActionProxyManagerImpl.INSTANCE.isKeyMappingProxy(action) && !ControlifyActions.isRuntimeAction(action)

    @JvmStatic
    fun dropQueuedPresses(controller: ControllerImpl) {
        if (!blocksGameplay()) return
        for (action in controller.input().allActions) {
            val layers = action.spec().layers()
            if (BuiltinActionLayers.IN_GAME in layers && LAYER !in layers) action.state().consumeAllPulses()
        }
    }

    fun releaseToggles() {
        if (!blocksGameplay()) return
        for (input in controllerInputs(Minecraft.getInstance().player?.input)) {
            val keys = input.keyPresses
            if (!keys.shift() && !keys.sprint()) continue
            input.keyPresses = Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), false, false)
            sneakToggled?.setBoolean(input, false)
            sprintToggled?.setBoolean(input, false)
        }
    }

    private fun controllerInputs(input: Any?): List<ControllerPlayerMovement> = when (input) {
        is ControllerPlayerMovement -> listOf(input)
        is DualInput -> dualInputs.mapNotNull { runCatching { it.get(input) }.getOrNull() as? ControllerPlayerMovement }
        else -> emptyList()
    }
}
//?}
