package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.impl.action.ActionDispatcher;
import dev.isxander.controlify.impl.action.ActionImpl;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.Set;
import org.polyfrost.compose.minecraft.compat.controlify.v4.GameplayCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = ActionDispatcher.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0")
public class Mixin_ControlifyCapturePresses {
    // The map is a Map<LogicalInput, Set<ActionImpl>>, but getOrDefault returns Object in bytecode
    @SuppressWarnings("unchecked")
    @ModifyExpressionValue(
            method = "processPress",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object polycompose$blockCapturedPresses(Object targets) {
        return GameplayCapture.pressTargets((Set<ActionImpl>) targets);
    }
}
//?}
