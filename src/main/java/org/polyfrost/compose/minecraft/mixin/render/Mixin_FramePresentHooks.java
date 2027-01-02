package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 26.2 {
import net.minecraft.client.Minecraft;
import org.polyfrost.compose.minecraft.render.FramePresentHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 1500)
public class Mixin_FramePresentHooks {

    @Inject(
            method = "renderFrame",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/renderpearl/api/device/GpuSurface;blitFromTexture(Lcom/mojang/renderpearl/api/commands/CommandEncoder;Lcom/mojang/renderpearl/api/textures/GpuTextureView;)V"
            )
    )
    private void polycompose$beforePresent(CallbackInfo ci) {
        FramePresentHooks.run();
    }

}
//?}

//? if >= 1.21.10 && < 26.2 {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.polyfrost.compose.minecraft.render.FramePresentHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderTarget.class, priority = 700)
public class Mixin_FramePresentHooks {

    // only the main render target's own blit counts as a frame present
    @SuppressWarnings("ReferenceEquality")
    @Inject(method = "blitToScreen", at = @At("HEAD"))
    private void polycompose$beforePresent(CallbackInfo ci) {
        RenderTarget self = (RenderTarget) (Object) this;
        Minecraft client = Minecraft.getInstance();
        if (client == null || self != client.getMainRenderTarget()) return;
        FramePresentHooks.run();
    }

}
*///?}
