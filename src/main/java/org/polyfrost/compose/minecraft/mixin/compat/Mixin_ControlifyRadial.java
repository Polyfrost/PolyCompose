package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import dev.isxander.controlify.impl.gui.radial.RadialIconManager;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.ControlifyActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RadialIconManager.class, remap = false)
public class Mixin_ControlifyRadial {
    @Inject(method = "isRadialCandidate", at = @At("HEAD"), cancellable = true)
    private void polycompose$radialRuntimeActions(Identifier actionId, CallbackInfoReturnable<Boolean> cir) {
        if (ControlifyActions.isRadialAction(actionId)) cir.setReturnValue(true);
    }
}
//?}
