package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.impl.ingame.look.LookPipeline;
import dev.isxander.controlify.impl.ingame.look.LookSink;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.polyfrost.compose.host.controller.Controllers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = LookPipeline.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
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
//?}
