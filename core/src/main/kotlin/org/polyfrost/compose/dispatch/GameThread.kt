package org.polyfrost.compose.dispatch

import java.util.concurrent.ConcurrentLinkedQueue
import java.util.function.BooleanSupplier
import java.util.function.Consumer

internal object GameThread {
    private val tasks = ConcurrentLinkedQueue<Runnable>()

    @Volatile
    private var currentCheck = BooleanSupplier { true }

    @JvmStatic
    fun bind(isCurrent: BooleanSupplier) {
        currentCheck = isCurrent
    }

    @JvmStatic
    fun isCurrent(): Boolean = currentCheck.asBoolean

    @JvmStatic
    fun post(task: Runnable) {
        tasks += task
    }

    @JvmStatic
    fun runTasks(onFailure: Consumer<Throwable>) {
        if (tasks.isEmpty()) return
        repeat(tasks.size) {
            val task = tasks.poll() ?: return
            runCatching { task.run() }.onFailure(onFailure::accept)
        }
    }
}
