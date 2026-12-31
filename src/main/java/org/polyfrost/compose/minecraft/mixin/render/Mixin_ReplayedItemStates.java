//~ gui_graphics
package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.polyfrost.compose.minecraft.render.blaze.GuiItemStates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphicsExtractor.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_ReplayedItemStates {
    //? if >= 26.1 {
    private static final String ITEM = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V";
    //?} else
    //private static final String ITEM = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V";

    @WrapOperation(method = ITEM, at = @At(value = "NEW", target = "()Lnet/minecraft/client/renderer/item/TrackingItemStackRenderState;"))
    private TrackingItemStackRenderState polycompose$reuseState(
            Operation<TrackingItemStackRenderState> original, @Local(argsOnly = true) LivingEntity owner,
            @Local(argsOnly = true) Level level, @Local(argsOnly = true) ItemStack stack
    ) {
        TrackingItemStackRenderState state = GuiItemStates.find(stack, level, owner);
        return state != null ? state : original.call();
    }

    @WrapOperation(method = ITEM, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemModelResolver;updateForTopItem(Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/ItemOwner;I)V"))
    private void polycompose$resolveOnce(
            ItemModelResolver resolver, ItemStackRenderState state, ItemStack stack, ItemDisplayContext context,
            Level level, ItemOwner owner, int seed, Operation<Void> original
    ) {
        if (GuiItemStates.isResolved(state)) return;
        original.call(resolver, state, stack, context, level, owner, seed);
        GuiItemStates.store(stack, (TrackingItemStackRenderState) state);
    }
}
//?}
