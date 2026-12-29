// Compose scenes are internal API, but are the only way to render a composition in tests
@file:OptIn(InternalComposeUiApi::class)

package org.polyfrost.compose.minecraft.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.compose.host.ComposeOptions

class SceneDispatcherTest {
    private val handle = SceneHandle.create(PlatformContext.Empty(), ComposeOptions.Default, {}, {})
    private val frames = SceneFrames {}

    @AfterEach
    fun close() = handle.close()

    @Test
    fun effectScrollsAGridWhoseItemsChangedInTheSameFrame() {
        val grid = LazyGridState(450)
        var shown by mutableStateOf((0 until 1500).toList())
        show {
            LaunchedEffect(shown) { if (shown.size < 1500) grid.scrollToItem(0) }
            Grid(grid, shown)
        }
        repeat(3) { frame() }
        shown = shown.filter { it % 3 == 0 }.sortedBy { if (it in 450 until 495) 0 else 1 }
        repeat(3) { frame() }
        assertEquals(0, grid.firstVisibleItemIndex)
    }

    @Test
    fun effectRunsBeforeTheLayoutOfItsFrame() {
        var open by mutableStateOf(false)
        val laidOut = mutableListOf<Dp>()
        show {
            if (open) {
                var size by remember { mutableStateOf(10.dp) }
                LaunchedEffect(Unit) { size = 20.dp }
                Box(
                    Modifier.layout { measurable, constraints ->
                        laidOut += size
                        val placeable = measurable.measure(constraints)
                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                    },
                )
            }
        }
        frame()
        open = true
        frame()
        assertEquals(listOf(20.dp), laidOut)
    }

    @Test
    fun effectStartedByLayoutRunsBeforeDrawing() {
        var open by mutableStateOf(false)
        var ran = false
        show { if (open) BoxWithConstraints { LaunchedEffect(Unit) { ran = true } } }
        frame()
        open = true
        frame()
        assertTrue(ran)
    }

    @Composable
    private fun Grid(state: LazyGridState, shown: List<Int>) {
        LazyVerticalGrid(GridCells.Fixed(9), Modifier.size(360.dp, 200.dp), state) {
            items(shown, key = { it }) { Box(Modifier.height(40.dp)) }
        }
    }

    private fun show(content: @Composable () -> Unit) {
        handle.resize(360, 200, 1f)
        handle.scene.setContent(content = content)
    }

    private fun frame() {
        frames.advance(handle, System.nanoTime(), null)
        handle.rethrow()
    }
}
