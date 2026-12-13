package org.polyfrost.compose.minecraft.compat;

import java.lang.reflect.Array;
import java.lang.reflect.Proxy;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import org.apache.logging.log4j.LogManager;

public final class ControlifyEntrypointAdapter implements LanguageAdapter {
    //? if controlify4 {
    private static final String SUPPORTED = ">=4.0.0-";
    //?} else
    //private static final String SUPPORTED = "<4.0.0-";

    private static Boolean supported;

    public static boolean supported() {
        Boolean cached = supported;
        if (cached != null) return cached;
        boolean result = FabricLoader.getInstance().getModContainer("controlify").map(mod -> {
            try {
                return VersionPredicate.parse(SUPPORTED).test(mod.getMetadata().getVersion());
            } catch (VersionParsingException e) {
                return false;
            }
        }).orElse(false);
        supported = result;
        return result;
    }

    @Override
    public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        if (supported()) return LanguageAdapter.getDefault().create(mod, value, type);
        LogManager.getLogger("PolyCompose/Controlify").info("Controller support is off: this PolyCompose build needs Controlify {}", SUPPORTED);
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("equals")) return proxy == args[0];
            if (name.equals("hashCode")) return System.identityHashCode(proxy);
            if (name.equals("toString")) return "PolyCompose inert Controlify entrypoint";
            Class<?> result = method.getReturnType();
            return result.isPrimitive() && result != void.class ? Array.get(Array.newInstance(result, 1), 0) : null;
        }));
    }
}
