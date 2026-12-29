package org.polyfrost.compose.minecraft.font

internal class Unihex(val rows: IntArray, val left: Int, val right: Int)

// packed into blocks because the game's font has over 100,000 of these glyphs, which take 18 MB as separate objects
internal class UnihexGlyphs {
    private class Block {
        val present = BooleanArray(SIZE)
        val bounds = ByteArray(SIZE * 2)
        val high = ShortArray(SIZE * ROWS)

        // only glyphs over 16 pixels wide use the low half, and the game's font has none
        var low: ShortArray? = null
    }

    private val blocks = HashMap<Int, Block>()

    fun isEmpty(): Boolean = blocks.isEmpty()

    operator fun contains(cp: Int): Boolean = blocks[cp shr BITS]?.present?.get(cp and MASK) == true

    operator fun get(cp: Int): Unihex? {
        val block = blocks[cp shr BITS] ?: return null
        val i = cp and MASK
        return if (block.present[i]) read(block, i) else null
    }

    operator fun set(cp: Int, glyph: Unihex) {
        val block = blocks.getOrPut(cp shr BITS, ::Block)
        val i = cp and MASK
        block.present[i] = true
        block.bounds[i * 2] = glyph.left.toByte()
        block.bounds[i * 2 + 1] = glyph.right.toByte()
        for (r in 0 until ROWS) {
            val row = glyph.rows[r]
            block.high[i * ROWS + r] = (row ushr 16).toShort()
            val low = row.toShort()
            if (low.toInt() != 0 || block.low != null) (block.low ?: ShortArray(SIZE * ROWS).also { block.low = it })[i * ROWS + r] = low
        }
    }

    fun forEach(action: (cp: Int, glyph: Unihex) -> Unit) {
        for ((base, block) in blocks) {
            for (i in 0 until SIZE) if (block.present[i]) action((base shl BITS) or i, read(block, i))
        }
    }

    private fun read(block: Block, i: Int): Unihex {
        val low = block.low
        val rows = IntArray(ROWS) { r ->
            val at = i * ROWS + r
            (block.high[at].toInt() shl 16) or if (low == null) 0 else low[at].toInt() and 0xFFFF
        }
        return Unihex(rows, block.bounds[i * 2].toInt(), block.bounds[i * 2 + 1].toInt())
    }

    private companion object {
        const val BITS = 7
        const val SIZE = 1 shl BITS
        const val MASK = SIZE - 1
        const val ROWS = 16
    }
}
