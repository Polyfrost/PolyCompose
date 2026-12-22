package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
//? if 26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?} else
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if >= 26.4
import net.minecraft.client.gui.GuiPipeline;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.BlitRenderState;
//?} else
//import net.minecraft.client.gui.render.state.BlitRenderState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.jspecify.annotations.Nullable;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemCut;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemWarp;
import org.polyfrost.compose.minecraft.render.blaze.WarpedBlit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlitRenderState.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_BlitRenderStateWarp implements WarpedBlit {
    @Unique
    private float @Nullable [] polycompose$warp;

    @Unique
    private @Nullable GuiItemCut polycompose$cut;

    @Unique
    private int polycompose$itemX;

    @Unique
    private int polycompose$itemY;

    @Override
    public void polycompose$setWarp(float @Nullable [] warp) {
        this.polycompose$warp = warp;
    }

    @Override
    public void polycompose$setCut(@Nullable GuiItemCut cut, int itemX, int itemY) {
        this.polycompose$cut = cut;
        this.polycompose$itemX = itemX;
        this.polycompose$itemY = itemY;
    }

    @WrapMethod(method = "pipeline")
    //~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
    private GuiPipeline polycompose$inline$cutPipeline(Operation<GuiPipeline> original) {
        GuiItemCut cut = this.polycompose$cut;
        //~ if >= 26.4 'cut.pipeline;' -> 'cut.guiPipeline();'
        if (cut != null) return cut.guiPipeline();
        return original.call();
    }

    @WrapMethod(method = "buildVertices")
    private void polycompose$inline$warpVertices(VertexConsumer consumer, Operation<Void> original) {
        float z = 0f;
        BlitRenderState self = (BlitRenderState) (Object) this;
        GuiItemCut cut = this.polycompose$cut;
        float[] warp = this.polycompose$warp;
        if (cut != null) {
            cut.build(consumer, self.x0(), self.y0(), self.x1(), self.y1(), self.u0(), self.u1(), self.v0(), self.v1(), this.polycompose$itemX, this.polycompose$itemY);
        } else if (warp != null) {
            GuiItemWarp.build(consumer, self.pose(), warp, self.x0(), self.y0(), self.x1(), self.y1(), self.u0(), self.u1(), self.v0(), self.v1(), self.color(), z);
        } else {
            original.call(consumer);
        }
    }
}
//?}
