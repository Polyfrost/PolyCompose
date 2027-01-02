package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.impl.controller.ControllerImpl;
import dev.isxander.controlify.impl.ingame.InGameInputHandler;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.polyfrost.compose.minecraft.compat.controlify.v4.GameplayCapture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = InGameInputHandler.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
public class Mixin_ControlifyCaptureQueue {
    @Shadow
    @Final
    private ControllerImpl controller;

    @Inject(method = "fixedUpdate", at = @At("HEAD"))
    private void polycompose$dropQueuedPresses(CallbackInfo ci) {
        GameplayCapture.dropQueuedPresses(controller);
    }
}
//?}
