package org.polyfrost.compose.minecraft.render.blaze

//? if >= 1.21.8 {
// each GuiItemRenderState saves the value when it's created, since vanilla blits items after the draw returns
object GuiItemTint {
    const val OPAQUE: Int = -1

    @JvmField
    var color: Int = OPAQUE
}

interface GuiItemTintState {
    fun `polycompose$tint`(): Int

    fun `polycompose$size`(): GuiItemSlotSizes.Size<*>?

    fun `polycompose$setSize`(size: GuiItemSlotSizes.Size<*>)
}
//?}
