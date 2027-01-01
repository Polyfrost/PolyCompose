package org.polyfrost.compose.minecraft.render.blaze

//? if >= 1.21.8 {
import java.util.IdentityHashMap
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import org.polyfrost.compose.minecraft.platform.HostEvents

object GuiItemStates {
    private val states = IdentityHashMap<ItemStack, Resolved>()
    private var level: Level? = null
    private var owner: LivingEntity? = null
    private var reused: TrackingItemStackRenderState? = null

    @JvmField
    var replaying: Boolean = false

    @JvmField
    var changesBetweenTicks: Boolean = false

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
        changesBetweenTicks = false
        if (level !== this.level || owner !== this.owner) {
            clear()
            this.level = level
            this.owner = owner
        }
        val resolved = states[stack]
        // mods can add to the identity while drawing, and as the item atlas keys on it, reusing that state would add a new item each frame
        reused = resolved?.state?.takeIf { identitySize(it) == resolved.identitySize }
        return reused
    }

    @JvmStatic
    fun isResolved(state: Any): Boolean = replaying && state === reused

    @JvmStatic
    fun store(stack: ItemStack, state: TrackingItemStackRenderState) {
        if (replaying && !changesBetweenTicks) states[stack] = Resolved(state, identitySize(state))
    }

    private fun identitySize(state: TrackingItemStackRenderState) = (state.modelIdentity as List<*>).size

    private class Resolved(val state: TrackingItemStackRenderState, val identitySize: Int)
}
//?}
