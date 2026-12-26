package org.polyfrost.compose.minecraft.compat.controlify.v4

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
import dev.isxander.controlify.api.controllermanager.ControllerEvents
import dev.isxander.controlify.api.gui.font.ActionGlyphs
import dev.isxander.controlify.api.input.LogicalInput
import dev.isxander.controlify.api.utils.event.EventSource
import dev.isxander.controlify.impl.Controlify
import dev.isxander.controlify.impl.controller.input.InputComponentImpl
import dev.isxander.controlify.impl.input.signal.PhysicalInputSignal
import java.util.EnumMap
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.host.controller.ControllerActionSpec
import org.polyfrost.compose.host.controller.ControllerActionState
import org.polyfrost.compose.host.controller.ControllerBackend
import org.polyfrost.compose.host.controller.ControllerButton
import org.polyfrost.compose.host.controller.ControllerContext
import org.polyfrost.compose.minecraft.platform.LoadedMods
import org.polyfrost.compose.minecraft.platform.McScreens
import org.polyfrost.compose.minecraft.platform.McWindow

private const val DIGITAL_THRESHOLD = 0.5f

internal object ControlifyActions : ControllerBackend {
    private val LOGGER = LogManager.getLogger("PolyCompose/Controller")

    private val pending = LinkedHashMap<String, ControllerActionSpec>()

    private val accessors = ConcurrentHashMap<String, ActionAccessor>()

    private val defaults = ConcurrentHashMap<Identifier, List<ActionBinding>>()

    private val radial = ConcurrentHashMap.newKeySet<Identifier>()

    @Volatile
    private var locked = false

    private var openRegistry: ActionSpecRegistry? = null

    @Volatile
    var captureLayer: Identifier? = null

    @Volatile
    private var pressed: Set<String> = emptySet()

    @Volatile
    private var rawUsed = false

    @Volatile
    private var rawHeld: Set<String> = emptySet()

    @Volatile
    private var rawPressed: Set<String> = emptySet()

    private val rawPresses = ControllerInputs.Presses(DIGITAL_THRESHOLD)

    override fun register(spec: ControllerActionSpec): ControllerActionState {
        synchronized(pending) {
            if (!locked) {
                pending.putIfAbsent(spec.id, spec)
            } else if (!accessors.containsKey(spec.id) && !registerInOpenRegistry(spec)) {
                LOGGER.debug("Controlify actions are locked, {} reads its default button directly", spec.id)
                rawUsed = true
            }
        }
        return ActionState(spec.id, inputFor(spec.defaultButton), spec.context)
    }

    override fun stick(right: Boolean): Offset {
        val controller = currentController() ?: return Offset.Zero
        return ControllerInputs.stick(controller, right)
    }

    fun registerPending(registry: ActionSpecRegistry) {
        val specs = synchronized(pending) {
            locked = true
            openRegistry = registry
            pending.values.toList().also { pending.clear() }
        }
        for (spec in specs) {
            try {
                register(registry, spec)
            } catch (e: RuntimeException) {
                rawUsed = true
                LOGGER.warn("Could not register the controller action {}, it reads its default button directly", spec.id, e)
            }
        }
    }

    private fun registerInOpenRegistry(spec: ControllerActionSpec): Boolean {
        val registry = openRegistry ?: return false
        return try {
            register(registry, spec)
        } catch (_: IllegalStateException) {
            openRegistry = null
            false
        } catch (e: RuntimeException) {
            LOGGER.warn("Could not register the controller action {}", spec.id, e)
            false
        }
    }

