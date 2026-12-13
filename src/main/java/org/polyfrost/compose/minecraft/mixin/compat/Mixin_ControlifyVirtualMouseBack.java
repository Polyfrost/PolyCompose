package org.polyfrost.compose.minecraft.mixin.compat;

//? if controlify3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.compose.minecraft.compat.controlify.ControllerBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.virtualmouse.VirtualMouseHandler", remap = false)
public class Mixin_ControlifyVirtualMouseBack {
    @WrapOperation(
            method = "handleControllerInput",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;onClose()V", remap = true)
    )
    private void polycompose$routeBack(Screen screen, Operation<Void> original) {
        if (ControllerBridge.consumeBack(screen)) return;
        original.call(screen);
    }
}
*///?}
