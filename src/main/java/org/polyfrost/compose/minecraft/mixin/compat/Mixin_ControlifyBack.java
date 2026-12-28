package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.compose.minecraft.compat.controlify.ControllerBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.screenop.ScreenProcessor", remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded(value = "controlify", maxVersion = "4.0.0-", maxInclusive = false)
public class Mixin_ControlifyBack {
    @WrapOperation(
            method = "handleButtons",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;onClose()V", remap = true)
    )
    private void polycompose$routeBack(Screen screen, Operation<Void> original) {
        if (ControllerBridge.consumeBack(screen)) return;
        original.call(screen);
    }
}
*///?}
