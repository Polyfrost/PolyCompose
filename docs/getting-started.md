# Getting started

This page sets up a new mod and opens a PolyCompose screen in game. It covers release 3.3.0.

You need JDK 25, plus JDK 21 for Minecraft 1.21.1 and 1.21.11. The builds below use Gradle 9.9.4.

## Versions

| Minecraft | Loader | Artifact | Java | Fabric Loader | Fabric API or OSL |
| --- | --- | --- | --- | --- | --- |
| 1.8.9 | Ornithe | `polycompose-1.8.9-ornithe` | 25 | 0.19.5 | OSL 0.21.1 |
| 1.21.1 | Fabric | `polycompose-1.21.1-fabric` | 21 | 0.19.5 | 0.116.19+1.21.1 |
| 1.21.11 | Fabric | `polycompose-1.21.11-fabric` | 21 | 0.19.5 | 0.141.7+1.21.11 |
| 26.1 to 26.1.2 | Fabric | `polycompose-26.1-fabric` | 25 | 0.19.5 | 0.155.5+26.1.2 |
| 26.2 | Fabric | `polycompose-26.2-fabric` | 25 | 0.19.5 | 0.161.2+26.2 |
| 26.3 | Fabric | `polycompose-26.3-fabric` | 25 | 0.19.5 | 0.170.0+26.3 |
| 26.4 and 26.4.1 | Fabric | `polycompose-26.4-fabric` | 25 | 0.20.1 | 0.170.1+26.4.1 |

The Java and Fabric Loader versions are the lowest PolyCompose accepts. The Fabric API and OSL versions are the ones the example uses.

These are the same for every Minecraft version:

| | Version |
| --- | --- |
| Kotlin | 2.5.0 |
| Fabric Language Kotlin | 1.14.4+kotlin.2.5.0 |
| Compose Multiplatform | 1.13.0-alpha02 |
| Compose runtime | 1.13.0-alpha03 |
| `navigation-compose` | 2.10.0-rc01 |
| Lifecycle and ViewModel | 2.11.0 |

The next release moves to Compose 1.13.0 and `navigation-compose` 2.10.0.

The next release adds NeoForge, Forge and Minecraft 1.20.1. The code for them is on the main branch, but there are no artifacts to depend on yet.

## Project files

All the artifacts are in the group `org.polyfrost` on `https://repo.polyfrost.org/releases`. PolyCompose brings Compose with it, so you don't add any Compose dependency yourself. You do need the Compose compiler plugin, in the same version as Kotlin.

Every project needs this in `gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx3G
```

Then follow the section for your Minecraft version.

### Fabric on 26.x

`settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
    }
}

rootProject.name = "examplemod"
```

`build.gradle.kts`:

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.compose") version "2.5.0"
    id("net.fabricmc.fabric-loom") version "1.20.2"
}

group = "com.example"
version = "1.0.0"

repositories {
    maven("https://repo.polyfrost.org/releases")
    google()
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:26.4.1")
    implementation("net.fabricmc:fabric-loader:0.20.1")
    implementation("net.fabricmc.fabric-api:fabric-api:0.170.1+26.4.1")
    implementation("net.fabricmc:fabric-language-kotlin:1.14.4+kotlin.2.5.0")
    implementation("org.polyfrost:polycompose-26.4-fabric:3.3.0")
}

kotlin {
    jvmToolchain(25)
}
```

`google()` has to stay, because Compose depends on `androidx` libraries that are only there. For another 26.x version, change the Minecraft, Fabric Loader, Fabric API and PolyCompose lines to match the table.

`src/main/resources/fabric.mod.json`:

```json
{
  "schemaVersion": 1,
  "id": "examplemod",
  "version": "1.0.0",
  "name": "Example Mod",
  "environment": "client",
  "entrypoints": {
    "client": [
      {
        "adapter": "kotlin",
        "value": "com.example.ExampleMod"
      }
    ]
  },
  "depends": {
    "minecraft": "~26.4",
    "java": ">=25",
    "fabric-api": "*",
    "fabric-language-kotlin": ">=1.14.4",
    "polycompose": ">=3.3.0"
  }
}
```

### Fabric on 1.21.1 and 1.21.11

These versions are obfuscated, so they use the remapping version of Loom, `modImplementation` and Mojang's mappings. `settings.gradle.kts` is the same as for 26.x.

`build.gradle.kts`:

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.compose") version "2.5.0"
    id("net.fabricmc.fabric-loom-remap") version "1.20.2"
}

group = "com.example"
version = "1.0.0"

repositories {
    maven("https://repo.polyfrost.org/releases")
    google()
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.11")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:0.19.5")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.141.7+1.21.11")
    modImplementation("net.fabricmc:fabric-language-kotlin:1.14.4+kotlin.2.5.0")
    modImplementation("org.polyfrost:polycompose-1.21.11-fabric:3.3.0")
}

kotlin {
    jvmToolchain(21)
}
```

`fabric.mod.json` is the same as for 26.x, except for `depends`:

```json
  "depends": {
    "minecraft": "1.21.11",
    "java": ">=21",
    "fabric-api": "*",
    "fabric-language-kotlin": ">=1.14.4",
    "polycompose": ">=3.3.0"
  }
```

### Ornithe on 1.8.9

Ornithe adds the Ploceus plugin on top of Loom. PolyCompose brings Pylon, which replaces the game's LWJGL 2, so your build has to exclude the old one.

`settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.ornithemc.net/releases")
        gradlePluginPortal()
    }
}

rootProject.name = "examplemod"
```

`build.gradle.kts`:

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.compose") version "2.5.0"
    id("net.fabricmc.fabric-loom-remap") version "1.20.2"
    id("ploceus") version "1.20.1"
}

group = "com.example"
version = "1.0.0"

repositories {
    maven("https://repo.polyfrost.org/releases")
    maven("https://maven.cloverclient.com/releases")
    google()
    mavenCentral()
}

configurations.configureEach {
    exclude(group = "org.lwjgl.lwjgl")
}

ploceus {
    setIntermediaryGeneration(2)
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings(ploceus.featherMappings("3"))
    modImplementation("net.fabricmc:fabric-loader:0.19.5")
    modImplementation("net.fabricmc:fabric-language-kotlin:1.14.4+kotlin.2.5.0")
    modImplementation("org.polyfrost:polycompose-1.8.9-ornithe:3.3.0")
}

ploceus.dependOsl("0.21.1")

kotlin {
    jvmToolchain(25)
}
```

Pylon comes from the Clover repository. The file is still called `fabric.mod.json`, and only `depends` differs from the 26.x one:

```json
  "depends": {
    "minecraft": "1.8.9",
    "java": ">=25",
    "osl-keybinds": "*",
    "osl-lifecycle-events": "*",
    "fabric-language-kotlin": ">=1.14.4",
    "polycompose": ">=3.3.0"
  }
```

## Your first screen

`src/main/kotlin/com/example/SettingsScreen.kt` is the same on every version:

```kotlin
package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.polyfrost.compose.minecraft.platform.McScreens
import org.polyfrost.compose.minecraft.screen.ComposeScreen

class SettingsScreen : ComposeScreen() {
    @Composable
    override fun compose() {
        val name = rememberTextFieldState()
        Column(
            Modifier.fillMaxSize().background(Color.White).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Settings")
            TextField(name, label = { Text("Name") })
            Button(onClick = { McScreens.close() }) { Text("Done") }
        }
    }
}
```

`Text`, `TextField` and `Button` come from Material 2, which ships with PolyCompose. If you want Material 3, see [Other Compose libraries](libraries.md).

## Opening it

`McScreens.display(SettingsScreen())` opens the screen and works from any thread. The example does that when the player presses K.

`src/main/kotlin/com/example/ExampleMod.kt` on 26.x:

```kotlin
package com.example

import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping
import org.polyfrost.compose.minecraft.platform.McScreens

object ExampleMod : ClientModInitializer {
    override fun onInitializeClient() {
        val openSettings = KeyMappingHelper.registerKeyMapping(
            KeyMapping("key.examplemod.settings", InputConstants.KEY_K, KeyMapping.Category.MISC),
        )
        ClientTickEvents.END_CLIENT_TICK.register {
            while (openSettings.consumeClick()) McScreens.display(SettingsScreen())
        }
    }
}
```

Fabric API and Minecraft renamed a few things here, so older versions need small changes:

- On 1.21.1 and 1.21.11, import `net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper` and call `KeyBindingHelper.registerKeyBinding`.
- On 1.21.1, also use `KeyMapping.CATEGORY_MISC` for the category.

On 1.8.9, OSL has the key bindings and the tick event:

```kotlin
package com.example

import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.options.KeyBinding
import net.ornithemc.osl.keybinds.api.KeybindEvents
import net.ornithemc.osl.keybinds.api.KeybindRegistry
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents
import org.lwjgl.input.Keyboard
import org.polyfrost.compose.minecraft.platform.McScreens

object ExampleMod : ClientModInitializer {
    private lateinit var openSettings: KeyBinding

    override fun onInitializeClient() {
        KeybindEvents.REGISTER_KEYBINDS.register {
            openSettings = KeybindRegistry.register("key.examplemod.settings", Keyboard.KEY_K, "key.categories.misc")
        }
        MinecraftClientEvents.TICK_END.register {
            while (openSettings.consumeClick()) McScreens.display(SettingsScreen())
        }
    }
}
```

`src/main/resources/assets/examplemod/lang/en_us.json` gives the key a name in Controls:

```json
{
  "key.examplemod.settings": "Open settings"
}
```

## Running it

Run `./gradlew runClient`, open a world and press K.

`./gradlew build` puts the mod in `build/libs/examplemod-1.0.0.jar`. Players need PolyCompose and Fabric Language Kotlin next to it, plus Fabric API, or OSL and Pylon on 1.8.9.

## What ships with PolyCompose

These are in the PolyCompose jar and on your compile classpath, so you don't have to add them:

- Compose runtime, UI, foundation and animation
- Material 2, without the icon libraries
- `navigation-compose`
- `lifecycle-runtime-compose` and `lifecycle-viewmodel-compose`
- AndroidX `graphics-shapes`, `collection` and `savedstate`

Coroutines, `kotlinx.serialization` and `kotlinx-datetime` come from Fabric Language Kotlin.

Material 3 is not included, and [Compose Resources](libraries.md#compose-resources) come with the next release. [Other Compose libraries](libraries.md) explains how to add a library, and what doesn't work.

## Next steps

[Screens](screens.md) covers what you can override on a `ComposeScreen`, and [HUD layers](hud.md) shows how to draw Compose on the HUD.
