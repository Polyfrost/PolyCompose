package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify4 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.api.action.ActionBinding;
import dev.isxander.controlify.impl.action.defaults.DefaultBindManager;
import dev.isxander.controlify.impl.action.defaults.DefaultBindProvider;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.polyfrost.compose.minecraft.compat.controlify.v4.ControlifyActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = DefaultBindManager.class, remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", minVersion = "4.0.0-")
public class Mixin_ControlifyDefaultBinds {
    @ModifyReturnValue(method = "getDefaultBindProvider", at = @At("RETURN"))
    private DefaultBindProvider polycompose$defaultsForRuntimeActions(DefaultBindProvider provider) {
        return new DefaultBindProvider() {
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
        };
    }
}
//?}
