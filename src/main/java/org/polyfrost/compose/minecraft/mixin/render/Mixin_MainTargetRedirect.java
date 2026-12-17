package org.polyfrost.compose.minecraft.mixin.render;

//? if > 1.8.9 && < 1.21.8 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.polyfrost.compose.minecraft.render.GuiTargetRedirect;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Minecraft.class)
public class Mixin_MainTargetRedirect {
    @WrapMethod(method = "getMainRenderTarget")
    private RenderTarget polycompose$inline$redirectMainTarget(Operation<RenderTarget> original) {
        RenderTarget override = GuiTargetRedirect.target;
        if (override != null && ((Minecraft) (Object) this).isSameThread()) return override;
        return original.call();
    }
}
*///? }
