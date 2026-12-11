package org.polyfrost.compose.minecraft.compat.controlify

//? if controlify4 {
import dev.isxander.controlify.api.ControlifyEntrypoint
import dev.isxander.controlify.api.ControlifyEvents
import dev.isxander.controlify.api.action.ActionEvents
import dev.isxander.controlify.api.action.ActionLayerMode
import dev.isxander.controlify.api.action.ActionLayerRegistry
import dev.isxander.controlify.api.action.BuiltinActionLayers
import dev.isxander.controlify.api.controller.Controller
import dev.isxander.controlify.api.controllermanager.ControllerEvents
import dev.isxander.controlify.api.ingame.look.LookEvents
import dev.isxander.controlify.api.ingame.look.LookScaler
import dev.isxander.controlify.api.ingame.look.LookScalerFactory
import dev.isxander.controlify.api.ingame.look.LookScales
import dev.isxander.controlify.api.screenop.ScreenBehaviour
import dev.isxander.controlify.api.screenop.ScreenBehaviourFactory
import dev.isxander.controlify.api.screenop.ScreenContext
import dev.isxander.controlify.api.screenop.ScreenopEvents
import dev.isxander.controlify.api.screenop.SnapPoint
import java.util.function.Consumer
import kotlin.math.min
import net.minecraft.client.gui.screens.Screen
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.host.HostErrors
import org.polyfrost.compose.host.controller.Controllers
import org.polyfrost.compose.minecraft.hud.HudInput
import org.polyfrost.compose.minecraft.platform.HostEvents
import org.polyfrost.compose.minecraft.platform.McScreens
import org.polyfrost.compose.minecraft.screen.ComposeScreen

class PolyComposeControlify : ControlifyEntrypoint {
    override fun onControlifyInitialize() {
        try {
            ScreenopEvents.REGISTER_SCREEN_BEHAVIOURS.subscribeForever { registry ->
                registry.register(Screen::class.java, ScreenBehaviourFactory<Screen> { ScreenTracker(it) })
                registry.register(ComposeScreen::class.java, ScreenBehaviourFactory<ComposeScreen> { ComposeScreenBehaviour(it) })
            }
            ControllerBridge.screens = ComposeSnapPoints
        } catch (t: Throwable) {
            HostErrors.warn("Could not register the Compose screen controller support", t, LOGGER)
        }
        try {
            ActionEvents.REGISTER_LAYERS.subscribeForever(::registerLayers)
            ActionEvents.REGISTER_ACTIONS.subscribeForever { registry ->
                ControllerProbes.registerAll(registry)
                ComposeGuiActions.registerAll(registry)
                ControlifyActions.registerPending(registry)
            }
            Controllers.install(ControlifyActions)
        } catch (t: Throwable) {
            HostErrors.warn("Controller actions are unavailable", t, LOGGER)
        }
        try {
            ControlifyEvents.INPUT_MODE_CHANGED.subscribeForever { event -> MixedInput.onModeChanged(event.mode()) }
            ControllerEvents.DISCOVERY_COMPLETED.subscribeForever { controlify -> MixedInput.onModeChanged(controlify.currentInputMode()) }
            LookEvents.REGISTER.subscribeForever { registry ->
                registry.registerScaler(LOOK_CAPTURE, LookScalerFactory { LookScaler { _, scales -> if (Controllers.isLookCaptured) scales.zero() } })
            }
            HostEvents.onClientTick { onClientTick() }
        } catch (t: Throwable) {
            HostErrors.warn("Could not register the controller listeners", t, LOGGER)
        }
    }

    private fun registerLayers(layers: ActionLayerRegistry) {
        ControllerProbes.layer = layers.layer(PROBE_LAYER)
            .mode(ActionLayerMode.TRANSPARENT)
            .activeWhen { true }
            .top()
            .register()
        ControlifyActions.captureLayer = layers.layer(CAPTURE_LAYER)
            .mode(ActionLayerMode.BLOCKING)
            .activeWhen { GameplayCapture.blocksGameplay() }
            .requires(BuiltinActionLayers.IN_GAME)
            .above(BuiltinActionLayers.IN_GAME)
            .register()
    }

    private fun onClientTick() {
        try {
            ControlifyActions.onTick()
            val controller = ControlifyActions.currentController() ?: return
            Controllers.tick()
            routeHudScroll(controller)
            MixedInput.onControllerUpdate(controller)
        } catch (t: Throwable) {
            HostErrors.warn("Controller tick failed", t, LOGGER)
        }
    }

    private fun routeHudScroll(controller: Controller) {
        val screen = McScreens.current() ?: return
        if (screen is ComposeScreen) return
        val stick = ControllerProbes.stick(controller, right = true)
        if (stick.x == 0f && stick.y == 0f) return
        HudInput.consumeScroll((-stick.x * HUD_SCROLL_NOTCHES).toDouble(), (-stick.y * HUD_SCROLL_NOTCHES).toDouble())
    }

    private companion object {
        val LOGGER = LogManager.getLogger("PolyCompose/Controlify")

        val PROBE_LAYER: Identifier = Identifier.fromNamespaceAndPath("polycompose", "probe")
        val CAPTURE_LAYER: Identifier = Identifier.fromNamespaceAndPath("polycompose", "gameplay_capture")
        val LOOK_CAPTURE: Identifier = Identifier.fromNamespaceAndPath("polycompose", "look_capture")

        const val HUD_SCROLL_NOTCHES = 0.5f
    }
}

private fun LookScales.zero() {
    rate(0.0, 0.0)
    direct(0.0, 0.0)
}

private class ScreenTracker(private val context: ScreenContext<out Screen>) : ScreenBehaviour {
    override fun onScreenActiveChanged(active: Boolean) {
        if (active) {
            MixedInput.screen = context
        } else if (MixedInput.screen === context) {
            MixedInput.screen = null
        }
    }
}

private object ComposeSnapPoints : ScreenControllerSupport {
    override fun collectSnapPoints(screen: ComposeScreen, consumer: Consumer<Any?>) {
        val scale = screen.guiUnitsPerScenePixel
        screen.controllerTargets { bounds ->
            val center = bounds.center
            val range = min(bounds.width, bounds.height) * scale / 2f
            consumer.accept(SnapPoint((center.x * scale).toInt(), (center.y * scale).toInt(), range.toInt() + SNAP_PADDING))
        }
    }

    private const val SNAP_PADDING = 10
}
//?}
