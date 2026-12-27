package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.impl.action.ActionDispatcher;
import dev.isxander.controlify.impl.action.ActionImpl;
import dev.isxander.controlify.impl.input.signal.LogicalSignal;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.Set;
import org.polyfrost.compose.minecraft.compat.controlify.v4.GameplayCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = ActionDispatcher.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
// The maps hold Set<ActionImpl> values, but their getters return Object in bytecode
@SuppressWarnings("unchecked")
public class Mixin_ControlifyCapturePresses {
    @ModifyExpressionValue(
            method = "processPress",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object polycompose$blockCapturedPresses(Object targets) {
        return GameplayCapture.pressTargets((Set<ActionImpl>) targets);
    }

    @ModifyExpressionValue(
            method = "processGesture",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object polycompose$blockCapturedGestures(Object owners, @Local(argsOnly = true) LogicalSignal.InputSignal gesture) {
        boolean presses = gesture instanceof LogicalSignal.LongPressed || gesture instanceof LogicalSignal.Tapped || gesture instanceof LogicalSignal.GuiPress;
        return owners != null && presses ? GameplayCapture.pressTargets((Set<ActionImpl>) owners) : owners;
    }
}
//?}
