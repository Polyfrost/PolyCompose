package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
//?} else {
/*import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.render.state.pip.OversizedItemRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
*///?}
import org.polyfrost.compose.minecraft.render.blaze.GuiItemTintState;
import org.polyfrost.compose.minecraft.render.blaze.WarpedBlit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PictureInPictureRenderer.class)
public class Mixin_OversizedItemBlitTint {
    @ModifyExpressionValue(method = "blitTexture", at = @At(value = "CONSTANT", args = "intValue=-1"))
    private int polycompose$fadeItem(int original, @Local(argsOnly = true) PictureInPictureRenderState state) {
        return original == -1 && state instanceof OversizedItemRenderState oversized && (Object) oversized.guiItemRenderState() instanceof GuiItemTintState tint
            ? tint.polycompose$tint() : original;
    }

    //? if >= 26.1 {
    @ModifyExpressionValue(method = "blitTexture", at = @At(value = "NEW", target = "net/minecraft/client/renderer/state/gui/BlitRenderState"))
    //?} else
    //@ModifyExpressionValue(method = "blitTexture", at = @At(value = "NEW", target = "net/minecraft/client/gui/render/state/BlitRenderState"))
    private BlitRenderState polycompose$warpItem(BlitRenderState blit, @Local(argsOnly = true) PictureInPictureRenderState state) {
        if (state instanceof OversizedItemRenderState oversized && (Object) oversized.guiItemRenderState() instanceof GuiItemTintState tint) {
            WarpedBlit warped = (WarpedBlit) (Object) blit;
            warped.polycompose$setWarp(tint.polycompose$warp());
            warped.polycompose$setCut(tint.polycompose$cut(), oversized.guiItemRenderState().x(), oversized.guiItemRenderState().y());
        }
        return blit;
    }
}
//?}
