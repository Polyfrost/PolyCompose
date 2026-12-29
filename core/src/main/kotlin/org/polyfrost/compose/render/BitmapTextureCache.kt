package org.polyfrost.compose.render

import org.jetbrains.annotations.ApiStatus
import java.util.IdentityHashMap
import kotlin.math.max
import kotlin.math.min

@ApiStatus.Internal
public class BitmapTextureCache<T : Any>(private val releaseFrames: Long) {
    @ApiStatus.Internal
    public class Entry<T : Any> internal constructor(bitmap: PolyBitmap, public var texture: T, internal var lastUsed: Long) {
        public var bitmap: PolyBitmap = bitmap
            internal set
        public var generation: Int = 0
            internal set
        public var released: Boolean = false
            internal set
        internal var retains = 0
        internal var user: Any? = null
        internal var kept = false
        internal var keptAge = 0L
    }

    @ApiStatus.Internal
    public inner class Pin internal constructor(private val entries: List<Entry<T>>, private val held: Boolean) {
        private val generations = IntArray(entries.size) { entries[it].generation }
        private var dropped = false

        public fun touch() {
            for (i in entries.indices) entries[i].lastUsed = frame
        }

        public fun intact(): Boolean {
            for (i in entries.indices) {
                val e = entries[i]
                if (e.released || e.generation != generations[i]) return false
            }
            return true
        }

        public fun release() {
            if (!held || dropped) return
            dropped = true
            for (i in entries.indices) entries[i].retains--
        }
    }

    private val cache = IdentityHashMap<PolyBitmap, Entry<T>>()
    private val lineages = IdentityHashMap<Any, ArrayList<Entry<T>>>()
    private var scanAt = 0L

    public var frame: Long = 0L
        private set

    public val size: Int get() = cache.size

    @PublishedApi
    internal var user: Any? = null

    public inline fun drawnBy(user: Any, draw: () -> Unit) {
        val outer = this.user
        this.user = user
        try {
            draw()
        } finally {
            this.user = outer
        }
    }

    /** Stops the cached textures last drawn by [user] from expiring until [unkeep] or until another user draws them. */
    public fun keep(user: Any) {
        for (e in cache.values) {
            if (e.kept || e.user !== user) continue
            e.kept = true
            e.keptAge = frame - e.lastUsed
        }
    }

    public fun unkeep(user: Any) {
        for (e in cache.values) {
            if (!e.kept || e.user !== user) continue
            e.kept = false
            e.lastUsed = max(e.lastUsed, frame - e.keptAge)
            scanAt = min(scanAt, e.lastUsed + releaseFrames + 1)
        }
    }

    public fun disown(user: Any) {
        unkeep(user)
        for (e in cache.values) if (e.user === user) e.user = null
    }

    private fun use(e: Entry<T>) {
        e.lastUsed = frame
        val user = user ?: return
        if (e.user === user) return
        e.user = user
        if (!e.kept) return
        e.kept = false
        scanAt = min(scanAt, frame + releaseFrames + 1)
    }

    public fun peek(bitmap: PolyBitmap): Entry<T>? = cache[bitmap]

    public fun get(bitmap: PolyBitmap): Entry<T>? = cache[bitmap]?.also(::use)

    public fun adopt(bitmap: PolyBitmap): Entry<T>? {
        val pool = lineages[bitmap.lineage ?: return null] ?: return null
        for (i in pool.indices) {
            val e = pool[i]
            val old = e.bitmap
            if (!reusable(e) || old.width != bitmap.width || old.height != bitmap.height || cache[old] !== e) continue
            cache.remove(old)
            cache[bitmap] = e
            e.bitmap = bitmap
            e.generation++
            use(e)
            return e
        }
        return null
    }

    private fun reusable(e: Entry<T>): Boolean = e.retains <= 0 && !e.kept && frame - e.lastUsed >= REUSE_GAP

    public fun add(bitmap: PolyBitmap, texture: T): Entry<T> {
        val e = Entry(bitmap, texture, frame)
        use(e)
        cache.put(bitmap, e)?.let(::forget)
        bitmap.lineage?.let { lineages.getOrPut(it) { ArrayList(2) }.add(e) }
        scanAt = min(scanAt, frame + releaseFrames + 1)
        return e
    }

    public fun pin(bitmaps: Collection<PolyBitmap>, hold: Boolean): Pin {
        val entries = ArrayList<Entry<T>>(bitmaps.size)
        for (b in bitmaps) cache[b]?.let(entries::add)
        if (hold) for (i in entries.indices) entries[i].retains++
        return Pin(entries, hold)
    }

    public fun endFrame(close: (T) -> Unit) {
        frame++
        if (frame < scanAt) return
        var next = Long.MAX_VALUE
        val it = cache.values.iterator()
        while (it.hasNext()) {
            val e = it.next()
            if (e.kept) continue
            if (frame - e.lastUsed > releaseFrames) {
                it.remove()
                forget(e)
                close(e.texture)
            } else {
                next = min(next, e.lastUsed + releaseFrames + 1)
            }
        }
        scanAt = next
    }

    private fun forget(e: Entry<T>) {
        e.released = true
        val lineage = e.bitmap.lineage ?: return
        val pool = lineages[lineage] ?: return
        pool.remove(e)
        if (pool.isEmpty()) lineages.remove(lineage)
    }

    private companion object {
        const val REUSE_GAP = 2L
    }
}
