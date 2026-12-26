package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.action.ActionSpec;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.v4.GameplayCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = ActionSpec.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
public class Mixin_ControlifyCaptureLayers {
    @ModifyReturnValue(method = "layers", at = @At("RETURN"))
    private Set<Identifier> polycompose$reachableDuringCapture(Set<Identifier> original) {
        if (!GameplayCapture.staysReachable(((ActionSpec) (Object) this).id())) return original;
        Set<Identifier> layers = new HashSet<>(original);
        layers.add(GameplayCapture.LAYER);
        return layers;
    }
}
//?}
