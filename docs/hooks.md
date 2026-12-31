# Host hooks

Most mods only need screens and HUD layers. The hooks here are for mods that build their own systems on top of PolyCompose, like a config library or an overlay manager.

## Options for your mod

Anything that changes how your UI behaves goes in a `ComposeOptions` object you own. Nothing you set there touches another mod's screens.

```kotlin
object MyModOptions : ComposeOptions() {
    override val reducedMotion get() = MyConfig.reduceMotion

    @Composable
    override fun Decorate(owner: Any, content: @Composable () -> Unit) {
        MyTheme { content() }
    }

    override fun onRemoved(owner: Any) { saveDrafts() }
}

class SettingsScreen : ComposeScreen(options = MyModOptions)
val watermark = HudLayer("mymod:watermark", MyModOptions) { Watermark() }
```

The options also set animation speed and the messages shown when the UI can't open, and they get called when a scene is created, on every frame, when the pointer moves, when the player switches between keyboard and mouse, and when the screen or layer goes away. `isCapturingInput`, `consumeEscape` and `consumeMouse` let you take input first, for example to record a key for a keybind picker. Inside your content, `LocalComposeOptions.current` gives you the options in use.

From the next release, `isDarkTheme` sets what `isSystemInDarkTheme()` returns in your UI. It's `true` unless you override it, whatever theme the player's system uses. In 3.3.0, `isSystemInDarkTheme()` crashes the screen.

`reducedMotion`, `reducedTransparency` and `increasedContrast` make liquid glass calmer and easier to read in your screens and HUD layers. They need the next release. `reducedMotion` doesn't touch your own animations, so check it there yourself. If you draw liquid glass with `drawBackdrop`, pass your options to it.

`defaultFontFamily` is the font for text that doesn't name one. It only applies to your own screens and HUD layers. Leave it out to use the game font. This also needs the next release:

```kotlin
override val defaultFontFamily = FontFamily(
    Font("assets/mymod/fonts/MyFont-Regular.ttf"),
    Font("assets/mymod/fonts/MyFont-Bold.ttf", FontWeight.Bold),
)
```

To share a look with other mods, publish your options object and let them pass it. A library can hand out one options object, and every mod that uses it gets the same theme, motion settings and input handling.

## Global hooks

A few things belong to the whole game rather than one mod. These hooks stack, so any number of mods can add their own, and every `add` call returns an `AutoCloseable` that removes it.

`ComposeHost.onFontsChanged { relayout() }` runs after resource packs reload the fonts.

## Taking input while playing

A `GameInputLayer` gets clicks, scrolls and keys before the game sees them. PolyCompose screens pass their keys through these layers too. Return `true` to keep the event from the game:

```kotlin
ComposeHost.addGameInput(object : GameInputLayer {
    override val order = GameInputLayer.ABOVE_HUD_LAYERS
    override fun consumeKey(key: Int, state: KeyState) = editing
})
```

On 1.8.9, PolyCompose screens read the input queue themselves. If your mod posts its own input events, add a `LegacyInputObserver` with `ComposeHost.addLegacyInput` to see the events those screens read.

`key` is Minecraft's own key code for the version you're on. That's an SDL scancode on 1.8.9 and on 26.3 and newer, and a GLFW key code in between, so compare it with the `InputConstants.KEY_*` constants and never with a number. On 1.8.9, use `org.polyfrost.compose.minecraft.legacy.InputConstants`.

## Frame rate

`ComposeHost.requestFramerate(fps)` asks for a frame rate cap while the request is open. When several mods ask at once, the highest one wins. Close it as soon as you don't need it.

## GUI scale

If your mod sets a GUI scale that isn't a whole number, like 1.5, tell PolyCompose about it so screens and HUDs line up with what the game draws:

```kotlin
val guiScale = ComposeHost.overrideGuiScale { if (MyConfig.enabled) MyConfig.guiScale else 0f }
```

Return the number of framebuffer pixels in one GUI unit, or 0 to leave the scale alone. PolyCompose asks on the render thread several times a frame, so keep it cheap. If more than one mod sets a scale, the newest one that returns a number above 0 wins. Close the handle to remove yours.

Without one, PolyCompose works the scale out from the window and GUI sizes, which can be slightly off.

## Overlays

An `OverlayRenderer` draws above everything, screens included, which suits toasts and notifications. Add it with `ComposeHost.addOverlay`, and close the returned `AutoCloseable` to remove it:

```kotlin
package com.example

import org.polyfrost.compose.host.ComposeHost
import org.polyfrost.compose.host.OverlayRenderer
import org.polyfrost.compose.minecraft.platform.McWindow
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.compose.render.PolyFont
import org.polyfrost.compose.render.RenderContext

object Greeting : OverlayRenderer {
    private val font = PolyFont.default(8f)
    private val background = PolyColor.rgba(0, 0, 0, 160)
    private val white = PolyColor.rgb(255, 255, 255)
    private var x = 0f

    override var visible = true

    override fun prepare(guiWidth: Float, guiHeight: Float): Boolean {
        val moved = x != guiWidth - 88f
        x = guiWidth - 88f
        return moved
    }

    override fun draw(ctx: RenderContext) {
        val scale = McWindow.effectiveGuiScale()
        ctx.save()
        ctx.scale(scale, scale)
        ctx.rect(x, 8f, 80f, 20f, background, radius = 4f)
        ctx.text("Hello", x + 6f, 21f, white, font)
        ctx.restore()
    }
}

fun showGreeting(): AutoCloseable = ComposeHost.addOverlay(Greeting)
```

An overlay can't use composables. It draws with a `RenderContext`, which has shapes, gradients, images, text, clips and transforms. `draw` works in framebuffer pixels. `prepare` runs every frame and gets the size in GUI units, so the example scales by the GUI scale first. The `y` of `text` is the baseline.

Return `true` from `prepare` when something has changed. Otherwise PolyCompose can reuse what `draw` recorded last time. Set `showWhenGuiHidden` to keep the overlay visible when the player hides the GUI with F1.

## Blur

`ScreenBlur.draw(graphics)` draws the game's background blur at that point. It's safe to call when another mod has already blurred this frame.

## Offscreen drawing

`PolyOffscreen(width, height)` gives you a render target that isn't on screen. Draw into it with `render { }` (or `renderBeforeUi` and `renderBeforePresent` to pick the point in the frame), then call `readback()` to get the pixels back as a `PolyBitmap`, for things like saving a preview to disk. Close it when you're done.

## When a hook keeps failing

PolyCompose calls your hooks inside a guard. If one keeps throwing (five times in a minute), it gets logged and switched off for the rest of the session instead of breaking every screen. Check the log if a hook stops firing.
