package org.polyfrost.compose.minecraft.platform

internal object ComposeClasspathCheck {
    private val stockSkikoClasses = arrayOf(
        "org/jetbrains/skia/Canvas.class",
        "org/jetbrains/skiko/Library.class",
        "androidx/compose/ui/platform/ComposeUiSkikoRuntime_nonAndroidKt.class",
    )
    private const val SCENE_OWNER = "androidx/compose/ui/node/RootNodeOwner.class"
    private const val OWN_ID = "polycompose"
    private const val LIBRARY = "PolyCompose (polycompose)"
    private val remappedContext = "org/polyfrost/compose/skiko/SkiaGraphicsContext".toByteArray()

    fun verify() {
        val loader = ComposeClasspathCheck::class.java.classLoader
        for (name in stockSkikoClasses) {
            val source = loader.getResource(name) ?: continue
            val culprit = shippedBy { it.read(name) != null }
            error(
                "${culprit ?: "Another mod"} ships stock Compose with Skia ($source). " +
                    "PolyCompose replaces Skia and cannot run next to it. " +
                    "Remove ${culprit ?: "that mod"} or ask its author to depend on $LIBRARY instead.",
            )
        }
        for (ownerSource in loader.getResources(SCENE_OWNER)) {
            val owner = ownerSource.openStream().use { it.readBytes() }
            if (owner.contains(remappedContext)) continue
            val culprit = shippedBy { mod ->
                mod.read(SCENE_OWNER)?.contains(remappedContext) == false
            }
            error(
                "A Compose UI copy without PolyCompose's Skia replacement is on the classpath ($ownerSource). " +
                    if (culprit != null) {
                        "It comes from $culprit. Remove it, or update it to a version that depends on $LIBRARY."
                    } else {
                        "Another mod probably bundles stock Compose. Remove that mod or ask its author to depend on $LIBRARY."
                    },
            )
        }
    }

    private fun shippedBy(contains: (LoaderMod) -> Boolean): String? = runCatching {
        Loader.mods().firstOrNull { it.id != OWN_ID && contains(it) }?.description
    }.getOrNull()

    private fun ByteArray.contains(needle: ByteArray): Boolean {
        for (i in 0..size - needle.size) {
            var j = 0
            while (j < needle.size && this[i + j] == needle[j]) j++
            if (j == needle.size) return true
        }
        return false
    }
}
