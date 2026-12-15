package org.polyfrost.compose.minecraft.mixin.screen;

import net.minecraft.client.gui.screens.Screen;
//? if = 1.8.9
//import org.polyfrost.compose.minecraft.legacy.LegacyPanoramaTracker;
import org.polyfrost.compose.minecraft.platform.ScreenGuards;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 26.2 {
import net.minecraft.client.gui.Gui;

@Mixin(value = Gui.class, priority = 500)
//?} else {
/*import net.minecraft.client.Minecraft;

@Mixin(value = Minecraft.class, priority = 500)
*///?}
public class Mixin_ScreenGuard {

    @AllowInjector(reason = "Priority 500 makes this guard cancel before other mods' setScreen handlers, and a @WrapMethod would run inside other mods' wrappers instead")
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void polycompose$guardScreen(Screen next, CallbackInfo ci) {
        //? if = 1.8.9
        //LegacyPanoramaTracker.capture(((Minecraft) (Object) this).screen);
        if (!ScreenGuards.allows(next)) ci.cancel();
    }
}
