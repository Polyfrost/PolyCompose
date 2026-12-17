package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.render.GuiRenderer;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
//?} else {
/*import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.render.state.GuiItemRenderState;
*///?}
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_GuiItemBlitTint {
    @ModifyExpressionValue(method = "submitBlitFromItemAtlas", at = @At(value = "CONSTANT", args = "intValue=-1"))
    private int polycompose$fadeItem(int original, @Local(argsOnly = true) GuiItemRenderState item) {
        return original == -1 ? item.polycompose$tint() : original;
    }

    //? if >= 26.1 {
    @ModifyExpressionValue(method = "submitBlitFromItemAtlas", at = @At(value = "NEW", target = "net/minecraft/client/renderer/state/gui/BlitRenderState"))
    //?} else
    //@ModifyExpressionValue(method = "submitBlitFromItemAtlas", at = @At(value = "NEW", target = "net/minecraft/client/gui/render/state/BlitRenderState"))
    private BlitRenderState polycompose$warpItem(BlitRenderState blit, @Local(argsOnly = true) GuiItemRenderState item) {
        blit.polycompose$setWarp(item.polycompose$warp());
        blit.polycompose$setCut(item.polycompose$cut(), item.x(), item.y());
        return blit;
    }
}
//?}
