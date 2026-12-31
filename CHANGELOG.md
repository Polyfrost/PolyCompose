# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- NeoForge support for 1.21.1, 1.21.11 and 26.1-26.4
- 1.20.1 support on Fabric and Forge
- Added Controlify 4.0 support on 26.1 and newer. Controlify 3 still works on 26.1–26.3
- Controller scrolling can be rebound with Controlify 4 (Menu: scroll up/down/left/right)
- API: Screens can override `ComposeScreen.onSceneRebuilding(SceneFailure)` to learn what made their scene fail, and whether it happened during input
- API: Added `GlHost.HudLayer.failure` and `GlHost.hudFailure`, so a mod can tell that a live part of its HUD layer failed and leave it out
- API: `ComposeOptions.isDarkTheme` sets what `isSystemInDarkTheme()` returns in your screens and HUDs. It is dark by default
- API: `ComposeOptions.reducedTransparency` and `ComposeOptions.increasedContrast` make liquid glass easier to read in your screens and HUDs
- API: `ComposeOptions.defaultFontFamily` sets the font for text without one in your screens and HUDs
- API: Added support for Compose Resources, so mods can use strings, plurals, images, SVGs, and fonts from `Res`. They follow the language picked in Minecraft
- API: Added `PolyRenderer.refractBackdrop`, which draws refracting glass with your own color fringing and blur
- API: `BackdropSupport.isAvailable` and `BackdropSupport.unavailableReason` tell you whether backdrop effects work, and why not

### Changed

- API: Updated Compose to 1.13.0. It removes experimental API from the alpha: `UiMediaScope.Posture`, `BlurScope.radius`, and parts of `PolygonShape` and `DragAndDropTransferAction`. Mods that use these need an update
- API: Coroutines launched on the render thread from Compose screens and HUDs now start right after the code that launches them, instead of inside `launch`
- API: `ComposeOptions.onPointer` now gets the HUD scene that takes the pointer. PolyCompose also calls it when a screen closes under the pointer
- API: The node API (`NodeText`, `PolyModifier`, and so on) is now in its own artifact, `org.polyfrost:polycompose-nodes`. Add it as `compileOnly` if your mod uses it. The mod jar still includes it
- API: `Effect.Refract` has no color fringing unless you set `dispersion`
- API: `Effect.Highlight` needs a color
- API: `ComposeOptions.focusRing` can be `null` to draw no focus ring
- API: `ComposeOptions.reducedMotion` now also calms liquid glass
- API: `drawBackdrop` takes the `ComposeOptions` whose liquid glass settings it should follow
- The default controller focus ring is now a thin white square with a black edge
- The profiler now uses the game font
- API: Implementation details that some mods use, such as `GlHost`, `StoredGLState`, `OffscreenTarget`, `PolyTessellator`, and the profiler, now need `@OptIn(InternalPolyComposeApi::class)`. They can change in any release
- The game no longer starts with OneConfig older than 1.14.0, VanillaHUD older than 3.5.28, or Keyframe 1.0.2 and older, because they use parts PolyCompose no longer has. Update those mods first
- API: Text without a font now uses the game font instead of Inter
- API: `FontManager.setDefault` no longer changes the text in Compose screens and HUDs, so one mod can't change another mod's font. It still applies to `PolyFont.default`, `NodeText`, and text in SVGs. Use `ComposeOptions.defaultFontFamily`

### Removed

