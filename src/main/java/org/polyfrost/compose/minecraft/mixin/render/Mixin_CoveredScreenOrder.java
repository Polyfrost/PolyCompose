package org.polyfrost.compose.minecraft.mixin.render;

//? if > 1.8.9 && < 1.21.8 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.compose.minecraft.render.gl.GlHost;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Screen.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_CoveredScreenOrder {
    @AllowInjector.OriginalCall(reason = "The whole render moves to later in the frame, so other mods' HEAD hooks would run twice")
    //~ if >= 1.21.10 'renderWithTooltip' -> 'renderWithTooltipAndSubtitles'
    @WrapMethod(method = "renderWithTooltipAndSubtitles")
    private void polycompose$inline$drawAfterCoveredScreen(GuiGraphics graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        if (GlHost.INSTANCE.deferCover((Screen) (Object) this, mouseX, mouseY, delta)) return;
        original.call(graphics, mouseX, mouseY, delta);
    }
}
*///?}
