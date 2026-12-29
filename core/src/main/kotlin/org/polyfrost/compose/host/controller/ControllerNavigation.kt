package org.polyfrost.compose.host.controller

public enum class NavigationDirection {
    Up,
    Down,
    Left,
    Right,
    Next,
    Previous,
}

public object ControllerNavigation {
    @Volatile
    private var backend: NavigationBackend? = null

    @Volatile
    private var enabled = false

    @JvmStatic
    public val isEnabled: Boolean
        get() = enabled

    @JvmStatic
    public val isAvailable: Boolean
        get() = backend?.isAvailable() == true

    /**
     * Must be called before any Compose screen opens. Screens opened earlier aren't tracked until reopened,
     * and a `retainsScene` screen opened earlier stays untracked until its scene is disposed with `disposeRetainedScene()`.
     */
    @JvmStatic
    public fun enable() {
        enabled = true
    }

    @JvmStatic
    public fun setActive(active: Boolean) {
        enabled = true
        Controllers.reportActive(active)
    }

    @JvmStatic
    public fun move(direction: NavigationDirection): Boolean = drive { it.move(direction) }

    @JvmStatic
    public fun activate(): Boolean = drive { it.activate() }

    @JvmStatic
    public fun back(): Boolean = drive { it.back() }

    @JvmStatic
    public fun press(button: ControllerButton): Boolean = drive { it.press(button) }

    @JvmStatic
    public fun scroll(x: Float, y: Float): Boolean {
        if (x == 0f && y == 0f) return false
        return drive { it.scroll(x, y) }
    }

    @JvmStatic
    internal fun install(backend: NavigationBackend) {
        this.backend = backend
    }

    private inline fun drive(action: (NavigationBackend) -> Boolean): Boolean {
        val current = backend?.takeIf { it.isAvailable() } ?: return false
        enabled = true
        Controllers.reportActive(true)
        return action(current)
    }
}

internal interface NavigationBackend {
    fun isAvailable(): Boolean

    fun move(direction: NavigationDirection): Boolean

    fun activate(): Boolean

    fun back(): Boolean

    fun press(button: ControllerButton): Boolean

    fun scroll(x: Float, y: Float): Boolean
}
