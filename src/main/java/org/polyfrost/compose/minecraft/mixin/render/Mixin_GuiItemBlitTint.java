package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.render.GuiRenderer;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
//?} else
//import net.minecraft.client.gui.render.state.GuiItemRenderState;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemTintState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public class Mixin_GuiItemBlitTint {
    @ModifyExpressionValue(method = "submitBlitFromItemAtlas", at = @At(value = "CONSTANT", args = "intValue=-1"))
    private int polycompose$fadeItem(int original, @Local(argsOnly = true) GuiItemRenderState item) {
        return original == -1 && (Object) item instanceof GuiItemTintState tint ? tint.polycompose$tint() : original;
    }
}
//?}
