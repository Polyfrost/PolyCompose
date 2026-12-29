package org.polyfrost.compose.minecraft.screen

import java.util.Collections
import java.util.IdentityHashMap

internal object OpenScenes {
    private val owners = Collections.newSetFromMap(IdentityHashMap<SceneOwner, Boolean>())
    private val handles = Collections.newSetFromMap(IdentityHashMap<SceneHandle, Boolean>())

    fun add(owner: SceneOwner) {
        owners += owner
    }

    fun remove(owner: SceneOwner) {
        owners -= owner
    }

    fun add(handle: SceneHandle) {
        handles += handle
    }

    fun remove(handle: SceneHandle) {
        handles -= handle
    }

    @JvmStatic
    fun closeAll() {
        val open = owners.toList()
        for (owner in open) owner.destroy()
        for (handle in handles.toList()) handle.close()
        for (owner in open) owner.clear()
    }
}