- API: `chromaBrush`, `Modifier.chromaBackground`, and `Modifier.chromaBorder`. Use `PolyColor.toComposeBrush()` with `background` or `border`
- API: `Backdrop.glass` and `Backdrop.frosted`. Build a `Backdrop` with the effects you want
- API: `PolyShadow.drop`, `PolyShadow.ambient`, and the default values of `PolyShadow`
- API: The named `PolyColor` shades, except `WHITE`, `BLACK`, and `TRANSPARENT`
- API: The second names for node types, such as `NodeModifier` and `NodeAlign`. Use `PolyModifier`, `PolyAlign`, and so on
- API: `GlassSupport` and `GlassSurface`. Use `BackdropSupport`
- API: `Modifier.polyGlass`, `polyGlassSplit`, `polyGlassGlow`, `PolyGlassLight`, `drawBackdropGlass`, and `PolyRenderer.backdropGlass`. PolyGlass is now part of the Polyfrost design system. For your own glass, use `PolyRenderer.refractBackdrop`
- API: The Inter font files, and the font names `inter`, `inter-medium`, `inter-semibold`, and `inter-bold`
- API: `LiquidGlassSettings`, which applied to every mod at once. Use `reducedTransparency`, `increasedContrast`, and `reducedMotion` in your `ComposeOptions`
- API: The lists `ComposeHost.gameInput`, `overlays`, `fontListeners`, and `legacyInput`, where any mod could remove another mod's hooks. Use `addGameInput`, `addOverlay`, `onFontsChanged`, and `addLegacyInput`
- API: Settings that only PolyCompose should change: `BackStack.owner`, `HudLayer.shared`, `PolyBitmap.decoder`, the `measure` properties of `McFontQueue`, `McGlyphs.source`, `McGlyphs.obfuscate`, `PolyGlyphPage.rasterizer`, and `PolyGlyphPage.recorder`. `ImageLoader.maxDownloadBytes` and `ImageLoader.maxImagePixels` are now read-only
- API: `ImageLoader.clear()`, which cleared the images of every mod. Use `clear(owner)`
- API: `BackStack.push` and `BackStack.remove`. Use `BackStack.register` and close what it returns
- API: `ComposeOptions.onInputKind(owner, keyboard)` and `ComposeScreen.onSceneRebuilding()`. Override the versions that take an `InputKind` and a `SceneFailure`
- API: `ControllerActions`, `ControllerAction`, and `ControllerButton` in `org.polyfrost.compose.minecraft.compat.controlify`. Use the ones in `org.polyfrost.compose.host.controller`
- API: Hidden functions that were only kept for mods built against older versions
- API: Implementation details no mod was using, such as `PolyGraphics`, `PolyComposePath`, `EmojiFace`, `LoadedMods`, `BackgroundTasks`, `HostClipboard`, and `Warmup`
- API: The deprecated `PolyBox`, `PolyRow`, `PolyColumn`, `PolyText`, `PolyMcText`, `PolyImage`, `PolySpacer`, `PolyRect`, and `PolyCanvas` composables. Use the `Node` versions

### Changed

- Reduced memory use on 1.20.1 and 1.21.1 by about 12 MB by storing the game font's Unicode glyphs more compactly
- Reduced graphics memory use of HUDs on 1.20.1 and 1.21.1

### Fixed

