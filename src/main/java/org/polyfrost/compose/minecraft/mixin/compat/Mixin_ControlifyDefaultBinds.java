package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.action.ActionBinding;
import dev.isxander.controlify.impl.action.defaults.DefaultBindManager;
import dev.isxander.controlify.impl.action.defaults.DefaultBindProvider;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.ControlifyActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = DefaultBindManager.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0")
public class Mixin_ControlifyDefaultBinds {
    @Inject(method = "getDefaultBindProvider", at = @At("RETURN"), cancellable = true)
    private void polycompose$defaultsForRuntimeActions(Identifier controllerType, CallbackInfoReturnable<DefaultBindProvider> cir) {
        DefaultBindProvider provider = cir.getReturnValue();
        cir.setReturnValue(new DefaultBindProvider() {
            @Override
            public List<ActionBinding> getDefaultBindings(Identifier actionId) {
                if (provider.hasDefaultBindings(actionId)) return provider.getDefaultBindings(actionId);
                List<ActionBinding> runtime = ControlifyActions.runtimeDefaults(actionId);
                return runtime != null ? runtime : provider.getDefaultBindings(actionId);
            }

            @Override
            public boolean hasDefaultBindings(Identifier actionId) {
                return provider.hasDefaultBindings(actionId) || ControlifyActions.isRuntimeAction(actionId);
            }
        });
    }
}
//?}
