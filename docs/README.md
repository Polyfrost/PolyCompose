# PolyCompose for mod developers

PolyCompose runs Compose Multiplatform inside Minecraft. You write ordinary `@Composable` functions and it handles drawing, input, controllers and the differences between game versions. Your screens, menus and HUD elements all come out of the same code on 1.8.9 and on 1.20.1 through 26.4, on Fabric, Ornithe, NeoForge and Forge.

- [Screens](screens.md)
- [Controllers](controllers.md)
- [HUD layers](hud.md)
- [Minecraft content and images](content.md)
- [Host hooks](hooks.md)

## Setup

Add PolyCompose to `depends` in your `fabric.mod.json` (or `ornithe.mod.json` on 1.8.9) so players get told when it's missing:

```json
"depends": {
  "polycompose": ">=3.0.0"
}
```

On NeoForge, add it to `META-INF/neoforge.mods.toml` instead. Use your own mod ID in the table name:

```toml
[[dependencies.examplemod]]
modId = "polycompose"
type = "required"
versionRange = "[3.0.0,)"
ordering = "AFTER"
side = "CLIENT"
```

Keep `ordering = "AFTER"`, because PolyCompose starts in its mod constructor and yours has to run after it.

Forge 1.20.1 reads `META-INF/mods.toml`, which has `mandatory = true` in place of `type`. Forge runs mod constructors in parallel and `ordering` doesn't change that, so don't use Compose in yours. Set it up in `FMLClientSetupEvent` or later.

PolyCompose ships the Compose runtime itself, so don't bundle Compose in your own jar. Apply the Kotlin Compose compiler plugin with the same Kotlin version PolyCompose is built with (2.5.0), and keep Compose on `compileOnly`.

The examples in these pages use Mojang names from 26.3. Older versions use different class names in places (`GuiGraphics` instead of `GuiGraphicsExtractor`, and Feather names on 1.8.9), but the PolyCompose calls stay the same unless a page says otherwise.

## Internal API

Kotlin asks for `@OptIn(InternalPolyComposeApi::class)` when you use something that only exists for PolyCompose itself, like `GlHost` or `PolyTessellator`. Those parts can change or disappear in any release, so avoid them where you can. The warning comes with the next release. 3.3.0 doesn't have it.

## Turning it off

Players can launch with `-Dpolycompose.ui.disable` to switch every PolyCompose screen and HUD off. Your mod keeps loading, so make sure it still works without its UI.
