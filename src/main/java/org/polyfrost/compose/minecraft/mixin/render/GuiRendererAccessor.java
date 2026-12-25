package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import net.minecraft.client.gui.render.GuiRenderer;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?} else {
/*import net.minecraft.client.gui.render.state.GuiRenderState;
*///?}

@Mixin(GuiRenderer.class)
public interface GuiRendererAccessor {
    @AllowInjector.VanillaAccessor(reason = "released OneConfig versions call this")
    @Accessor("renderState")
    GuiRenderState polycompose$getRenderState();

    @AllowInjector.VanillaAccessor(reason = "released OneConfig versions call this")
    @Mutable
    @Accessor("renderState")
    void polycompose$setRenderState(GuiRenderState state);
}
//?}
