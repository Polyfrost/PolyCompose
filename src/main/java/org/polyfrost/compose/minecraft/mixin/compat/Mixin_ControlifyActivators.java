package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.action.Gesture;
import dev.isxander.controlify.impl.action.activator.ActivatorConfig;
import dev.isxander.controlify.impl.action.activator.ActivatorConfigManager;
import dev.isxander.controlify.impl.action.activator.SpanLeafConfig;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.v4.ControlifyActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = ActivatorConfigManager.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
public class Mixin_ControlifyActivators {
    @Unique
    private static final SpanLeafConfig POLYCOMPOSE$HOLD = new SpanLeafConfig(Gesture.HOLD, true, true);

    @Shadow
    private volatile Map<Identifier, ActivatorConfig<?>> configsByAction;

    @Inject(method = "getConfig", at = @At("HEAD"), cancellable = true)
    private void polycompose$activatorForRuntimeActions(Identifier actionId, CallbackInfoReturnable<ActivatorConfig<?>> cir) {
        if (!configsByAction.containsKey(actionId) && ControlifyActions.isRuntimeAction(actionId)) {
            cir.setReturnValue(POLYCOMPOSE$HOLD);
        }
    }
}
//?}