- Fixed the controller button guide showing on Compose screens while playing with keyboard and mouse
- Fixed offscreen content such as OneConfig's config previews being drawn upside down with VulkanMod on 1.21.1
- Fixed item icons being drawn upside down, swapped, or blank with VulkanMod on 1.21.1
- Fixed gray images being drawn too bright on 1.21.1 and older
- Fixed screens sometimes not opening when another thread registered a font at the same moment, such as CrashPatch's crash screen during startup on 1.8.9
- Fixed screens that open before the game has started its mods staying blank, such as CrashPatch's screen after a crash during startup
- API: Fixed `McContent`, `EntityPreview`, and `PlayerPreview` staying blank below about 4 FPS
- API: Fixed screens sometimes being rebuilt, which closed their popups, when a `LaunchedEffect` scrolled a lazy list or grid in the same frame its items changed
- Fixed centered and justified Compose text in the game's font sometimes having letters that are a pixel too wide
- Fixed text on open Compose screens and HUDs keeping its old size and fallback font after a font is registered or a resource pack changes the game font
- Fixed a crash in mods that draw player heads when another mod had already unloaded the skin
- API: Fixed `McContent`, `EntityPreview`, and `PlayerPreview` still rendering while scrolled out of view
- Fixed item icons that failed to draw sometimes showing another item on 1.8.9 and 1.21.1
- API: Fixed libraries built with an older Compose version, such as compose-shimmer and konfetti, crashing when they draw
- API: Fixed Compose libraries that convert Java images crashing
- API: Fixed gaps in filled shapes made from several paths, such as the area under a line chart
- API: Fixed a crash when a path is added to itself
- API: Fixed screens and HUDs crashing when they call `isSystemInDarkTheme()`
- API: Fixed `Dispatchers.Main`, `viewModelScope`, and `collectAsStateWithLifecycle` not working
- Fixed the game refusing to start when another mod includes Skia
- Fixed Esc and controller B closing the whole screen instead of the open dialog, menu, or page
- Fixed holding Esc closing a dialog and then the screen behind it
- API: Fixed Shift, Ctrl, and Alt clicks not being recognised on HUD layers and on screens opened with the key held
- Fixed typing in HUD text fields on 1.8.9, where E deleted text and Backspace did nothing
- API: Fixed typed characters reaching Compose as `KeyDown` events instead of `Unknown`, as desktop Compose sends them
- API: Fixed all screens and HUD layers sharing one lifecycle and one set of ViewModels, which were never cleared
- API: Fixed `rememberSaveable` state being lost when a screen or HUD layer is rebuilt after an error
- Fixed screens staying blank after a crash during startup on 1.8.9, such as CrashPatch's
- Fixed game font text staying invisible on screens that open after a startup crash
- API: Fixed a crash when a mod measures game font text before the game has loaded its font
- Fixed the game hanging on exit when a mod includes Swing coroutines and a ViewModel is still running
- API: Fixed the standard Compose `Font(...)` functions and font types, which crashed or showed the default font
- API: Fixed monospace, serif, and cursive text showing in the default font. It now uses matching system fonts
- API: Fixed text disappearing when no default font is set. It now uses the game font
- API: Fixed SVG text on top of a shape showing as a solid box
- API: Fixed SVGs sized in `pt`, `pc`, `mm`, `cm`, or `in` having no size or the wrong one
- API: Fixed `px` in `Effect.Custom` shaders starting at a different point on 1.21.1 and older
- API: Fixed gradient masks fading the wrong area and moving content drawn after them
- API: Fixed eight blend modes, such as `SrcIn`, `SrcAtop`, and `Screen`, drawing as normal colors on 1.21.11 and newer
- API: Fixed masks made with a blended layer leaving content visible outside the mask's shape
- API: Fixed blurred shapes and shadows with a blend mode such as `SrcIn` or `Src` erasing the area around them
- API: Fixed blurred shapes drawn with `Clear` erasing too little when their color is see-through
- API: Fixed `dropShadow` and `innerShadow` having hard edges on custom shapes
- API: Fixed Minecraft font text ignoring rounded corners, masks, and blend modes on 1.21.11 and newer
- API: Fixed points drawn with a gradient showing up black
- API: Fixed tiled images not updating after they were redrawn
- API: `OffscreenReadback` now reports that it is not supported with VulkanMod on 1.21.1, where it always failed
- Fixed notifications and other overlays being drawn over themselves again and again on 1.8.9 and 1.21.1 while Dynamic FPS skips frames in the background
- API: Fixed `Modifier.border` drawing nothing on `CutCornerShape` and other custom shapes
- API: Fixed holes that touch the edge of a shape, or each other, being filled in
- API: Fixed shapes, images, and text going missing inside circle and pill clips while they move or scale
- API: Fixed `Path.arcTo` not connecting to a closed shape before it, and `Path.lineTo` after `Path.op` starting at 0, 0

## [3.3.0] - 2026-12-25

### Added

- API: Added `McPlayerFaces.updateSkin`, so a skin changed while the game runs shows on player heads
- API: Screens can override `ComposeScreen.clearsFocusOnOutsideClick` to keep the focus when clicking outside a text field

