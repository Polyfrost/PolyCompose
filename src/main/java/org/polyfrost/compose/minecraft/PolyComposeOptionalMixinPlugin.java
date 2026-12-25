package org.polyfrost.compose.minecraft;

public class PolyComposeOptionalMixinPlugin extends PolyComposeMixinPlugin {
    @Override
    protected boolean isOptional() {
        return true;
    }

    @Override
    public void onLoad(String mixinPackage) {
        super.onLoad(mixinPackage);
        //? if >= 1.21.8
        EXPECTED_PSEUDO.add(mixinPackage + ".render.Mixin_EffectShaderSource");
    }
}