    private fun register(registry: ActionSpecRegistry, spec: ControllerActionSpec): Boolean {
        val id = Identifier.tryParse(spec.id)
        if (id == null) {
            LOGGER.warn("{} is not a valid controller action ID, it reads its default button directly", spec.id)
            rawUsed = true
            return false
        }
        defaults[id] = bindingsFor(spec.defaultButton)
        if (spec.radial && spec.context != ControllerContext.Screens) radial += id
        try {
            accessors[spec.id] = registry.register(
                ActionSpec.builder()
                    .id(id)
                    .name(Component.translatable(spec.name))
                    .category(Component.translatableWithFallback(spec.category, LoadedMods.name(spec.category) ?: spec.category))
                    .layer(*layersFor(spec.context))
                    .build(),
            )
            return true
        } catch (e: RuntimeException) {
            defaults.remove(id)
            radial.remove(id)
            throw e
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
        controller?.let(ControllerInputs::attach)
        ControlifyApi.get().connectedControllers.forEach(ControllerInputs::attach)
        pressed = if (controller == null) emptySet() else accessors.filterValues { it.onOrNull(controller)?.pulse()?.consumeAllPulses() == true }.keys
        val tapped = if (controller == null) emptySet() else rawPresses.drain(controller)
        rawPressed = if (rawUsed) tapped else emptySet()
        rawHeld = if (controller == null || !rawUsed) emptySet() else ControllerInputs.activeInputs(controller, DIGITAL_THRESHOLD)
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
        val input = inputFor(button) ?: return emptyList()
        return listOf(ActionBinding.of(LogicalInput.Single(Identifier.fromNamespaceAndPath("controlify", input))))
    }

    private fun inputFor(button: ControllerButton): String? = when (button) {
        ControllerButton.NONE -> null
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

    private class ActionState(private val id: String, private val input: String?, private val context: ControllerContext) : ControllerActionState {
        override val isRebindable: Boolean
            get() = accessors.containsKey(id) || !locked

        private fun action(accessor: ActionAccessor): Action? = currentController()?.let { accessor.onOrNull(it) }

        private fun raw(inputs: Set<String>): Boolean = locked && input != null && input in inputs && acceptsInput() && applies()

        private fun acceptsInput(): Boolean =
            McWindow.isActive() || Controlify.instance().config().settings.globalSettings().outOfFocusInput

        private fun applies(): Boolean {
            val screen = McScreens.current()
            return when (context) {
                ControllerContext.Gameplay -> screen == null && Minecraft.getInstance().let { it.level != null && it.player != null }
                ControllerContext.Screens -> screen != null
                ControllerContext.Anywhere -> true
            }
        }

        override fun isDown(): Boolean {
            val accessor = accessors[id] ?: return raw(rawHeld)
            return action(accessor)?.latch()?.isLatchActive == true
        }

        override fun justPressed(): Boolean = if (accessors.containsKey(id)) id in pressed else raw(rawPressed)
    }
}

internal object ControllerInputs {
    const val ACTIVE_THRESHOLD = 0.1f

    private val LOGGER = LogManager.getLogger("PolyCompose/Controller")

    private val values = ConcurrentHashMap<String, ConcurrentHashMap<Identifier, Float>>()

    private val subscriptions = ConcurrentHashMap<String, EventSource.Subscription>()

    private val attached = ConcurrentHashMap<String, Controller>()

    private val presses = CopyOnWriteArrayList<Presses>()

    private val LEFT_STICK = StickAxes("left_stick")

    private val RIGHT_STICK = StickAxes("right_stick")

    private class StickAxes(stick: String) {
        val up = axis(stick, "up")
        val down = axis(stick, "down")
        val left = axis(stick, "left")
        val right = axis(stick, "right")

        private fun axis(stick: String, direction: String) = Identifier.fromNamespaceAndPath("controlify", "axis/${stick}_$direction")
    }

    /** Collects inputs that crossed [threshold] since the last [drain], so a tap between two ticks still counts. Only the drained controller's taps are kept. */
    class Presses(private val threshold: Float) {
        private val pending = ConcurrentHashMap<String, MutableSet<String>>()

        init {
            presses += this
        }

        fun record(uid: String, input: Identifier, before: Float, after: Float) {
            if (input.namespace != "controlify" || before > threshold || after <= threshold) return
            pending.computeIfAbsent(uid) { ConcurrentHashMap.newKeySet() } += input.path
        }

        fun drain(controller: Controller): Set<String> {
            val uid = controller.uid()
            pending.keys.removeIf { it != uid }
            val inputs = pending[uid] ?: return emptySet()
            val drained = HashSet<String>()
            val iterator = inputs.iterator()
            while (iterator.hasNext()) {
                drained += iterator.next()
                iterator.remove()
            }
            return drained
        }

        fun forget(uid: String) {
            pending.remove(uid)
        }

        fun clear() {
            pending.clear()
        }
    }

    fun install() {
        ControllerEvents.CONTROLLER_CONNECTED.subscribeForever { attach(it.controller()) }
        ControllerEvents.CONTROLLER_DISCONNECTED.subscribeForever { detach(it.controller()) }
        ControllerEvents.DISCOVERY_COMPLETED.subscribeForever { api -> api.connectedControllers.forEach(::attach) }
    }

    @Synchronized
    fun attach(controller: Controller) {
        val uid = controller.uid()
        if (attached.put(uid, controller) === controller) return
        subscriptions.remove(uid)?.close()
        values.remove(uid)
        try {
            val component = controller.input() as? InputComponentImpl ?: return
            val held = HeldInputs(component.controllerMapping())
            values[uid] = held.values
            subscriptions[uid] = component.inputPipeline().sourceProcessedPhysicalSignals().subscribe { signal ->
                if (held.remap(component.controllerMapping())) {
                    for (tracker in presses) tracker.forget(uid)
                }
                if (signal is PhysicalInputSignal.AxisMoved) {
                    val input = signal.input()
                    val value = signal.value()
                    val before = held.move(input, value)
                    for (tracker in presses) tracker.record(uid, input, before, value)
                }
            }
        } catch (e: LinkageError) {
            values.remove(uid)
            LOGGER.warn("Could not read controller input from this Controlify version", e)
        }
    }

    @Synchronized
    private fun detach(controller: Controller) {
        val uid = controller.uid()
        attached.remove(uid)
        subscriptions.remove(uid)?.close()
        values.remove(uid)
        for (tracker in presses) tracker.forget(uid)
    }

    private fun value(controller: Controller, input: Identifier): Float = values[controller.uid()]?.get(input) ?: 0f

    fun stick(controller: Controller, right: Boolean): Offset {
        val axes = if (right) RIGHT_STICK else LEFT_STICK
        return Offset(
            value(controller, axes.right) - value(controller, axes.left),
            value(controller, axes.down) - value(controller, axes.up),
        )
    }

    fun activeInputs(controller: Controller, threshold: Float = ACTIVE_THRESHOLD): HashSet<String> {
        val active = HashSet<String>()
        val held = values[controller.uid()] ?: return active
        for ((input, value) in held) if (value > threshold && input.namespace == "controlify") active += input.path
        return active
    }
}

/** Input values read under one controller mapping. They are dropped when it changes, because releases may then arrive under another ID or not at all. */
internal class HeldInputs(private var mapping: Any?) {
    val values = ConcurrentHashMap<Identifier, Float>()

    fun remap(current: Any?): Boolean {
        if (current === mapping) return false
        mapping = current
        values.clear()
        return true
    }

    fun move(input: Identifier, value: Float): Float = (if (value > 0f) values.put(input, value) else values.remove(input)) ?: 0f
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

    private var scrollUp: ActionAccessor? = null
    var scrollDown: ActionAccessor? = null
        private set
    private var scrollLeft: ActionAccessor? = null
    private var scrollRight: ActionAccessor? = null

    fun scroll(controller: Controller): Offset = Offset(
        axis(scrollRight, controller) - axis(scrollLeft, controller),
        axis(scrollDown, controller) - axis(scrollUp, controller),
    )

    private fun axis(accessor: ActionAccessor?, controller: Controller): Float =
        accessor?.onOrNull(controller)?.continuous()?.continuous ?: 0f

    fun registerAll(registry: ActionSpecRegistry) {
        scrollUp = register(registry, "gui_scroll_up")
        scrollDown = register(registry, "gui_scroll_down")
        scrollLeft = register(registry, "gui_scroll_left")
        scrollRight = register(registry, "gui_scroll_right")
        register(registry, ControllerButton.LEFT_TRIGGER, "gui_left_trigger")
        register(registry, ControllerButton.RIGHT_TRIGGER, "gui_right_trigger")
        register(registry, ControllerButton.RIGHT_STICK, "gui_right_stick")
        register(registry, ControllerButton.START, "gui_start")
        register(registry, ControllerButton.BACK, "gui_back")
    }

    private fun register(registry: ActionSpecRegistry, button: ControllerButton, path: String) {
        registered[button] = register(registry, path)
    }

    private fun register(registry: ActionSpecRegistry, path: String): ActionAccessor = registry.register(
        ActionSpec.builder()
            .id(Identifier.fromNamespaceAndPath("polycompose", path))
            .name(Component.translatable("polycompose.binding.$path"))
            .category(Component.translatable("polycompose.controller.category"))
            .layer(BuiltinActionLayers.ANY_SCREEN)
            .build(),
    )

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
