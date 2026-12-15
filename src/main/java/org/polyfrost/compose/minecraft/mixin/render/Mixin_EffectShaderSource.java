package org.polyfrost.compose.minecraft.mixin.render;

//? if >= 1.21.8 {
//? if >= 26.3 {
import com.mojang.renderpearl.api.pipeline.ShaderType;
//?} else
//import com.mojang.blaze3d.shaders.ShaderType;
//~ if < 1.21.11 'Identifier;' -> 'ResourceLocation;'
import net.minecraft.resources.Identifier;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.polyfrost.compose.minecraft.render.blaze.EffectShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
//? if >= 26.3 {
@Mixin(targets = "net.minecraft.client.renderer.ShaderManager$Configs")
//?} else
//@Mixin(targets = "net.minecraft.client.renderer.ShaderManager$CompilationCache")
public class Mixin_EffectShaderSource {
    //? if >= 26.3 {
    @WrapMethod(method = "getShader", require = 0)
    //?} else
    //@WrapMethod(method = "getShaderSource", require = 0)
    //~ if < 1.21.11 'Identifier id' -> 'ResourceLocation id'
    private String polycompose$effectSource(Identifier id, ShaderType type, Operation<String> original) {
        if (type == ShaderType.FRAGMENT && "polycompose".equals(id.getNamespace())) {
            String source = EffectShaders.source(id.getPath());
            if (source != null) return source;
        }
        return original.call(id, type);
    }
}
//?}
