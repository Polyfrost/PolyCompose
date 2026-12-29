// Compose scenes are internal API, but are the only way to render a composition in tests
@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.minecraft.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.window.Popup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.polyfrost.compose.host.ComposeOptions

class SceneFailureTest {
    // coroutines copy the exceptions they pass on while assertions are on, but not one without a public constructor
    private val thrown = object : IllegalStateException("broken") {}

    private var broken by mutableStateOf(false)

    private fun fail(): Nothing = throw thrown

    @Test
    fun recompositionIsTheCause() = expectCause { if (broken) fail() }

    @Test
    fun layoutIsTheCause() = expectCause {
        Box(
            Modifier.layout { measurable, constraints ->
                if (broken) fail()
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            },
        )
    }

    @Test
    fun drawingIsTheCause() = expectCause { Box(Modifier.fillMaxSize().drawBehind { if (broken) fail() }) }

    @Test
    fun effectIsTheCause() = expectCause { LaunchedEffect(broken) { if (broken) fail() } }

    @Test
    fun popupIsTheCause() = expectCause { if (broken) Popup { fail() } }

    @Test
    fun recompositionOutranksWhatItBreaksLater() {
        val handle = scene { if (broken) fail() }
        broken = true
        val failure = handle.failure {
            frame(handle)
            error("a later phase tripped over it")
        }
        assertSame(thrown, failure?.cause)
    }

    @Test
    fun clickHandlerCountsAsInput() {
        val handle = scene { Box(Modifier.fillMaxSize().clickable(null, null) { fail() }) }
        val failure = handle.failure(input = true) { click(handle) }
        assertSame(thrown, failure?.cause)
        assertEquals(true, failure?.duringInput)
    }

    @Test
    fun olderFailureFoundDuringInputIsNotInput() {
        val handle = scene { if (broken) fail() }
        broken = true
        frame(handle)
        val failure = handle.failure(input = true) { click(handle) }
        assertSame(thrown, failure?.cause)
        assertEquals(false, failure?.duringInput)
    }

    private fun expectCause(content: @Composable () -> Unit) {
        val handle = scene(content)
        assertNull(handle.failure { frame(handle) })
        broken = true
        val failure = handle.failure { frame(handle) }
        assertSame(thrown, failure?.cause)
        assertEquals(false, failure?.duringInput)
    }

    private fun scene(content: @Composable () -> Unit): SceneHandle {
        val handle = SceneHandle.create(PlatformContext.Empty(), ComposeOptions.Default, {}, {})
        handle.resize(100, 100, 1f)
        handle.scene.setContent(content = content)
        frame(handle)
        return handle
    }

    private fun frame(handle: SceneHandle) {
        Snapshot.sendApplyNotifications()
        handle.recomposer.performFrame(System.nanoTime())
        handle.scene.measureAndLayout()
        handle.scene.draw(Canvas(ImageBitmap(100, 100)))
    }

    private fun click(handle: SceneHandle) {
        val at = Offset(50f, 50f)
        handle.scene.sendPointerEvent(PointerEventType.Press, at, button = PointerButton.Primary)
        handle.scene.sendPointerEvent(PointerEventType.Release, at, button = PointerButton.Primary)
    }

    private fun SceneHandle.failure(input: Boolean = false, block: () -> Unit): SceneFailure? {
        var failure: SceneFailure? = null
        guard(input, { failure = it }, block)
        return failure
    }
}
