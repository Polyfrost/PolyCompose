package org.polyfrost.compose.minecraft

//? if !forgelike
import net.fabricmc.api.ClientModInitializer
import org.polyfrost.compose.backend.PolyCompose
import org.polyfrost.compose.host.BackStack
import org.polyfrost.compose.minecraft.font.McFontService
import org.polyfrost.compose.minecraft.platform.ComposeClasspathCheck
import org.polyfrost.compose.minecraft.platform.MainDispatcherHost
import org.polyfrost.compose.minecraft.platform.McScreens
import org.polyfrost.compose.minecraft.profile.ProfilerHooks
import org.polyfrost.compose.minecraft.screen.ScreenNavigator
import org.polyfrost.compose.minecraft.warmup.Warmup
import org.polyfrost.compose.render.FontManager
//? if forgelike
//import org.polyfrost.compose.render.PolyBitmap

//? if !forgelike {
object PolyComposeClient : ClientModInitializer {
//?} else
//object PolyComposeClient {
    private const val INTER = "assets/polycompose/fonts/inter"

    private var started = false

    //? if !forgelike
    override fun onInitializeClient() = start()

    // also called for every new scene, as a crash screen can open before the entrypoints have run
    internal fun start() {
        if (started) return
        ComposeClasspathCheck.verify()
        started = true
        MainDispatcherHost.start()
        PolyCompose.install()
        //? if forgelike
        //PolyBitmap.registerImageReaders()
        registerFonts()
        McFontService.init()
        BackStack.owner = { McScreens.current() }
        ProfilerHooks.install()
        ScreenNavigator.install()
        Warmup.start()
    }

    private fun registerFonts() {
        val loader = PolyComposeClient::class.java.classLoader
        FontManager.loadFromResource("$INTER/Inter-Regular.ttf", "inter", loader)
        FontManager.loadFromResource("$INTER/Inter-Medium.ttf", "inter-medium", loader)
        FontManager.loadFromResource("$INTER/Inter-SemiBold.ttf", "inter-semibold", loader)
        FontManager.loadFromResource("$INTER/Inter-Bold.ttf", "inter-bold", loader)
        FontManager.registerWeight("inter", 500, "inter-medium")
        FontManager.registerWeight("inter", 600, "inter-semibold")
        FontManager.registerWeight("inter", 700, "inter-bold")
        if (FontManager.fontData(FontManager.DEFAULT_KEY) == null) FontManager.setDefault("inter")
    }
}
