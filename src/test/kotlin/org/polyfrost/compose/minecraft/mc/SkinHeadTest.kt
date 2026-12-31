package org.polyfrost.compose.minecraft.mc

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.compose.render.PolyBitmap

class SkinHeadTest {
    private fun skin(width: Int, height: Int, alpha: (Int, Int) -> Int = { _, _ -> 255 }): PolyBitmap {
        val out = ByteArray(width * height * 4)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val i = (y * width + x) * 4
                out[i] = x.toByte()
                out[i + 1] = y.toByte()
                out[i + 2] = (x + y).toByte()
                out[i + 3] = alpha(x, y).toByte()
            }
        }
        return PolyBitmap(width, height, out)
    }

    private fun PolyBitmap.pixel(x: Int, y: Int): List<Int> = List(4) { pixels[(y * width + x) * 4 + it].toInt() and 0xFF }

    @Test
    fun `cuts the face and hat out of a skin`() {
        val head = checkNotNull(McPlayerFaces.headOf(skin(64, 64)))
        assertTrue(head.hasHat)
        assertEquals(16 to 8, head.pixels.width to head.pixels.height)
        assertEquals(listOf(8, 8, 16, 255), head.pixels.pixel(0, 0))
        assertEquals(listOf(15, 15, 30, 255), head.pixels.pixel(7, 7))
        assertEquals(listOf(40, 8, 48, 255), head.pixels.pixel(8, 0))
        assertEquals(listOf(47, 15, 62, 255), head.pixels.pixel(15, 7))
    }

    @Test
    fun `an old skin only has a hat when its hat area has transparent pixels`() {
        val opaque = checkNotNull(McPlayerFaces.headOf(skin(64, 32)))
        assertFalse(opaque.hasHat)
        assertEquals(listOf(0, 0, 0, 0), opaque.pixels.pixel(8, 0))
        val clear = checkNotNull(McPlayerFaces.headOf(skin(64, 32) { x, y -> if (x == 63 && y == 31) 0 else 255 }))
        assertTrue(clear.hasHat)
        assertEquals(listOf(40, 8, 48, 255), clear.pixels.pixel(8, 0))
    }

    @Test
    fun `large skins are sampled down`() {
        val head = checkNotNull(McPlayerFaces.headOf(skin(1024, 1024)))
        assertEquals(128 to 64, head.pixels.width to head.pixels.height)
        assertEquals(listOf(130, 128, 2, 255), head.pixels.pixel(1, 0))
    }

    @Test
    fun `images that are not skins have no head`() {
        assertNull(McPlayerFaces.headOf(skin(32, 32)))
        assertNull(McPlayerFaces.headOf(skin(64, 8)))
    }
}
