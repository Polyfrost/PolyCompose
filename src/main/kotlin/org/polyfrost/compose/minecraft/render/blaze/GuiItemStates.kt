package org.polyfrost.compose.minecraft.render.blaze

//? if >= 26.2 {
import java.util.IdentityHashMap
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import org.polyfrost.compose.minecraft.platform.HostEvents

// Everything vanilla resolves an item model from moves on client ticks, so replayed items share one resolved state per tick.
// Vanilla only reads a state once it's resolved, so several GuiItemRenderStates can point at the same one.
object GuiItemStates {
    private val states = IdentityHashMap<ItemStack, TrackingItemStackRenderState>()
    private var level: Level? = null
    private var owner: LivingEntity? = null
    private var reused: TrackingItemStackRenderState? = null

    @JvmField
    var replaying: Boolean = false

    init {
        HostEvents.onClientTick(::clear)
        HostEvents.onResourcesReloaded(::clear)
    }

    private fun clear() {
        states.clear()
        level = null
        owner = null
        reused = null
    }

    @JvmStatic
    fun find(stack: ItemStack, level: Level?, owner: LivingEntity?): TrackingItemStackRenderState? {
        if (!replaying) return null
        if (level !== this.level || owner !== this.owner) {
            clear()
            this.level = level
            this.owner = owner
        }
        return states[stack].also { reused = it }
    }

    @JvmStatic
    fun isResolved(state: Any): Boolean = replaying && state === reused

    @JvmStatic
    fun store(stack: ItemStack, state: TrackingItemStackRenderState) {
        if (replaying) states[stack] = state
    }
}
//?}
