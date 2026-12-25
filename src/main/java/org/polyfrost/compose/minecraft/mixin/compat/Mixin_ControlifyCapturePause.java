package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.action.ActionSpec;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.GameplayCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = ActionSpec.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0")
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
