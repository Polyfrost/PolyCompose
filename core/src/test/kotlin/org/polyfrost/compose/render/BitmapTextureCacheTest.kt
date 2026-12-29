package org.polyfrost.compose.render

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BitmapTextureCacheTest {
    private val closed = ArrayList<String>()
    private val cache = BitmapTextureCache<String>(releaseFrames = 10)
    private val screen = Any()
    private val other = Any()
    private val icon = PolyBitmap(1, 1, ByteArray(4))
    private val hud = PolyBitmap(1, 1, ByteArray(4))

    private fun frames(count: Int) = repeat(count) { cache.endFrame(closed::add) }

    @Test
    fun keepsOnlyWhatTheUserDrew() {
        cache.drawnBy(screen) { cache.add(icon, "icon") }
        cache.add(hud, "hud")
        cache.keep(screen)
        frames(100)
        assertEquals(listOf("hud"), closed)
        cache.unkeep(screen)
        frames(10)
        assertEquals(listOf("hud"), closed)
        frames(1)
        assertEquals(listOf("hud", "icon"), closed)
    }

    @Test
    fun keepsImagesMissingFromTheLastFrames() {
        cache.drawnBy(screen) { cache.add(icon, "icon") }
        frames(5)
        cache.drawnBy(screen) {}
        cache.keep(screen)
        frames(100)
        assertTrue(closed.isEmpty())
    }

    @Test
    fun anImageDrawnByAnotherUserFollowsThatUser() {
        cache.drawnBy(screen) { cache.add(icon, "icon") }
        cache.keep(screen)
        frames(50)
        cache.drawnBy(other) { cache.get(icon) }
        frames(11)
        assertEquals(listOf("icon"), closed)
    }

    @Test
    fun drawingWithoutAUserLeavesTheKeep() {
        cache.drawnBy(screen) { cache.add(icon, "icon") }
        cache.keep(screen)
        cache.get(icon)
        frames(100)
        assertTrue(closed.isEmpty())
    }
}
