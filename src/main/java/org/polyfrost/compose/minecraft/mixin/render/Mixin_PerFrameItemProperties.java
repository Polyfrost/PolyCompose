package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem;
import net.minecraft.client.renderer.item.properties.conditional.ExtendedView;
import net.minecraft.client.renderer.item.properties.conditional.IsCarried;
import net.minecraft.client.renderer.item.properties.conditional.IsKeybindDown;
import net.minecraft.client.renderer.item.properties.conditional.IsSelected;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngle;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemStates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BundleHasSelectedItem.class, CompassAngle.class, ExtendedView.class, IsCarried.class, IsKeybindDown.class, IsSelected.class})
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_PerFrameItemProperties {
    @Inject(method = "get", at = @At("HEAD"))
    private void polycompose$resolveEachFrame(CallbackInfoReturnable<?> cir) {
        GuiItemStates.changesBetweenTicks = true;
    }
}
//?}
