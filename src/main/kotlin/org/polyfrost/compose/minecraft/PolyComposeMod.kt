package org.polyfrost.compose.minecraft

//? if forgelike {
/*import net.neoforged.fml.common.Mod
//? if forge
//import net.neoforged.fml.loading.FMLEnvironment

//? if neoforge {
/^import net.neoforged.api.distmarker.Dist

@Mod("polycompose", dist = [Dist.CLIENT])
^///?} else
@Mod("polycompose")
internal class PolyComposeMod {
    init {
        //? if forge
        //if (FMLEnvironment.dist.isClient)
        PolyComposeClient.start()
    }
}
*///?}
