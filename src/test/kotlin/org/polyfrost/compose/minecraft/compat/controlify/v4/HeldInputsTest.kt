package org.polyfrost.compose.minecraft.compat.controlify.v4

//? if controlify4 {
import net.minecraft.resources.Identifier
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HeldInputsTest {
    private val stick = Identifier.fromNamespaceAndPath("controlify", "axis/right_stick_right")

    @Test
    fun newMappingDropsHeldValues() {
        val mapping = Any()
        val held = HeldInputs(mapping)
        assertEquals(0f, held.move(stick, 0.8f))
        assertFalse(held.remap(mapping))
        assertEquals(0.8f, held.values[stick])

        assertTrue(held.remap(Any()))
        assertTrue(held.values.isEmpty())
        assertEquals(0f, held.move(stick, 0.6f))
    }

    @Test
    fun releaseDropsTheValue() {
        val held = HeldInputs(null)
        held.move(stick, 1f)
        assertEquals(1f, held.move(stick, 0f))
        assertTrue(held.values.isEmpty())
    }
}
//?}
