package org.polyfrost.compose.minecraft.mixin.host;

//? if > 1.8.9 {
import net.minecraft.client.MouseHandler;
import org.polyfrost.compose.minecraft.platform.GameKeyRouter;
import org.polyfrost.compose.minecraft.platform.McWindow;
import org.polyfrost.compose.minecraft.screen.RawScroll;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, priority = 1100)
public class Mixin_HostMouseLateScroll {
    //? if !forge {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true, order = 1100)
    //?} else
    //@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void polycompose$routeScrollAfterOthers(long window, double x, double y, CallbackInfo ci) {
        if (GameKeyRouter.getScrollAfterOthers() && window == McWindow.handle() && RawScroll.consume(x, y)) ci.cancel();
    }
}
//?}
