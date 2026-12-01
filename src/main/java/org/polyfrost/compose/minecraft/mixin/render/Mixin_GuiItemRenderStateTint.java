package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
//?} else
//import net.minecraft.client.gui.render.state.GuiItemRenderState;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemTint;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemTintState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiItemRenderState.class)
public class Mixin_GuiItemRenderStateTint implements GuiItemTintState {
    @Unique
    private final int polycompose$tint = GuiItemTint.color;

    @Override
    public int polycompose$tint() {
        return this.polycompose$tint;
    }
}
//?}
