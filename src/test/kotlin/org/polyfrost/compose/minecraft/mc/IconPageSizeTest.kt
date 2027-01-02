package org.polyfrost.compose.minecraft.mc

//? if < 1.21.8 {
/*import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class IconPageSizeTest {
    private val second = 1_000_000_000L

    @Test
    fun `an icon at rest uses the size it is drawn at`() {
        for (size in listOf(32, 40, 48, 53)) {
            val page = IconPageSize()
            page.rest(size, 2)
            assertEquals(size, page.px)
            page.drawn(size, 0)
            assertEquals(size, page.px)
        }
    }

    @Test
    fun `repeated animations only use the rest and the reserved size`() {
        val page = IconPageSize()
        page.rest(48, 2)
        val frame = second / 60
        var now = 0L
        repeat(5) {
            for (size in (72 downTo 48) + List(20) { 48 }) {
                now += frame
                page.drawn(size, now)
                page.settle(now)
                assertEquals(96, page.px)
            }
        }
        assertEquals(96, page.reservedPx)
        page.settle(now + second)
        assertEquals(48, page.px)
    }

    @Test
    fun `an icon drawn at two sizes keeps one page`() {
        val page = IconPageSize()
        page.drawn(32, 0)
        page.drawn(48, 0)
        val px = page.px
        for (frame in 1L..20L) {
            page.drawn(32, frame * second / 4)
            page.drawn(48, frame * second / 4)
            page.settle(frame * second / 4)
            assertEquals(px, page.px)
        }
    }

    @Test
    fun `an icon that stays at another scale settles on that size`() {
        val page = IconPageSize()
        page.rest(40, 4)
        for (size in listOf(60, 80, 160, 30)) {
            page.drawn(size, 0)
            assertTrue(page.px >= size)
            page.drawn(size, second)
            page.settle(second)
            page.drawn(size, second)
            page.settle(2 * second)
            assertEquals(size, page.px)
        }
    }

    @Test
    fun `sizes stay within the largest page`() {
        val page = IconPageSize()
        page.rest(300, 2)
        page.drawn(450, 0)
        assertEquals(464, page.px)
        page.drawn(2000, 1)
        assertEquals(512, page.px)
    }
}
*///?}
