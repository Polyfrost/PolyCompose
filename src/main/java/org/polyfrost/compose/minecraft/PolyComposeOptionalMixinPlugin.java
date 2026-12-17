package org.polyfrost.compose.minecraft;

import com.moulberry.mixinconstraints.MixinConstraints;

public class PolyComposeOptionalMixinPlugin extends PolyComposeMixinPlugin {
    @Override
    protected boolean isOptional() {
        return true;
    }

    @Override
    public void onLoad(String mixinPackage) {
        //? if >= 1.21.8
        EXPECTED_PSEUDO.add(mixinPackage + ".render.Mixin_EffectShaderSource");
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return MixinConstraints.shouldApplyMixin(mixinClassName);
    }
}
