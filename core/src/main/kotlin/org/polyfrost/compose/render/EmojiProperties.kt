package org.polyfrost.compose.render

import com.ibm.icu.lang.UCharacter
import com.ibm.icu.lang.UProperty
import org.jetbrains.annotations.ApiStatus
import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType

@ApiStatus.Internal
public object EmojiProperties {
    private val emoji = find("isEmoji", UProperty.EMOJI)
    private val presentation = find("isEmojiPresentation", UProperty.EMOJI_PRESENTATION)
    private val pictographic = find("isExtendedPictographic", UProperty.EXTENDED_PICTOGRAPHIC)

    @JvmStatic
    public fun isEmoji(cp: Int): Boolean = emoji.invokeExact(cp) as Boolean

    @JvmStatic
    public fun isEmojiPresentation(cp: Int): Boolean = presentation.invokeExact(cp) as Boolean

    @JvmStatic
    public fun isExtendedPictographic(cp: Int): Boolean = pictographic.invokeExact(cp) as Boolean

    private fun find(name: String, icuProperty: Int): MethodHandle {
        val lookup = MethodHandles.publicLookup()
        val type = MethodType.methodType(Boolean::class.javaPrimitiveType, Int::class.javaPrimitiveType)
        return try {
            lookup.findStatic(Char::class.javaObjectType, name, type)
        } catch (_: NoSuchMethodException) {
            val icu = lookup.findStatic(UCharacter::class.java, "hasBinaryProperty", type.appendParameterTypes(Int::class.javaPrimitiveType))
            MethodHandles.insertArguments(icu, 1, icuProperty)
        }
    }
}
