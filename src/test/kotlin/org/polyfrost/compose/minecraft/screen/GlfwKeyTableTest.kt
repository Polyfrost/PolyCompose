package org.polyfrost.compose.minecraft.screen

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class GlfwKeyTableTest {
    @Test
    fun `keys act as what they print`() {
        assertEquals('A'.code, GlfwKeyTable.fromName('Q'.code, "a"))
        assertEquals('Z'.code, GlfwKeyTable.fromName('W'.code, "z"))
        assertEquals('M'.code, GlfwKeyTable.fromName(';'.code, "m"))
        assertEquals(';'.code, GlfwKeyTable.fromName('Z'.code, ";"))
    }

    @Test
    fun `keys without a US counterpart keep their position`() {
        assertEquals('C'.code, GlfwKeyTable.fromName('C'.code, "с"))
        assertEquals('['.code, GlfwKeyTable.fromName('['.code, "ß"))
        assertEquals('='.code, GlfwKeyTable.fromName('='.code, "+"))
        assertEquals('A'.code, GlfwKeyTable.fromName('A'.code, null))
    }

    @Test
    fun `digits and the numpad keep their position`() {
        for (key in listOf('1'.code, '6'.code, 320, 331)) assertFalse(GlfwKeyTable.followsLayout(key))
    }
}
