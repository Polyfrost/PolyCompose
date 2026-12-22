package org.polyfrost.compose.minecraft.mixin.compat;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.polyfrost.compose.minecraft.screen.ComposeScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "eu.midnightdust.blur.BlurRenderer", remap = false)
@MixinEnvironment("mixins.polycompose.optional.json")
@IfModLoaded("blur")
public class Mixin_LegacyGuiBlur {
    @WrapMethod(method = "shouldBlur")
    private static boolean polycompose$inline$skipComposeScreens(@Nullable Screen screen, Operation<Boolean> original) {
        if (screen instanceof ComposeScreen) return false;
        return original.call(screen);
    }
}
*///?}
