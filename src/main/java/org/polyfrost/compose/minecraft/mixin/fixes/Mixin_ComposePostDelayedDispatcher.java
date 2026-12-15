package org.polyfrost.compose.minecraft.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import kotlin.coroutines.CoroutineContext;
import org.polyfrost.compose.minecraft.platform.RenderThreadDispatcher;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "androidx.compose.ui.Actuals_desktopKt", remap = false)
public class Mixin_ComposePostDelayedDispatcher {
    @AllowInjector(reason = "Compose's desktop dispatcher posts to the Swing thread, but PolyCompose runs Compose on the render thread")
    @WrapMethod(method = "getPostDelayedDispatcher")
    private static CoroutineContext polycompose$runOnClientThread(Operation<CoroutineContext> original) {
        return RenderThreadDispatcher.INSTANCE;
    }
}
