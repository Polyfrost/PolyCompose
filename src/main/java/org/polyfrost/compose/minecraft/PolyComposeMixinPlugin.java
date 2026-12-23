package org.polyfrost.compose.minecraft;

import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Handle;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.polyfrost.mixin.PolyfrostConstraintsPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class PolyComposeMixinPlugin extends PolyfrostConstraintsPlugin {
    private static final Logger LOGGER = LogManager.getLogger("PolyCompose");
    private static final Set<String> APPLIED = ConcurrentHashMap.newKeySet();
    static final Set<String> EXPECTED_PSEUDO = ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean PSEUDO_CHECKED = new AtomicBoolean();
    private static final Set<String> INJECTORS = Set.of(
            "Lorg/spongepowered/asm/mixin/injection/Inject;",
            "Lorg/spongepowered/asm/mixin/injection/Redirect;",
            "Lorg/spongepowered/asm/mixin/injection/ModifyArg;",
            "Lorg/spongepowered/asm/mixin/injection/ModifyArgs;",
            "Lorg/spongepowered/asm/mixin/injection/ModifyVariable;",
            "Lorg/spongepowered/asm/mixin/injection/ModifyConstant;"
    );
    private static final Set<String> MIXINEXTRAS_INJECTORS = Set.of(
            "Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;",
            "Lcom/llamalad7/mixinextras/injector/ModifyReturnValue;",
            "Lcom/llamalad7/mixinextras/injector/v2/WrapWithCondition;",
            "Lcom/llamalad7/mixinextras/injector/wrapmethod/WrapMethod;",
            "Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;"
    );
    // MixinExtras applies most of its injectors after postApply, so those are checked once the game has loaded
    private static final Queue<Runnable> LATE_CHECKS = new ConcurrentLinkedQueue<>();

    protected boolean isOptional() {
        return false;
    }

    public static void reportMissingPseudoTargets() {
        for (Runnable check; (check = LATE_CHECKS.poll()) != null;) check.run();
        if (!PSEUDO_CHECKED.compareAndSet(false, true)) return;
        for (String name : EXPECTED_PSEUDO) {
            if (APPLIED.contains(name)) continue;
            LOGGER.warn("Optional hook {} found no target class; the feature it backs stays off. Another mod or game version probably changed that class.", name);
        }
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        super.preApply(targetClassName, targetClass, mixinClassName, mixinInfo);
        //? if >= 1.21.8
        if (mixinClassName.equals("org.polyfrost.compose.minecraft.mixin.render.Mixin_GuiRendererKeptMeshes")) addOffscreenRender(targetClass);
    }

    //? if >= 1.21.8 {
    private static final Set<String> GUI_RENDER_NAMES = Set.of("render", "method_70890");

    private static void addOffscreenRender(ClassNode target) {
        //? if >= 26.2 {
        String desc = "()V";
        //?} else
        //String desc = "(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V";
        for (MethodNode method : target.methods) {
            if (!GUI_RENDER_NAMES.contains(method.name) || !method.desc.equals(desc)) continue;
            MethodNode copy = new MethodNode(method.access, "polycompose$renderOffscreen", desc, method.signature, method.exceptions.toArray(new String[0]));
            method.accept(copy);
            target.methods.add(copy);
            return;
        }
        throw new IllegalStateException("GuiRenderer.render not found");
    }
    //?}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        super.postApply(targetClassName, targetClass, mixinClassName, mixinInfo);
        APPLIED.add(mixinClassName);
        if (!isOptional()) return;
        reportMissedInjections(targetClassName, targetClass, mixinClassName, mixinInfo, INJECTORS);
        LATE_CHECKS.add(() -> reportMissedInjections(targetClassName, targetClass, mixinClassName, mixinInfo, MIXINEXTRAS_INJECTORS));
    }

    private static void reportMissedInjections(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo, Set<String> injectors) {
        try {
            findMissedInjections(targetClassName, targetClass, mixinClassName, mixinInfo, injectors);
        } catch (RuntimeException | LinkageError e) {
            LOGGER.debug("Could not check optional hook {} on {}", mixinClassName, targetClassName, e);
        }
    }

    private static void findMissedInjections(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo, Set<String> injectors) {
        ClassNode mixin = mixinInfo.getClassNode(0);
        if (mixin == null) return;
        for (MethodNode handler : mixin.methods) {
            if (!isInjector(handler, injectors)) continue;
            String suffix = "$" + handler.name;
            Set<String> merged = new HashSet<>();
            for (MethodNode method : targetClass.methods) {
                if (method.name.equals(handler.name) || method.name.endsWith(suffix)) merged.add(method.name);
            }
            if (merged.isEmpty() || isCalled(targetClass, merged)) continue;
            LOGGER.warn("Optional hook {}.{} did not apply to {}; the feature it backs stays off. Another mod probably changed the same code.", mixinClassName, handler.name, targetClassName);
        }
    }

    private static boolean isInjector(MethodNode method, Set<String> injectors) {
        return hasInjector(method.visibleAnnotations, injectors) || hasInjector(method.invisibleAnnotations, injectors);
    }

    private static boolean hasInjector(@Nullable List<AnnotationNode> annotations, Set<String> injectors) {
        if (annotations == null) return false;
        for (AnnotationNode annotation : annotations) {
            if (injectors.contains(annotation.desc)) return true;
        }
        return false;
    }

    private static boolean isCalled(ClassNode targetClass, Set<String> names) {
        for (MethodNode method : targetClass.methods) {
            if (method.instructions == null) continue;
            for (AbstractInsnNode insn : method.instructions) {
                if (insn instanceof MethodInsnNode call) {
                    if (call.owner.equals(targetClass.name) && names.contains(call.name)) return true;
                } else if (insn instanceof InvokeDynamicInsnNode indy && indy.bsmArgs != null) {
                    for (Object arg : indy.bsmArgs) {
                        if (arg instanceof Handle handle && handle.getOwner().equals(targetClass.name) && names.contains(handle.getName())) return true;
                    }
                }
            }
        }
        return false;
    }
}
