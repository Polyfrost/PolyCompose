package org.polyfrost.compose.minecraft.mc

//? if < 1.21.8 {
/*/^*
 * Picks the size an item icon is rendered at, in device pixels.
 *
 * Icons are sampled without filtering, so only one rendered at exactly the size it is drawn at keeps every pixel. An icon
 * whose scale animates gets one larger size for the whole animation instead of a new one each frame.
 ^/
internal class IconPageSize {
    var px = 0
        private set

    /^* The size that animations of the icon use, or 0 if it has none. ^/
    var reservedPx = 0
        private set

    private var restPx = 0
    private var maxMultiple = 1
    private var largestDrawnPx = 0
    private var windowStartNs = 0L

    fun rest(size: Int, maxMultiple: Int) {
        restPx = size.coerceIn(1, MAX_PX)
        this.maxMultiple = maxMultiple.coerceAtLeast(1)
        reservedPx = if (maxMultiple > 1) animatedPx(restPx) else 0
        if (px == 0) px = restPx
    }

    fun drawn(size: Int, nowNs: Long) {
        val drawn = size.coerceIn(1, MAX_PX)
        if (largestDrawnPx == 0) windowStartNs = nowNs
        if (drawn > largestDrawnPx) largestDrawnPx = drawn
        if (px == 0) px = drawn else if (drawn > px) px = animatedPx(drawn)
    }

    fun settle(nowNs: Long) {
        if (largestDrawnPx == 0 || nowNs - windowStartNs < SETTLE_NS) return
        px = largestDrawnPx
        largestDrawnPx = 0
    }

    private fun animatedPx(drawn: Int): Int {
        val rest = if (restPx > 0) restPx else drawn
        val animated = rest * maxOf(maxMultiple, (drawn + rest - 1) / rest)
        return roundUp(if (animated <= MAX_PX) animated else drawn)
    }

    private fun roundUp(size: Int) = ((size + STEP_PX - 1) / STEP_PX * STEP_PX).coerceAtMost(MAX_PX)

    private companion object {
        const val MAX_PX = 512
        const val STEP_PX = 16
        const val SETTLE_NS = 1_000_000_000L
    }
}
*///?}
