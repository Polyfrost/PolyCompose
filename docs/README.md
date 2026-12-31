# PolyCompose for mod developers

PolyCompose runs Compose Multiplatform inside Minecraft. You write ordinary `@Composable` functions and it handles drawing, input, controllers and the differences between game versions. Your screens, menus and HUD elements all come out of the same code on 1.8.9 and on 1.20.1 through 26.4, on Fabric, Ornithe, NeoForge and Forge.

- [Getting started](getting-started.md)
- [Other Compose libraries](libraries.md)
- [Screens](screens.md)
- [Controllers](controllers.md)
- [HUD layers](hud.md)
- [Minecraft content and images](content.md)
- [Host hooks](hooks.md)

These pages describe the latest release, 3.3.0. Anything newer says that it needs the next release. The builds for NeoForge, Forge and Minecraft 1.20.1 are not published yet and also need the next release.

## Setup

[Getting started](getting-started.md) has complete build files for Fabric and Ornithe, and the versions they need.

Add PolyCompose to `depends` in your `fabric.mod.json` so the loader tells players when it's missing. The 1.8.9 build uses the same file:

```json
"depends": {
  "polycompose": ">=3.3.0"
}
```

Ask for the version you build against. Some of the API on these pages is newer than 3.0.0, and a mod that allows an older PolyCompose crashes when it calls something that isn't there.

PolyCompose ships Compose and adds it to your compile classpath, so don't add or bundle Compose yourself. Apply the Kotlin Compose compiler plugin with the same Kotlin version PolyCompose is built with (2.5.0). Libraries built on Compose, such as Material 3, need [a few extra lines](libraries.md).

### NeoForge and Forge

This needs the next release. On NeoForge, the dependency goes in `META-INF/neoforge.mods.toml`. Use your own mod ID in the table name, and set `versionRange` to the release you build against:

```toml
[[dependencies.examplemod]]
modId = "polycompose"
type = "required"
versionRange = "[3.3.0,)"
ordering = "AFTER"
side = "CLIENT"
```

Keep `ordering = "AFTER"`, because PolyCompose starts in its mod constructor and yours has to run after it.

Forge 1.20.1 reads `META-INF/mods.toml`, which has `mandatory = true` in place of `type`. Forge runs mod constructors in parallel and `ordering` doesn't change that, so don't use Compose in yours. Set it up in `FMLClientSetupEvent` or later.

## Samples in these pages

Most samples leave out their imports. The full screen in [Getting started](getting-started.md#your-first-screen) has them. `Text`, `Button`, `TextField` and `CircularProgressIndicator` are from `androidx.compose.material`. The PolyCompose names are in these packages:

| Package | What's in it |
| --- | --- |
| `org.polyfrost.compose.minecraft.screen` | `ComposeScreen` |
| `org.polyfrost.compose.minecraft.platform` | `McScreens`, `McWindow`, `BackdropSupport` |
| `org.polyfrost.compose.minecraft.hud` | `HudLayer`, `ScreenBlur` |
| `org.polyfrost.compose.minecraft.mc` | `McItemIcon`, `McPlayerFace`, `McPlayerFaces`, `McHeadStyle`, `McGuiSprite`, `McSprite` |
| `org.polyfrost.compose.minecraft.preview` | `EntityPreview`, `PlayerPreview` |
| `org.polyfrost.compose.minecraft.canvas` | `PolyOffscreen` |
| `org.polyfrost.compose.host` | `ComposeOptions`, `LocalComposeOptions`, `ComposeHost`, `GameInputLayer`, `KeyState`, `OverlayRenderer`, `BackStack`, `LocalMaxDensity`, `InputKind` |
| `org.polyfrost.compose.host.controller` | `Controllers`, `ControllerButton`, `ControllerNavigation` and the controller modifiers |
| `org.polyfrost.compose.effect` | `Effect`, `EffectShader`, `Backdrop`, `backdrop`, `asRenderEffect` |
| `org.polyfrost.compose.composables` | `rememberImage`, `ImageState`, `BlurredImage` |
| `org.polyfrost.compose.render` | `ImageSource`, `ImageLoader`, `ImageFetcher`, `PolyBitmap`, `CustomEmoji`, `EmojiSource`, `RenderContext`, `PolyColor`, `toComposeBrush`, `outerBorder` |
| `org.polyfrost.compose.backend` | `asComposeImageBitmap` |
| `org.polyfrost.compose.text` | `Font`, `MinecraftFontFamily`, `minecraftFontSize`, `MinecraftTextShadow` |

The examples in these pages use Mojang names from 26.3. Older versions use different class names in places (`GuiGraphics` instead of `GuiGraphicsExtractor`, and Feather names on 1.8.9), but the PolyCompose calls stay the same unless a page says otherwise.

## Internal API

Kotlin asks for `@OptIn(InternalPolyComposeApi::class)` when you use something that only exists for PolyCompose itself, like `GlHost` or `PolyTessellator`. Those parts can change or disappear in any release, so avoid them where you can. The warning comes with the next release. 3.3.0 doesn't have it.

## Turning it off

Players can launch with `-Dpolycompose.ui.disable` to switch every PolyCompose screen and HUD off. Your mod keeps loading, so make sure it still works without its UI.
