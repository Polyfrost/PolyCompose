package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.controlify.impl.ingame.look.LookPipeline;
import dev.isxander.controlify.impl.ingame.look.LookSink;
import org.polyfrost.compose.host.controller.Controllers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LookPipeline.class, remap = false)
public abstract class Mixin_ControlifyLookCapture {
    @Shadow
    public abstract void reset();

    @WrapOperation(
            method = "process",
            at = @At(value = "INVOKE", target = "Ldev/isxander/controlify/impl/ingame/look/LookSink;apply(DD)V")
    )
    private void polycompose$captureLook(LookSink sink, double yaw, double pitch, Operation<Void> original) {
        if (Controllers.isLookCaptured()) {
            reset();
            return;
        }
        original.call(sink, yaw, pitch);
    }
}
//?} else if controlify3 {
/*import dev.isxander.controlify.utils.animation.api.Animation;
import org.polyfrost.compose.host.controller.Controllers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.ingame.InGameInputHandler", remap = false)
public class Mixin_ControlifyLookCapture {
    @Shadow
    private Animation flickAnimation;

    @Inject(method = "handleFlickStick", at = @At("HEAD"), cancellable = true)
    private void polycompose$captureFlick(CallbackInfo ci) {
        if (!Controllers.isLookCaptured()) return;
        if (flickAnimation != null) flickAnimation.abort();
        ci.cancel();
    }
}
*///?}
