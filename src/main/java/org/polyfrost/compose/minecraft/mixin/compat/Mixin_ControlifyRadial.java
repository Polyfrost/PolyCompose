package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.impl.gui.radial.RadialIconManager;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.v4.ControlifyActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = RadialIconManager.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
public class Mixin_ControlifyRadial {
    @Inject(method = "isRadialCandidate", at = @At("HEAD"), cancellable = true)
    private void polycompose$radialRuntimeActions(Identifier actionId, CallbackInfoReturnable<Boolean> cir) {
        if (ControlifyActions.isRadialAction(actionId)) cir.setReturnValue(true);
    }
}
//?}
