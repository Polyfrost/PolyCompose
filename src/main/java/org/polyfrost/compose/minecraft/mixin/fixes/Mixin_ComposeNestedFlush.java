package org.polyfrost.compose.minecraft.mixin.fixes;

import androidx.compose.ui.platform.SynchronizedObject;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "androidx.compose.ui.platform.FlushCoroutineDispatcher", remap = false)
public class Mixin_ComposeNestedFlush {
    @Shadow
    @Final
    private SynchronizedObject runLock;

    //? if !forge {
    @Inject(method = "flush", at = @At("HEAD"), cancellable = true, order = 1100)
    //?} else
    //@Inject(method = "flush", at = @At("HEAD"), cancellable = true)
    private void polycompose$skipNestedFlush(CallbackInfo ci) {
        if (Thread.holdsLock(runLock)) ci.cancel();
    }
}
