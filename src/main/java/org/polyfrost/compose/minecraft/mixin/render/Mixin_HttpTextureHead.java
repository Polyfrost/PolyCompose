package org.polyfrost.compose.minecraft.mixin.render;

//? if < 1.21.4 {
/*import net.minecraft.client.renderer.texture.HttpTexture;
import org.jspecify.annotations.Nullable;
import org.polyfrost.compose.minecraft.mc.HeadTexture;
import org.polyfrost.compose.minecraft.mc.SkinHead;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if = 1.8.9 {
/^import java.awt.image.BufferedImage;
^///?} else {
import com.mojang.blaze3d.platform.NativeImage;
//?}

@Mixin(HttpTexture.class)
public class Mixin_HttpTextureHead implements HeadTexture {
    @Unique
    private volatile @Nullable SkinHead polycompose$head;

    //? if = 1.8.9 {
    /^@Inject(method = "setImage", at = @At("HEAD"))
    private void polycompose$keepHead(@Nullable BufferedImage image, CallbackInfo ci) {
        if (image != null) polycompose$head = HeadTexture.read(image);
    }
    ^///?} else {
    @Inject(method = "loadCallback", at = @At("HEAD"))
    private void polycompose$keepHead(NativeImage image, CallbackInfo ci) {
        polycompose$head = HeadTexture.read(image);
    }
    //?}

    @Override
    public @Nullable SkinHead polycompose$getHead() {
        return polycompose$head;
    }
}
*///?}
