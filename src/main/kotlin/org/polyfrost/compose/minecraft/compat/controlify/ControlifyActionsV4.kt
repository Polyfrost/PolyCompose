package org.polyfrost.compose.minecraft.compat.controlify

//? if controlify4 {
import androidx.compose.ui.geometry.Offset
import dev.isxander.controlify.api.ControlifyApi
import dev.isxander.controlify.api.action.Action
import dev.isxander.controlify.api.action.ActionAccessor
import dev.isxander.controlify.api.action.ActionBinding
import dev.isxander.controlify.api.action.ActionSpec
import dev.isxander.controlify.api.action.ActionSpecRegistry
import dev.isxander.controlify.api.action.BuiltinActionLayers
import dev.isxander.controlify.api.action.BuiltinActions
import dev.isxander.controlify.api.controller.Controller
import dev.isxander.controlify.api.gui.font.ActionGlyphs
import dev.isxander.controlify.api.input.LogicalInput
import java.util.EnumMap
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.host.controller.ControllerActionSpec
import org.polyfrost.compose.host.controller.ControllerActionState
import org.polyfrost.compose.host.controller.ControllerBackend
import org.polyfrost.compose.host.controller.ControllerButton
import org.polyfrost.compose.host.controller.ControllerContext
import org.polyfrost.compose.minecraft.platform.LoadedMods

internal object ControlifyActions : ControllerBackend {
    private val LOGGER = LogManager.getLogger("PolyCompose/Controller")

    private val pending = LinkedHashMap<String, ControllerActionSpec>()

    private val accessors = ConcurrentHashMap<String, ActionAccessor>()

    private val defaults = ConcurrentHashMap<Identifier, List<ActionBinding>>()

    private val radial = ConcurrentHashMap.newKeySet<Identifier>()

    @Volatile
    private var locked = false

    @Volatile
    var captureLayer: Identifier? = null

    @Volatile
    private var pressed: Set<String> = emptySet()

    override fun register(spec: ControllerActionSpec): ControllerActionState {
        synchronized(pending) {
            if (locked) {
                if (!accessors.containsKey(spec.id)) LOGGER.warn("{} was registered after Controlify loaded its actions, so it has no controller input", spec.id)
            } else {
                pending.putIfAbsent(spec.id, spec)
            }
        }
        return ActionState(spec.id)
    }

    override fun stick(right: Boolean): Offset {
        val controller = currentController() ?: return Offset.Zero
        return ControllerProbes.stick(controller, right)
    }

    fun registerPending(registry: ActionSpecRegistry) {
        val specs = synchronized(pending) {
            locked = true
            pending.values.toList().also { pending.clear() }
        }
        for (spec in specs) {
            val id = Identifier.tryParse(spec.id)
            if (id == null) {
                LOGGER.warn("{} is not a valid controller action ID", spec.id)
                continue
            }
            try {
                defaults[id] = bindingsFor(spec.defaultButton)
                if (spec.radial) radial += id
                accessors[spec.id] = registry.register(
                    ActionSpec.builder()
                        .id(id)
                        .name(Component.translatable(spec.name))
                        .category(Component.translatableWithFallback(spec.category, LoadedMods.name(spec.category) ?: spec.category))
                        .layer(*layersFor(spec.context))
                        .build(),
                )
            } catch (e: RuntimeException) {
                defaults.remove(id)
                radial.remove(id)
                LOGGER.warn("Could not register the controller action {}", spec.id, e)
            }
        }
    }

    @JvmStatic
    fun isRuntimeAction(id: Identifier): Boolean = defaults.containsKey(id)

    @JvmStatic
    fun isRadialAction(id: Identifier): Boolean = id in radial

    @JvmStatic
    fun runtimeDefaults(id: Identifier): List<ActionBinding>? = defaults[id]

    fun onTick() {
        val controller = currentController()
        pressed = if (controller == null) emptySet() else accessors.filterValues { it.onOrNull(controller)?.pulse()?.consumeAllPulses() == true }.keys
    }

    fun currentController(): Controller? = ControlifyApi.get().currentController.orElse(null)

    private fun layersFor(context: ControllerContext): Array<Identifier> {
        val gameplay = listOfNotNull(BuiltinActionLayers.IN_GAME, captureLayer)
        return when (context) {
            ControllerContext.Gameplay -> gameplay
            ControllerContext.Screens -> listOf(BuiltinActionLayers.ANY_SCREEN)
            ControllerContext.Anywhere -> gameplay + BuiltinActionLayers.ANY_SCREEN
        }.toTypedArray()
    }

    private fun bindingsFor(button: ControllerButton): List<ActionBinding> {
        val input = when (button) {
            ControllerButton.NONE -> return emptyList()
            ControllerButton.A -> "button/south"
            ControllerButton.B -> "button/east"
            ControllerButton.X -> "button/west"
            ControllerButton.Y -> "button/north"
            ControllerButton.LEFT_BUMPER -> "button/left_shoulder"
            ControllerButton.RIGHT_BUMPER -> "button/right_shoulder"
            ControllerButton.LEFT_TRIGGER -> "axis/left_trigger"
            ControllerButton.RIGHT_TRIGGER -> "axis/right_trigger"
            ControllerButton.LEFT_STICK -> "button/left_stick"
            ControllerButton.RIGHT_STICK -> "button/right_stick"
            ControllerButton.BACK -> "button/back"
            ControllerButton.START -> "button/start"
            ControllerButton.DPAD_UP -> "button/dpad_up"
            ControllerButton.DPAD_DOWN -> "button/dpad_down"
            ControllerButton.DPAD_LEFT -> "button/dpad_left"
            ControllerButton.DPAD_RIGHT -> "button/dpad_right"
        }
        return listOf(ActionBinding.of(LogicalInput.Single(Identifier.fromNamespaceAndPath("controlify", input))))
    }

