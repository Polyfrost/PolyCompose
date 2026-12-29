@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.minecraft.screen

import androidx.compose.runtime.State
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.PlatformArchitectureComponentsOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventInfo

internal class SceneBack :
    PlatformArchitectureComponentsOwner by ComposeSceneContextImpl.platformContext.architectureComponentsOwner,
    NavigationEventDispatcherOwner {
    private var handled = false
    private val input = DirectNavigationEventInput()

    override val navigationEventDispatcher = NavigationEventDispatcher { handled = false }

    override val navigationEventDispatcherOwner: NavigationEventDispatcherOwner get() = this

    init {
        navigationEventDispatcher.addInput(input)
    }

    fun dispatch(): Boolean {
        val history = navigationEventDispatcher.history.value
        val top = history.mergedHistory.getOrNull(history.currentIndex)
        val reads = ArrayList<Any>()
        handled = true
        Snapshot.observe(readObserver = { reads += it }) { input.backCompleted() }
        return handled && !(isPopup(top) && isMissingDismissRequest(reads))
    }

    private fun isPopup(info: NavigationEventInfo?): Boolean = info?.javaClass?.name?.startsWith(COMPOSE_WINDOW_PACKAGE) == true

    private fun isMissingDismissRequest(reads: List<Any>): Boolean {
        val request = reads.singleOrNull() as? State<*> ?: return false
        return request.value == null
    }

    private companion object {
        const val COMPOSE_WINDOW_PACKAGE = "androidx.compose.ui.window."
    }
}
