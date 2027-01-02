package org.polyfrost.compose.minecraft.mixin.render;

//? if = 1.8.9 {
/*import net.minecraft.client.render.block.entity.SkullRenderer;
import org.polyfrost.compose.minecraft.render.IconBlend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkullRenderer.class, priority = 1100)
public class Mixin_SkullIconBlend {
    @Inject(method = "render(FFFLnet/minecraft/core/Direction;FILcom/mojang/authlib/GameProfile;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/model/Model;render(Lnet/minecraft/world/entity/Entity;FFFFFF)V"))
    private void polycompose$keepAlpha(CallbackInfo ci) {
        if (IconBlend.active) IconBlend.apply();
    }
}
*///?}
