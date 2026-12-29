@file:OptIn(InternalCoroutinesApi::class)

package org.polyfrost.compose.dispatch

import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.internal.MainDispatcherFactory
import org.jetbrains.annotations.ApiStatus
import kotlin.coroutines.CoroutineContext

@ApiStatus.Internal
public class GameMainDispatcherFactory : MainDispatcherFactory {
    override val loadPriority: Int get() = Int.MIN_VALUE

    override fun createDispatcher(allFactories: List<MainDispatcherFactory>): MainCoroutineDispatcher = GameMainDispatcher
}

private object GameMainDispatcher : MainCoroutineDispatcher() {
    override val immediate: MainCoroutineDispatcher get() = ImmediateGameMainDispatcher

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        GameThread.post(block)
    }
}

private object ImmediateGameMainDispatcher : MainCoroutineDispatcher() {
    override val immediate: MainCoroutineDispatcher get() = this

    override fun isDispatchNeeded(context: CoroutineContext): Boolean = !GameThread.isCurrent()

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        GameThread.post(block)
    }
}
