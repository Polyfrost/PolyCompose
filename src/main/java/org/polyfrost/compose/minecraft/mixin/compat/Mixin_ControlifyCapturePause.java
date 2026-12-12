package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import dev.isxander.controlify.api.action.ActionSpec;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.GameplayCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ActionSpec.class, remap = false)
public class Mixin_ControlifyCapturePause {
    @Inject(method = "layers", at = @At("RETURN"), cancellable = true)
    private void polycompose$pauseDuringCapture(CallbackInfoReturnable<Set<Identifier>> cir) {
        if (!GameplayCapture.PAUSE.equals(((ActionSpec) (Object) this).id())) return;
        Set<Identifier> layers = new HashSet<>(cir.getReturnValue());
        layers.add(GameplayCapture.LAYER);
        cir.setReturnValue(layers);
    }
}
//?}
