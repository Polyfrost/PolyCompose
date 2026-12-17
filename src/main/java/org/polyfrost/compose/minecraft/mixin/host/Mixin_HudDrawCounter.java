package org.polyfrost.compose.minecraft.mixin.host;

//? if < 1.21.8 {
/*import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.polyfrost.compose.minecraft.hud.GuiDrawCount;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if > 1.8.9 {
import com.mojang.blaze3d.vertex.BufferBuilder;
//?} else
//import net.minecraft.client.render.vertex.BufferBuilder;

@Mixin(BufferBuilder.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_HudDrawCounter {
    //? if > 1.8.9 {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void polycompose$countBuilder(CallbackInfo ci) {
        if (GuiDrawCount.counting) GuiDrawCount.value++;
    }
    //?} else {
    /^@Inject(method = "begin", at = @At("HEAD"))
    private void polycompose$countBegin(CallbackInfo ci) {
        if (GuiDrawCount.counting) GuiDrawCount.value++;
    }
    ^///?}
}
*///?}
