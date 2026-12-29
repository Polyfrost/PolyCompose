package org.polyfrost.compose.minecraft.font

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UnihexGlyphsTest {
    @Test
    fun keepsNarrowAndWideGlyphsOfABlockApart() {
        val narrow = Unihex(IntArray(16) { (0x8001 + it) shl 16 }, 0, 15)
        val wide = Unihex(IntArray(16) { 0x12348000 + it }, -3, 128)
        val glyphs = UnihexGlyphs()
        glyphs[0x10FF80] = narrow
        glyphs[0x10FF81] = wide

        val seen = HashMap<Int, Unihex>()
        glyphs.forEach { cp, glyph -> seen[cp] = glyph }
        assertEquals(setOf(0x10FF80, 0x10FF81), seen.keys)
        for ((cp, expected) in mapOf(0x10FF80 to narrow, 0x10FF81 to wide)) {
            assertTrue(cp in glyphs)
            for (glyph in listOf(glyphs[cp], seen[cp])) {
                assertArrayEquals(expected.rows, glyph?.rows)
                assertEquals(expected.left, glyph?.left)
                assertEquals(expected.right, glyph?.right)
            }
        }
        assertFalse(0x10FF82 in glyphs)
        assertNull(glyphs[0x41])
    }
}
