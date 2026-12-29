package org.polyfrost.compose.minecraft.hud

import org.polyfrost.compose.minecraft.platform.HostEvents

internal object HudWatch {
    private val layers = ArrayList<HudLayer>()
    private var ticks: AutoCloseable? = null

    fun add(layer: HudLayer) {
        if (layers.none { it === layer }) layers += layer
        if (ticks == null) ticks = HostEvents.onClientTick(::pauseIdle)
    }

    private fun pauseIdle() {
        val now = System.nanoTime()
        layers.removeAll { it.pauseIfIdle(now) }
        if (layers.isNotEmpty()) return
        ticks?.close()
        ticks = null
    }
}