### Changed

- Clicking outside a text field on a Compose screen now unfocuses it
- Improved player head loading performance on 1.8.9 and 1.21.1
- The profiler overlay key is now unbound for everyone who still had it on F9 from an older version. If you set your own key, bind "Toggle profiler overlay" in Controls again
- API: `SkinHeads.register` on 26.4 takes skin textures registered by mods, so player heads can show them
- Moved the build to the shared Polyfrost Gradle plugin and fixed the problems its code checks found

### Fixed

- Fixed heads staying on the default skin after leaving a server that had no skin for the player
- Fixed your own head keeping the skin a server gave you after you leave
- Fixed the title screen panorama jumping on 1.8.9
- Fixed a false "Optional hook did not apply" warning about the HUD draw counter in the 1.8.9 log
- Fixed the menu blur going missing when Blur+ is installed

## [3.2.2] - 2026-12-19

### Added

- API: `McPlayerFace` and `NodeMcPlayerFace` can draw from `McSkinLayers` instead of a player id

### Fixed

- Fixed `McPlayerFaces.layers` not loading downloaded player skins on 26.4
- Fixed mirrored text drawing its letters unflipped

## [3.2.1] - 2026-12-15

### Changed

- Compose screens and HUDs are never bigger than vanilla's GUI at the current GUI scale, instead of shrinking by the GUI scale divided by Auto. They no longer get tiny at GUI scale 2 on large windows
- API: Replaced `LocalGuiScaleFactor` and `McWindow.guiScaleFactor()` with `LocalMaxDensity` and `McWindow.maxDensity()`. UIs that fit themselves to the window cap their density with it

## [3.2.0] - 2026-12-15

### Added

- API: Added `ControllerNavigation`, so controller mods other than Controlify can move focus, press, go back and scroll in Compose screens, 1.8.9 included
- API: Added `ComposeHost.overrideGuiScale` for mods that set a GUI scale that isn't a whole number
- API: Added `LocalGuiScaleFactor` and `McWindow.guiScaleFactor()`, the GUI scale divided by the one Auto would pick. UIs that fit themselves to the window can multiply their fit by it so they shrink with the GUI scale too
- API: Added `McPlayerFaces.remoteFetchAllowed`. Set it to false to stop player heads downloading skins from Mojang. Heads whose skin the game hasn't loaded show the default skin until it's set back to true
- API: `McPlayerFace` with a `McHeadStyle` takes a `shape` to clip face and flat heads to, and a `ring` colour and `ringWidth` drawn around the outside of the head. On `LAYERED` heads the outline follows the edge of the hair overhang, and skins without an outer layer are drawn like flat heads
- API: `NodeMcPlayerFace` with a `McHeadStyle` takes a corner `radius`, `ring` and `ringWidth`, and draws them the same way as `McPlayerFace`
- API: Added `Modifier.outerBorder`, which draws a border around the outside of a shape so it covers none of the content

### Changed

- Player heads drawn with a `McHeadStyle` have sharp edges instead of a blurred outer pixel
- Compose screens and HUDs get smaller when the GUI scale is set below Auto
- Korean, Chinese and Japanese characters the UI font doesn't have now use a font installed on the system instead of Minecraft's unifont
- The profiler overlay key is unbound by default. Bind "Toggle profiler overlay" in Controls to use it

### Fixed

- Fixed the F3 debug screen drawing over PolyCompose screens on 1.8.9 and 1.21.1
- Fixed glass panels on 1.8.9 hiding HUD elements under them while a HUD cache such as Polydium's draws into its own framebuffer
- Fixed screens and HUDs drawing at the wrong size when a mod sets a GUI scale that isn't a whole number
- Fixed heads drawn for the local player (a `null` id) keeping the old skin after an account switch

## [3.1.7] - 2026-12-14

### Added

