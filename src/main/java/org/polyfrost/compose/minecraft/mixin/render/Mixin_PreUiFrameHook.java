package org.polyfrost.compose.minecraft.mixin.render;

import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.compose.minecraft.preview.McFrameHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if < 1.21.8
//import org.polyfrost.compose.minecraft.render.gl.GlHost;

@Mixin(GameRenderer.class)
public class Mixin_PreUiFrameHook {

    @Inject(method = "render", at = @At("HEAD"))
    private void polycompose$beforeUi(CallbackInfo ci) {
        McFrameHooks.runBeforeUi();
    }

    //? if < 1.21.8 {
    /*//? if > 1.8.9 {
    // mods can skip a frame by making the noRender check fail, so HEAD would be too early
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;viewport(IIII)V"))
    //?} else
    //@Inject(method = "render", at = @At("HEAD"))
    private void polycompose$gameDrawn(CallbackInfo ci) {
        GlHost.gameDrawn = true;
    }
    *///?}

    //? if >= 26.1 {
    @Inject(method = "extract", at = @At("HEAD"))
    private void polycompose$beforeExtract(CallbackInfo ci) {
        McFrameHooks.runBeforeExtract();
    }
    //?}

}
