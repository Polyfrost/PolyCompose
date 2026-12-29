package org.polyfrost.compose.dispatch

import org.jetbrains.annotations.ApiStatus
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.function.BooleanSupplier
import java.util.function.Consumer

@ApiStatus.Internal
public object GameThread {
    private val tasks = ConcurrentLinkedQueue<Runnable>()

    @Volatile
    private var currentCheck = BooleanSupplier { true }

    @JvmStatic
    public fun bind(isCurrent: BooleanSupplier) {
        currentCheck = isCurrent
    }

    @JvmStatic
    public fun isCurrent(): Boolean = currentCheck.asBoolean

    @JvmStatic
    public fun post(task: Runnable) {
        tasks += task
    }

    @JvmStatic
    public fun runTasks(onFailure: Consumer<Throwable>) {
        if (tasks.isEmpty()) return
        repeat(tasks.size) {
            val task = tasks.poll() ?: return
            runCatching { task.run() }.onFailure(onFailure::accept)
        }
    }
}
