package org.polyfrost.compose.minecraft.mixin.host;

//? if = 1.8.9 {
/*import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.render.TextRenderer;
import org.polyfrost.compose.minecraft.hud.GuiDrawCount;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextRenderer.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_HudTextDrawCounter {
    @Inject(method = {"draw(Ljava/lang/String;FFIZ)I", "drawLayerAligned"}, at = @At("HEAD"))
    private void polycompose$countText(CallbackInfoReturnable<Integer> cir) {
        if (GuiDrawCount.counting) GuiDrawCount.value++;
    }
}
*///?}
