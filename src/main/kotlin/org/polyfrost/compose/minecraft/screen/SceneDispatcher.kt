package org.polyfrost.compose.minecraft.screen

import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import net.minecraft.client.Minecraft
import org.polyfrost.compose.minecraft.platform.RenderThread

// Never runs work inside dispatch, as an effect that starts while Compose applies changes can lay out parts that aren't ready
internal class SceneDispatcher : CoroutineDispatcher() {
    private val queue = ConcurrentLinkedQueue<Runnable>()
    private val scheduled = AtomicBoolean()
    private val scheduledRun = Runnable {
        scheduled.set(false)
        runQueued()
    }

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        queue.add(block)
        // There is no game in tests
        if (Minecraft.getInstance() != null && scheduled.compareAndSet(false, true)) RenderThread.schedule(scheduledRun)
    }

    fun runQueued() {
        while (true) (queue.poll() ?: return).run()
    }
}