- API: Added `BlazeHudLayer` and `GlHost.newHudLayer()` for a second cached HUD layer that can be drawn at another point in the frame
- API: `ComposeScreen.isPointerOverContent()` tells whether the screen's content would take a click at the mouse (a pointer target, a popup or dialog under it, or a dialog or focusable popup that takes clicks outside itself), so HUD overlays can leave those clicks to the screen
- API: Added `McSprites.mobEffectSprite` and `McSprites.drawAtlasSprite` to draw vanilla atlas sprites with their live animation frame

### Changed

- Faster scrolling in lazy lists and grids, and cached layers are no longer redrawn every frame while they move
- Faster animated radial gradients
- HUDs now only composite the parts that were drawn on 1.8.9 and 1.21.1

### Fixed

- Fixed resource packs with core shader overrides, such as Immersive Interfaces, drawing stretched copies of text and icons over the UI
- Fixed the game freezing or running out of memory when the window has a zero width or height
- Fixed a screen reopened from its own click opening blank
- Fixed chroma HUD text freezing on 1.8.9
- Fixed one HUD failing to recompose freezing every other HUD

## [3.1.6] - 2026-12-12

### Fixed

- Fixed the UI failing to render with VulkanMod on Minecraft 1.21.1

## [3.1.5] - 2026-12-09

### Added

- Added support for Minecraft 26.4. Controlify integration isn't available there yet, since Controlify has no 26.4 build

## [3.1.4] - 2026-12-06

### Added

- API: Restored GUI accessors

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [3.1.3] - 2026-12-04

### Added

- Added `ComposeScreen.drawDetached` on 1.8.9 for drawing a screen into another framebuffer at its own size

### Changed

- `Modifier.polyGlassSplit` draws once when both halves have the same alpha and skips empty halves
- Updated Kotlin to 2.5.0. PolyCompose now requires Fabric Language Kotlin 1.14.4+kotlin.2.5.0 or above

### Fixed

- Fixed a crash with VulkanMod when drawing oversized item icons
- Fixed media and volume keys opening the profiler overlay when the profiler keybind is unbound
- Thin rounded borders, such as chat bubbles at low GUI scale, keep their hole instead of filling solid

## [3.1.2] - 2026-12-02

### Changed

- Item icons on 1.21.8 and newer are drawn by vanilla's own GUI item renderer, so animated and enchanted items, oversized models such as tridents, and resource pack item models look the same as in vanilla menus
- Item icons fade, clip to rounded and masked containers, follow blend modes and rotate with perspective layers like the rest of the UI
- Icons that scale up with `maxScale` stay sharp from the start of the animation
- Blaze rendering is used on 1.21.8 and 1.21.10 as well

### Fixed

- Fixed a crash when opening a screen on Pojav and Zalith launchers

## [3.1.1] - 2026-12-01

### Fixed

- Fixed the first and last rows of grouped sections, and other shapes with only some corners rounded, not taking clicks
- The glass theme's hover glow and rim follow each corner's own radius, so rows rounded only on top or bottom no longer get an outline with all four corners rounded
- Focusing an element no longer brings the game window to the front

## [3.1.0] - 2026-12-01

### Added

- Added `Modifier.focusEntry`, which makes focus land on the selected item when it moves into a row of choices such as tabs
- Added `ComposeOptions.focusRing` for styling the focus ring, `Modifier.hidesFocusRing` for widgets with their own focus look, `Modifier.focusWhenShown` for panels that should take focus when a controller opens them, `Modifier.controllerFocusScope` for keeping focus inside a panel, and `ComposeScreen.controllerGuide` for moving or hiding the button guide
- Added `Modifier.controllerArrows` for widgets such as sliders that want the d-pad's arrow keys before focus moves
- X opens the focused element's context menu when it supports the Menu key
- Added `Modifier.controllerPan`, which hands the right stick to a focused element instead of scrolling, for things like 3D previews and zoomed images
- Added `Modifier.controllerAction` for running code when X, Y, a bumper, a trigger, a stick click, Back or Start is pressed on a focused element. Its label shows in Controlify's button guide. Back has no default button, because View toggles Controlify's cursor
- Added `Controllers` to `polycompose-core`, so mods that only depend on the core can register controller actions, check `Controllers.isActive`, read the sticks and stop the right stick from turning the camera while an overlay is open
- Added `Controllers.captureGameplay()` for overlays such as radial wheels. While it's held, Controlify stops moving the player and sending gameplay buttons, but your own actions and the sticks keep working
- Added `InputKind` and `ComposeOptions.onInputKind(owner, kind)`, which now reports controller navigation too, and `KeyEvent.isFromController`
- Added `PolyModifier.widthIn` and `PolyModifier.heightIn` for minimum and maximum sizes, and `PolyModifier.fitContent`, which shrinks a node's content to fit when it overflows

