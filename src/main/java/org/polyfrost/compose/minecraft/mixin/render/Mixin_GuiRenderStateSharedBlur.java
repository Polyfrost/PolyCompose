package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?} else
//import net.minecraft.client.gui.render.state.GuiRenderState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.polyfrost.compose.minecraft.render.blaze.UiBlur;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiRenderState.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_GuiRenderStateSharedBlur {
    @Shadow
    private int firstStratumAfterBlur;

    @AllowInjector.OriginalCall(reason = "Blur+ resets firstStratumAfterBlur in its own wrap, so an inject never sees the scheduled blur")
    @WrapMethod(method = "blurBeforeThisStratum")
    private void polycompose$inline$mergeBlur(Operation<Void> original) {
        if (firstStratumAfterBlur != Integer.MAX_VALUE && UiBlur.mergeForeignBlur(this)) return;
        original.call();
    }
}
//?}
