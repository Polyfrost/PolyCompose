package org.polyfrost.compose.minecraft.mixin.host;

import net.minecraft.client.Minecraft;
import org.polyfrost.compose.minecraft.screen.OpenScenes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class Mixin_HostQuit {
    //? if > 1.8.9 {
    @Inject(method = "run", at = @At("RETURN"))
    //?} else
    //@Inject(method = "shutdown", at = @At("HEAD"))
    private void polycompose$quit(CallbackInfo ci) {
        OpenScenes.closeAll();
    }
}
