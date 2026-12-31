# Other Compose libraries

PolyCompose ships Compose itself, Material 2 and navigation ([full list](getting-started.md#what-ships-with-polycompose)). Any other Compose library goes in your own jar. This page adds Material 3 to the project from [Getting started](getting-started.md), and then covers what doesn't work.

## Keep stock Compose UI and Skia out

On desktop, Compose draws with Skia. PolyCompose has its own copy of Compose UI that draws through Minecraft instead, and the two can't run together. PolyCompose already leaves the stock files out of its own dependencies, but nearly every Compose library asks for them again. Add this to `build.gradle.kts`, above `dependencies`:

```kotlin
configurations.configureEach {
    exclude(group = "org.jetbrains.skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-desktop")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko")
    exclude(group = "org.jetbrains.compose.ui", module = "ui-skiko-desktop")
}
```

Without it, `runClient` crashes at startup with "Another mod ships stock Compose with Skia". If you see that in your dev run, the mod it means is yours.

## Adding Material 3

Add these lines inside `dependencies`. They are the same on every version, because the libraries have no Minecraft code to remap:

```kotlin
    implementation("org.jetbrains.compose.material3:material3-desktop:1.13.0-alpha02")
    include("org.jetbrains.compose.material3:material3-desktop:1.13.0-alpha02")
    include("org.jetbrains.compose.material3:material3-ripple-desktop:1.13.0-alpha02")
```

Material 3 1.13.0-alpha02 was built for the same Compose version PolyCompose 3.3.0 ships. The next release ships Compose 1.13.0, so use Material 3 1.13.0 with it.

`include` nests the library as a separate jar inside your mod. Don't shade it into your own classes. When two mods nest the same library, Fabric Loader loads one copy, the newest. Two shaded copies end up as the same classes twice, and one mod can get the other's version.

This screen replaces the one from Getting started:

```kotlin
package com.example

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.polyfrost.compose.minecraft.screen.ComposeScreen

class SettingsScreen : ComposeScreen() {
    @Composable
    override fun compose() {
        var clicks by remember { mutableIntStateOf(0) }
        MaterialTheme(darkColorScheme()) {
            Surface(Modifier.fillMaxSize()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Settings", style = MaterialTheme.typography.headlineSmall)
                    Button(onClick = { clicks++ }) { Text("Clicked $clicks times") }
                }
            }
        }
    }
}
```

## Finding the jars you have to nest

`include` nests only the jar you name, not what that jar depends on. That's why `material3-ripple-desktop` has its own line. If you forget it, `runClient` still works, because Gradle puts the missing jar on the classpath. The built mod then fails for players with `NoClassDefFoundError: androidx/compose/material3/ripple/RippleNodeConfiguration`.

To find these jars, run:

```sh
./gradlew dependencies --configuration runtimeClasspath
```

Look at what's listed under your library. Nest everything that doesn't come with PolyCompose or Fabric Language Kotlin, using the name that ends in `-desktop` or `-jvm`. Material 3 also needs `kotlinx-datetime`, but Fabric Language Kotlin has that. Then try the built jar in a normal Minecraft install before you release it.

Check for two mistakes:

- Nesting something PolyCompose ships, such as `foundation-desktop` or a lifecycle jar. Fabric Loader picks the newest copy for the whole game, so every PolyCompose mod would run with yours.
- Arrows on the Compose lines, such as `1.13.0-alpha02 -> 1.13.0`. They mean your library asked for a newer Compose than PolyCompose ships. Your dev run then uses the newer one while players get the older one. Pick a version of the library built for the Compose version PolyCompose ships, or an older one.

On NeoForge, which needs the next release, a nested library jar must have `FMLModType: GAMELIBRARY` in its manifest. Without it, NeoForge loads the jar where it can't see PolyCompose's Compose classes. Compose libraries don't set it, so repack the jar with that line before you nest it. We tested this on 1.21.1 with jsontree and the Material 3 jars it needs.

## Compose Resources

This needs the next release. PolyCompose ships the library behind `Res`, so strings, plurals, images, SVGs and fonts from `composeResources` work in your mod. You need the Compose Gradle plugin to generate `Res`:

```kotlin
plugins {
    id("org.jetbrains.compose") version "1.13.0"
}

compose.resources {
    generateResClass = always
    packageOfResClass = "com.example.examplemod.res"
}
```

The plugin also needs `google()` in the `pluginManagement` repositories of `settings.gradle.kts`.

`packageOfResClass` has to be unique to your mod. It's also the folder your files go in inside the jar, so two mods with the same package would read each other's files.

If you nest a library that uses Compose Resources, add one more line to the [excludes above](#keep-stock-compose-ui-and-skia-out), so you don't get the stock version that draws with Skia:

```kotlin
    exclude(group = "org.jetbrains.compose.components")
```

Resources follow the language the player picked in Minecraft, and open screens update when it changes. If you have no translation for that language, the player gets the strings from your plain `values` folder.

## What doesn't work

Libraries that call Skia themselves, with imports from `org.jetbrains.skia` or `org.jetbrains.skiko`, can't work because Skia isn't there. That includes Coil, Haze, Cloudy and Compottie. PolyCompose has its own [image loading](content.md#images), and [blur and shaders](#blur-and-shaders) are covered below.

Desktop windows don't work either. `application`, `Window`, `DialogWindow`, `Tray` and `ImageComposeScene` compile, but crash when you use them. `Dialog` and `Popup` are fine, since they stay inside your screen. Name the first argument, as in `Dialog(onDismissRequest = { open = false })`, because desktop Compose has a second `Dialog` for windows.

These don't work in 3.3.0, and the next release fixes all of them:

- `isSystemInDarkTheme()` crashes the screen. Choose the theme yourself, like the example does with `darkColorScheme()`
- There is no `Dispatchers.Main`, so `viewModelScope`, `lifecycleScope` and `collectAsStateWithLifecycle` throw. `LaunchedEffect` and `rememberCoroutineScope` already run on the render thread, and `collectAsState` works
- Esc closes the whole screen even when a `Dialog` or menu is open. Register its close action with [`BackStack`](screens.md#esc-and-back) while it's open
- The `Font(...)` functions in `androidx.compose.ui.text.platform` aren't there. Use the ones in `org.polyfrost.compose.text`, which take a resource path, a `File` or bytes
- Compose Resources (`Res.string`, `Res.drawable` and so on) crashes. Load images with `rememberImage`
- Libraries built with an older Compose version can crash with `NoClassDefFoundError: androidx/compose/ui/graphics/SkiaBackedPath_skikoKt`, or the same with `Paint` or `PathMeasure`. Try a newer version of the library

## Blur and shaders

`Modifier.blur` works as usual. For anything beyond that, use PolyCompose's `Effect` classes in place of a Skia image filter or runtime shader:

```kotlin
package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import org.polyfrost.compose.effect.Backdrop
import org.polyfrost.compose.effect.Effect
import org.polyfrost.compose.effect.EffectShader
import org.polyfrost.compose.effect.asRenderEffect
import org.polyfrost.compose.effect.backdrop

fun Modifier.frosted(): Modifier = graphicsLayer {
    renderEffect = listOf(Effect.Blur(3.dp), Effect.Noise(0.2f)).asRenderEffect()
}

@Composable
fun BlurredPanel(content: @Composable () -> Unit) {
    val backdrop = Backdrop(effects = listOf(Effect.Blur(8.dp), Effect.Tint(Color.Black, 0.3f)))
    Box(Modifier.backdrop(backdrop, RoundedCornerShape(12.dp)).padding(12.dp)) { content() }
}

private val ColorSplit = EffectShader(
    key = "examplemod:color_split",
    source = """
        vec2 shift = vec2(polyParam(0) * polyTexel.x, 0.0);
        vec4 color = polySample(uv);
        vec4 left = polySample(uv - shift);
        vec4 right = polySample(uv + shift);
        return vec4(right.r, color.g, left.b, max(color.a, max(left.a, right.a)));
    """,
    paramCount = 1,
)

fun Modifier.colorSplit(pixels: Float): Modifier = graphicsLayer {
    renderEffect = Effect.Custom(ColorSplit, floatArrayOf(pixels)).asRenderEffect()
}
```

- `asRenderEffect()` turns one effect or a list of them into a normal Compose `RenderEffect`, which changes the element it's on. The other effects are `ColorMatrix`, `Refract` and `Highlight`
- `Modifier.backdrop` applies effects to whatever is behind the element, for frosted panels. `BackdropSource.GameFrame` as the `source` uses the game's picture without your UI
- `Blur` and `Custom` run in the order you list them. The other effects always run after those two

### Custom shaders

`source` is the body of one GLSL function that returns a `vec4`, so you can't declare helper functions in it. You can use these names:

| Name | What it is |
| --- | --- |
| `uv` | Where this pixel is in the source. Pass it to `polySample` |
| `polySample(uv)` | Reads the source at that position |
| `polyTexel` | Size of one source pixel, for offsets on `uv` |
| `polyParam(i)` | Number `i` from `params`, starting at 0. A shader can have up to 16 |
| `px` | Position in pixels from the top left of the element. On 1.21.1 and older, 3.3.0 starts it at a different point. The next release fixes that |

Colors have premultiplied alpha, both the ones you read and the one you return. Use old GLSL syntax if you support 1.8.9, where shaders can compile as GLSL 1.20. Newer versions use 1.50 or 3.30.

Give every shader its own `key`. If the source doesn't compile, PolyCompose draws the element without the effect and logs a warning.

PolyCompose doesn't draw effects with VulkanMod on 1.21.1. A `backdrop` uses its `fallback` color there, so set one if the panel needs to stay readable.
