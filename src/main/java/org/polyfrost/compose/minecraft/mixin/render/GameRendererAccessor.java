package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
    @AllowInjector.VanillaAccessor(reason = "released OneConfig versions call this")
    @Accessor("guiRenderer")
    GuiRenderer polycompose$getGuiRenderer();

    @AllowInjector.VanillaAccessor(reason = "released OneConfig versions call this")
    @Accessor("fogRenderer")
    FogRenderer polycompose$getFogRenderer();
}
//?}
