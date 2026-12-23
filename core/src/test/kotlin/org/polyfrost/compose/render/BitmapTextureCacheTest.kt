package org.polyfrost.compose.render

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BitmapTextureCacheTest {
    private val closed = ArrayList<String>()
    private val cache = BitmapTextureCache<String>(releaseFrames = 10)
    private val bitmap = PolyBitmap(1, 1, ByteArray(4))

    private fun frames(count: Int) = repeat(count) { cache.endFrame(closed::add) }

    @Test
    fun heldTexturesStillExpireWhenIdle() {
        cache.add(bitmap, "icon")
        cache.pin(listOf(bitmap), hold = true)
        frames(12)
        assertEquals(listOf("icon"), closed)
    }

    @Test
    fun keptTexturesSurviveIdleFramesUntilUnkept() {
        cache.add(bitmap, "icon")
        val pin = cache.pin(listOf(bitmap), hold = true)
        pin.keep()
        pin.keep()
        frames(100)
        assertTrue(closed.isEmpty())
        assertTrue(pin.intact())
        pin.unkeep()
        frames(25)
        assertEquals(listOf("icon"), closed)
    }

    @Test
    fun releaseEndsTheKeep() {
        cache.add(bitmap, "icon")
        val pin = cache.pin(listOf(bitmap), hold = true)
        pin.keep()
        frames(50)
        pin.release()
        frames(25)
        assertEquals(listOf("icon"), closed)
    }
}
