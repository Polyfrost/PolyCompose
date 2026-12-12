@file:Suppress("INVISIBLE_REFERENCE")

package org.polyfrost.compose.minecraft.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.node.HitTestResult
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireOwner

internal class ScenePointerProbe {
    private var node: Node? = null
    private val result = HitTestResult()

    @Composable
    fun Anchor() {
        Layout(Element(this)) { _, _ -> layout(0, 0) {} }
    }

    fun hits(position: Offset): Boolean {
        val node = node ?: return false
        if (!node.isAttached) return false
        val root = node.requireOwner().root
        if (!root.isPlaced) return false
        result.clear()
        return try {
            root.hitTest(position, result, PointerType.Mouse)
            result.hasHit()
        } finally {
            result.clear()
        }
    }

    private class Element(private val probe: ScenePointerProbe) : ModifierNodeElement<Node>() {
        override fun create(): Node = Node(probe)

        override fun update(node: Node) {
            node.probe = probe
        }

        override fun equals(other: Any?): Boolean = other is Element && other.probe === probe

        override fun hashCode(): Int = System.identityHashCode(probe)
    }

    private class Node(var probe: ScenePointerProbe) : Modifier.Node() {
        override fun onAttach() {
            probe.node = this
        }

        override fun onDetach() {
            if (probe.node === this) probe.node = null
        }
    }
}
