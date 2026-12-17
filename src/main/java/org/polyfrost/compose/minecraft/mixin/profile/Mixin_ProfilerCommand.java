package org.polyfrost.compose.minecraft.mixin.profile;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import org.polyfrost.compose.minecraft.profile.ProfilerCommand;
import org.spongepowered.asm.mixin.Mixin;

//? if > 1.8.9 {
import net.minecraft.client.multiplayer.ClientPacketListener;
//?} else
//import net.minecraft.client.player.LocalPlayer;

//? if > 1.8.9 {
@Mixin(ClientPacketListener.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_ProfilerCommand {
    @WrapMethod(method = "sendCommand")
    private void polycompose$clientCommand(String command, Operation<Void> original) {
        if (!ProfilerCommand.handle(command)) original.call(command);
    }
}
//?} else {
/*@Mixin(LocalPlayer.class)
@MixinEnvironment("mixins.polycompose.optional.json")
public class Mixin_ProfilerCommand {
    @WrapMethod(method = "sendChat")
    private void polycompose$clientCommand(String message, Operation<Void> original) {
        if (!message.startsWith("/") || !ProfilerCommand.handle(message.substring(1))) original.call(message);
    }
}
*///?}