### Changed

- The d-pad and left stick move focus to the closest element in that direction, keep to the current row or column, and scroll lists to reach elements that are off screen. From a focused pane they move into its links and buttons. Focus stays inside an open popup or panel, and controller actions on the screen behind an open dialog don't fire
- When the d-pad or left stick can't move focus any further, the focused element gets an arrow key instead, so menus that move their own highlight work with a controller
- Focus comes back to where you were after a menu, dialog or panel closes, or when the focused element disappears, instead of starting over from the top
- A sends Enter to the focused element before the screen's own key handling, so screens that react to Enter no longer take presses away from the focused button
- `Controllers.register` takes a `ControllerContext`, so an action can work in game, in screens or both. Actions default to in game only
- In Controlify's mixed input mode, `Controllers.isActive` follows whichever device the player used last

### Deprecated

- `org.polyfrost.compose.minecraft.compat.controlify.ControllerActions`, `ControllerAction` and `ControllerButton` are deprecated in favour of the new classes in `org.polyfrost.compose.host.controller`

### Fixed

- Fixed Compose HUDs on 1.8.9 not showing up in-game when Argentum's Direct Rendering is on. This needs Argentum 1.1.0 or newer
- Fixed screens not redrawing when their content changed in the background, so they stayed blank or out of date until you moved the mouse
- Fixed a frosted panel sometimes staying over the game after switching menus
- Fixed radial wheels and other things drawn straight onto the HUD flickering on 1.8.9 when the HUD is cached
- Fixed the game drawing the wrong texture on 1.21.1-1.21.10 when a skin finished loading while PolyCompose was drawing
- Fixed CJK characters, symbols and Force Unicode Font text on 1.21.1-1.21.5 not using the game's unicode font

## [3.0.10] - 2026-11-28

### Fixed

- PolyCompose now seamlessly replaces the old Compose Multiplatform instead of conflicting with it, to fix issues for people who still have both

## [3.0.9] - 2026-11-24

### Fixed

- Fixed enchanted item icons on 1.21.11 and newer being drawn by the game's item renderer instead of the icon atlas, which has PolyCompose's own glint

## [3.0.8] - 2026-11-24

### Added

- Added `McGlyph.boldAdvance` and `McGlyph.shadow`, set separately from `offset`

### Changed

- Minecraft-font text on 1.8.9 now uses the text renderer's font sheet, widths and unicode mode instead of a bundled copy of the vanilla font, so resource packs with OptiFine or MCPatcher fonts (loaded by Cera) and unicode languages show the right font
- Minecraft-font text on 1.8.9 uses Argentum's exact character widths when Argentum is installed

### Fixed

- Fixed bold unicode characters being too narrow, and the bold and shadow offsets of unicode characters not matching the game
- Fixed large images drawn with linear filtering inside a rounded clip not showing up

## [3.0.7] - 2026-11-24

### Added

- Added `McHeadStyle` and `McPlayerFaces.drawHead` for drawing player heads as only the face, flat, or in 3D with the hat at 9/8 the size of the face like the player model. `McPlayerFace` and `NodeMcPlayerFace` take a style too

