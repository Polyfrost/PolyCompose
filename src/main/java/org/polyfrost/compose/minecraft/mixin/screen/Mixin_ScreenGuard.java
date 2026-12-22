package org.polyfrost.compose.minecraft.mixin.screen;

import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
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
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_ScreenGuard {

    @AllowInjector.CancellableInject(reason = "Priority 500 cancels before other mods' setScreen code; a wrap would run inside their wrappers")
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void polycompose$guardScreen(@Nullable Screen next, CallbackInfo ci) {
        //? if = 1.8.9
        //LegacyPanoramaTracker.capture(((Minecraft) (Object) this).screen);
        if (!ScreenGuards.allows(next)) ci.cancel();
    }
}