    private class ActionState(private val id: String) : ControllerActionState {
        override val isRebindable: Boolean
            get() = accessors.containsKey(id) || !locked

        private fun action(): Action? {
            val accessor = accessors[id] ?: return null
            return currentController()?.let { accessor.onOrNull(it) }
        }

        override fun isDown(): Boolean = action()?.latch()?.isLatchActive == true

        override fun justPressed(): Boolean = id in pressed
    }
}

internal object ControllerProbes {
    private const val ACTIVE_THRESHOLD = 0.1f

    @Volatile
    var layer: Identifier? = null

    private val STICK_AXES = listOf(
        "left_stick_up", "left_stick_down", "left_stick_left", "left_stick_right",
        "right_stick_up", "right_stick_down", "right_stick_left", "right_stick_right",
    )

    private val INPUTS = STICK_AXES.map { "axis/$it" } + listOf("axis/left_trigger", "axis/right_trigger") + listOf(
        "south", "east", "west", "north", "left_shoulder", "right_shoulder", "left_stick", "right_stick",
        "back", "start", "guide", "dpad_up", "dpad_down", "dpad_left", "dpad_right",
    ).map { "button/$it" }

    private val probes = HashMap<String, ActionAccessor>()

    fun registerAll(registry: ActionSpecRegistry) {
        val probeLayer = layer ?: return
        for (input in INPUTS) {
            probes[input] = registry.register(
                ActionSpec.builder()
                    .id(Identifier.fromNamespaceAndPath("polycompose", "probe/$input"))
                    .category(Component.translatable("polycompose.controller.category"))
                    .layer(probeLayer)
                    .shouldExpose { false }
                    .build(),
            )
        }
    }

    private fun value(controller: Controller, input: String): Float = probes[input]?.onOrNull(controller)?.continuous()?.continuous ?: 0f

    fun stick(controller: Controller, right: Boolean): Offset {
        val side = if (right) "right_stick" else "left_stick"
        return Offset(
            value(controller, "axis/${side}_right") - value(controller, "axis/${side}_left"),
            value(controller, "axis/${side}_down") - value(controller, "axis/${side}_up"),
        )
    }

    fun activeInputs(controller: Controller): HashSet<String> {
        val active = HashSet<String>()
        for (input in INPUTS) if (value(controller, input) > ACTIVE_THRESHOLD) active += input
        return active
    }
}

internal object ComposeGuiActions {
    val ACTION_BUTTONS = listOf(
        ControllerButton.X,
        ControllerButton.Y,
        ControllerButton.LEFT_STICK,
        ControllerButton.RIGHT_STICK,
        ControllerButton.BACK,
        ControllerButton.START,
    )

    val TAB_BUTTONS = listOf(
        ControllerButton.LEFT_BUMPER,
        ControllerButton.RIGHT_BUMPER,
        ControllerButton.LEFT_TRIGGER,
        ControllerButton.RIGHT_TRIGGER,
    )

    private val registered = EnumMap<ControllerButton, ActionAccessor>(ControllerButton::class.java)

    fun registerAll(registry: ActionSpecRegistry) {
        register(registry, ControllerButton.LEFT_TRIGGER, "gui_left_trigger")
        register(registry, ControllerButton.RIGHT_TRIGGER, "gui_right_trigger")
        register(registry, ControllerButton.RIGHT_STICK, "gui_right_stick")
        register(registry, ControllerButton.START, "gui_start")
        register(registry, ControllerButton.BACK, "gui_back")
    }

    private fun register(registry: ActionSpecRegistry, button: ControllerButton, path: String) {
        registered[button] = registry.register(
            ActionSpec.builder()
                .id(Identifier.fromNamespaceAndPath("polycompose", path))
                .name(Component.translatable("polycompose.binding.$path"))
                .category(Component.translatable("polycompose.controller.category"))
                .layer(BuiltinActionLayers.ANY_SCREEN)
                .build(),
        )
    }

    fun justPressed(controller: Controller, button: ControllerButton): Boolean =
        accessor(button)?.onOrNull(controller)?.pulse()?.consumeAllPulses() == true

    fun glyph(controller: Controller, button: ControllerButton): Component? {
        val accessor = accessor(button) ?: return null
        if (accessor.onOrNull(controller)?.bindings()?.isEmpty() == true) return null
        return ActionGlyphs.action(accessor)
    }

    private fun accessor(button: ControllerButton): ActionAccessor? = when (button) {
        ControllerButton.A -> BuiltinActions.GUI_PRESS
        ControllerButton.B -> BuiltinActions.GUI_BACK
        ControllerButton.X -> BuiltinActions.GUI_ABSTRACT_ACTION_1
        ControllerButton.Y -> BuiltinActions.GUI_ABSTRACT_ACTION_2
        ControllerButton.LEFT_STICK -> BuiltinActions.GUI_ABSTRACT_ACTION_3
        ControllerButton.LEFT_BUMPER -> BuiltinActions.GUI_PREV_TAB
        ControllerButton.RIGHT_BUMPER -> BuiltinActions.GUI_NEXT_TAB
        ControllerButton.DPAD_UP -> BuiltinActions.GUI_NAVI_UP
        ControllerButton.DPAD_DOWN -> BuiltinActions.GUI_NAVI_DOWN
        ControllerButton.DPAD_LEFT -> BuiltinActions.GUI_NAVI_LEFT
        ControllerButton.DPAD_RIGHT -> BuiltinActions.GUI_NAVI_RIGHT
        else -> registered[button]
    }
}
//?}
