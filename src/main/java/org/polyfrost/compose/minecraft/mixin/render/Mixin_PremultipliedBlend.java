package org.polyfrost.compose.minecraft.mixin.render;

//? if = 1.8.9 {
/*import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.polyfrost.compose.minecraft.render.PremultipliedBlend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlStateManager.class)
public class Mixin_PremultipliedBlend {
    @Inject(method = "blendFunc", at = @At("HEAD"), cancellable = true)
    private static void polycompose$accumulateAlpha(int source, int destination, CallbackInfo ci) {
        if (PremultipliedBlend.active && destination == GL11.GL_ONE_MINUS_SRC_ALPHA) {
            GlStateManager.blendFuncSeparate(source, destination, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            ci.cancel();
        }
    }

    @Inject(method = "blendFuncSeparate", at = @At("HEAD"), cancellable = true)
    private static void polycompose$accumulateAlphaSeparate(int sourceRgb, int destinationRgb, int sourceAlpha, int destinationAlpha, CallbackInfo ci) {
        if (PremultipliedBlend.active && destinationRgb == GL11.GL_ONE_MINUS_SRC_ALPHA
            && (sourceAlpha != GL11.GL_ONE || destinationAlpha != GL11.GL_ONE_MINUS_SRC_ALPHA)) {
            GlStateManager.blendFuncSeparate(sourceRgb, destinationRgb, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            ci.cancel();
        }
    }
}
*///?}
