package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 26.4 {
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.mc.SkinPixels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureManager.class)
public class Mixin_SkinPixelsRelease {
    @Inject(method = "release", at = @At("HEAD"))
    private void polycompose$dropPixels(Identifier location, CallbackInfo ci) {
        SkinPixels.release(location);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void polycompose$dropAllPixels(CallbackInfo ci) {
        SkinPixels.releaseAll();
    }
}
//?}
