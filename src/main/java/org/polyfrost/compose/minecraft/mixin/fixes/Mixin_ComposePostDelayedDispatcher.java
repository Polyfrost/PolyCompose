package org.polyfrost.compose.minecraft.mixin.fixes;

import kotlin.coroutines.CoroutineContext;
import org.polyfrost.compose.minecraft.platform.RenderThreadDispatcher;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "androidx.compose.ui.Actuals_desktopKt", remap = false)
public class Mixin_ComposePostDelayedDispatcher {
    @AllowInjector.CancellableInject(reason = "Compose posts to the Swing thread, but PolyCompose runs Compose on the render thread")
    @Inject(method = "getPostDelayedDispatcher", at = @At("HEAD"), cancellable = true)
    private static void polycompose$runOnClientThread(CallbackInfoReturnable<CoroutineContext> cir) {
        cir.setReturnValue(RenderThreadDispatcher.INSTANCE);
    }
}