### Changed

- Your own face on 1.8.9 now follows your player's skin, the same as on newer versions

### Fixed

- Fixed translucent hats showing the face through them. Each head is now drawn as one image
- Fixed players on a default skin having their skin downloaded when the player list already had it
- Fixed a player's skin being downloaded again after they left the player list
- Fixed 3D heads losing detail on HD skins
- Fixed player faces on 1.8.9 staying on Steve or Alex when the skin was still downloading
- Fixed player faces read by texture keeping old images after a resource reload

## [3.0.6] - 2026-11-23

### Fixed

- Fixed hotbar items disappearing with VanillaHUD when a GUI scale mod such as Precise GUI Scale or FineScale is used on 26.1 and newer

## [3.0.5] - 2026-11-23

### Added

- Added `GuiItemRenderer`, which the 1.21.11 and newer renderer implements, for drawing an item through the game's GUI item pass

### Changed

- Improved HUD performance: live canvas batches that haven't changed stay in the shared vertex buffer instead of being uploaded again every frame below 1.21.11, and text repaints reuse measured line widths on 1.21.11 and newer
- Animated item icons are drawn by the game's own item renderer on 1.21.11 and newer instead of being rendered into the atlas again every tick

### Fixed

- Fixed enchanted item icons showing a dark square on 1.8.9 when the glint overlay isn't available

## [3.0.4] - 2026-11-22

### Added

- Added `PolyNode.reportsLayoutChanges`, `liveMeasure` and the `notify*` methods so custom nodes can skip full relayouts, `IntSupplier` overloads of `live` and `mcTextLive`, and `PolyTessellator.submitBuffer`

### Changed

- Improved HUD performance on every version, most of all on 1.8.9. HUDs that haven't changed are no longer laid out and recorded again each frame, 1.8.9 and 1.16 to 1.21.10 keep the HUD in a cached texture, and text, item icons and both renderers allocate much less per frame
- Enchanted items in HUDs are rendered once with their glint drawn on top, instead of being rendered again every tick
- `PolyGlyphPage.Page.pixels` is now a getter, so mods compiled against the old field need a rebuild

### Fixed

- Fixed HUD item icons lagging a frame behind on 26.1 and newer
- Fixed live canvases in the cached HUD not updating when the state they read changed below 1.21.11
- Fixed characters from `legacy_unicode` fonts not loading below 1.21.11
- Fixed sprites not loading from protected server resource packs

## [3.0.3] - 2026-11-22

### Changed

- Improved performance on 1.8.9 by no longer querying and rebinding the main framebuffer every frame to find its ID

### Fixed

- Fixed `NodeMcItemIcon` sometimes still drawing the old item after its stack changed

## [3.0.2] - 2026-11-21

### Added

- Added `maxScale` to `McItemIcon` and `NodeMcItemIcon` for icons that animate their scale, so they're rendered once at full resolution and stay sharp

### Fixed

- Fixed item icons in HUDs showing up blank for their first frame
- Fixed a crash when a HUD element drew text at an invalid position, which VanillaHUD could trigger
- Fixed faded text, like EvergreenHUD's blinking potion effects, not showing on 1.8.9 after the window was resized
- Fixed item icons being rendered again over and over while their scale animates, like VanillaHUD's hotbar pickup bounce

## [3.0.1] - 2026-11-21

### Fixed

- Fixed the class warm-up stopping with an error on startup when a mod like LibJF also transforms classes

## [3.0.0] - 2026-11-21

### Added

- First release, split out of OneConfig

## [2.1.0] - 2026-10-30

## [1.0.6] - 2026-10-09

## [1.0.5] - 2026-09-29

## [1.0.4] - 2026-09-05

## [1.0.3] - 2026-09-02

## [1.0.2] - 2026-07-04

### Changed

- The Compose libraries are bundled as nested jars instead of being shaded in

## [1.0.1] - 2026-06-06

### Changed

- Updated the Compose libraries
