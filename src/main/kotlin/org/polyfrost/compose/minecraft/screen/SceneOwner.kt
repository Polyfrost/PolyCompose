@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.minecraft.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.DefaultArchitectureComponentsOwner
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.enableSavedStateHandles
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.polyfrost.compose.host.HostErrors

internal class SceneOwner private constructor(
    private val viewModels: ViewModelStore,
    private var savedValues: Map<String, List<Any?>>?,
    val recovered: Boolean,
) {
    constructor() : this(ViewModelStore(), null, false)

    val components = DefaultArchitectureComponentsOwner(viewModelStore = viewModels, enforceMainThread = false)

    private var values: SaveableStateRegistry? = null
    private var openedAt = 0L
    private var handedOver = false

    val viewModelStoreOwner: ViewModelStoreOwner get() = components

    val state: State get() = components.lifecycle.currentState

    init {
        components.enableSavedStateHandles()
        moveTo(State.CREATED)
    }

    fun moveTo(next: State) {
        if (state == State.DESTROYED) return
        if (next == State.DESTROYED) OpenScenes.remove(this) else if (next > State.CREATED) OpenScenes.add(this)
        components.lifecycle.currentState = next
    }

    @Composable
    fun savedValues(): ProvidedValue<SaveableStateRegistry?> {
        val registry = remember(this) { openValues() }
        DisposableEffect(registry) {
            onDispose { if (values === registry) values = null }
        }
        return LocalSaveableStateRegistry provides registry
    }

    private fun openValues(): SaveableStateRegistry {
        if (openedAt == 0L) openedAt = System.nanoTime()
        val registry = SaveableStateRegistry(savedValues) { true }
        savedValues = null
        values = registry
        return registry
    }

    fun keepValues() {
        val registry = values ?: return
        savedValues = try {
            registry.performSave()
        } catch (t: Throwable) {
            HostErrors.warn("The saved state of a Compose scene could not be kept", t, LOGGER)
            null
        }
    }

    fun afterFailure(): SceneOwner {
        if (recovered && (openedAt == 0L || System.nanoTime() - openedAt < SETTLED_NANOS)) return SceneOwner()
        keepValues()
        handedOver = true
        return SceneOwner(viewModels, savedValues, true).also(OpenScenes::add)
    }

    inline fun close(closeContent: () -> Unit) {
        destroy()
        closeContent()
        clear()
    }

    fun destroy() {
        try {
            moveTo(State.DESTROYED)
        } catch (t: Throwable) {
            HostErrors.error("A lifecycle observer failed while its Compose scene was closing", t, LOGGER)
        }
    }

    fun clear() {
        if (handedOver) return
        try {
            viewModels.clear()
        } catch (t: Throwable) {
            HostErrors.error("A ViewModel failed while its Compose scene was closing", t, LOGGER)
        }
    }

    private companion object {
        val LOGGER: Logger = LogManager.getLogger("PolyCompose/Scene")
        const val SETTLED_NANOS = 5_000_000_000L
    }
}
