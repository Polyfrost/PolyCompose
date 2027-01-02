package org.polyfrost.compose.minecraft.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.polyfrost.compose.minecraft.preview.PreviewNameTag;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = LivingEntityRenderer.class, priority = 2000)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_PreviewNameTag {

    //? if >= 1.21.4 {
    @AllowInjector.OriginalCall(reason = "The preview sets the name tag itself; other mods' HEAD hooks would override it")
    @WrapMethod(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z")
    private boolean polycompose$previewNameTag(LivingEntity entity, double distance, Operation<Boolean> original) {
        if (PreviewNameTag.rendering) return PreviewNameTag.show;
        return original.call(entity, distance);
    }
    //?} else {
    /*@AllowInjector.OriginalCall(reason = "The preview sets the name tag itself; other mods' HEAD hooks would override it")
    @WrapMethod(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z")
    private boolean polycompose$previewNameTag(LivingEntity entity, Operation<Boolean> original) {
        if (PreviewNameTag.rendering) return PreviewNameTag.show;
        return original.call(entity);
    }
    *///?}

}
