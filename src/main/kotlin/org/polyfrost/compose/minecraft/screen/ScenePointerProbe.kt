@file:Suppress("INVISIBLE_REFERENCE")
@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.minecraft.screen

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.node.HitTestResult
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.platform.PlatformRootForTest

internal class ScenePointerProbe {
    private val roots = ArrayList<PlatformRootForTest>()
    private val result = HitTestResult()

    val listener = object : PlatformContext.RootForTestListener {
        override fun onRootForTestCreated(root: PlatformRootForTest) {
            roots += root
        }

        override fun onRootForTestDisposed(root: PlatformRootForTest) {
            roots -= root
        }
    }

    /**
     * The first root is the scene's main content; any later root is a popup or dialog layer. While a
     * layer is open, every click counts as a hit: focusable popups and dialogs take clicks outside
     * their bounds too, to dismiss themselves.
     */
    fun hits(position: Offset): Boolean {
        if (roots.size > 1) return true
        val root = roots.firstOrNull()?.semanticsOwner?.unmergedRootSemanticsNode?.layoutNode ?: return false
        if (!root.isAttached || !root.isPlaced) return false
        result.clear()
        return try {
            root.hitTest(position, result, PointerType.Mouse)
            result.hasHit()
        } finally {
            result.clear()
        }
    }
}
