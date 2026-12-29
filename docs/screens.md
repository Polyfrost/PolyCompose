# Screens

Extend `ComposeScreen` and put your UI in `compose()`:

```kotlin
class SettingsScreen : ComposeScreen() {
    @Composable
    override fun compose() {
        val name = rememberTextFieldState()
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("Settings")
            TextField(name, label = { Text("Name") })
            Button(onClick = { McScreens.close() }) { Text("Done") }
        }
    }
}
```

[Getting started](getting-started.md#your-first-screen) has this screen with its imports.

Open it with `McScreens.display(SettingsScreen())`. You can call that from any thread, and it moves itself onto the render thread. `McScreens.display(screen, frames = 1)` waits a frame before opening it.

## Redrawing

By default a screen only redraws when its state changes, which keeps idle menus cheap. Pass `RenderMode.CONTINUOUS` if you draw something that changes every frame without Compose knowing about it:

```kotlin
class LiveScreen : ComposeScreen(RenderMode.CONTINUOUS)
```

Compose animations already ask for frames on their own, so most animated screens don't need it.

## Things you can override

- `decorate(content)` wraps everything in `compose()`. By default it calls your options' `Decorate`, so put a theme shared by all your screens in your `ComposeOptions` and override this only for one screen.
- `blurAlpha()` returns how strong the game's background blur is, from 0 to 1.
- `drawsPanorama()` decides whether the title screen panorama shows behind the screen when there's no world loaded.
- `densityScale()` scales the whole screen up or down on top of the game's GUI scale.
- `retainsScene` keeps the composition alive when the screen closes, so reopening it is instant and keeps its state. Call `disposeRetainedScene()` when you're done with it for good.
- `drawsControllerFocusRing` turns off the ring drawn around the focused element when a controller is in use, for screens that draw their own focus styling.
- `clearsFocusOnOutsideClick` decides whether clicking outside the focused element, such as a text field, takes its focus away. It's on by default and checked on every click.
- `onSceneRebuilding(failure)` runs when something your UI threw made the whole scene fail, right before it's built again. `failure.cause` is what was thrown, and `failure.duringInput` tells whether it happened while a click, scroll, key press or mouse move was handled. The error is already logged. A scene that keeps failing closes the screen instead. The `failure` parameter needs the next release. In 3.3.0 the method has no parameters.

## GUI scale

Screens and HUD layers follow the player's GUI scale. Compose sizes match the system's display scaling, but never get bigger than vanilla's GUI at the current scale. On a large window at Auto that limit is rarely reached; at low GUI scales it is what sets the size.

A UI that sizes itself to the window, for example by working out its own density from the window size, skips that limit. Cap your own fit with `LocalMaxDensity` to keep it. It is in the same units as `LocalDensity`, updates when the player changes the GUI scale while the screen is open, and is infinite outside Minecraft. Outside composition, `McWindow.maxDensity()` returns the same value.

```kotlin
val density = minOf(fitToWindow(), LocalMaxDensity.current)
CompositionLocalProvider(LocalDensity provides Density(density)) { content() }
```

## Controllers

If the player has Controlify installed, every `ComposeScreen` works with a controller and you don't have to write anything for it. The d-pad acts like the arrow keys, A clicks, B goes back, and text fields open Controlify's on-screen keyboard docked under your screen with a preview of the field. See [Controllers](controllers.md) for button actions and the rest.

## Stopping the screen from closing

`McScreens.preventReplacement` blocks other screens from replacing yours, for example while there are unsaved changes. Return `false` to block:

```kotlin
private val guard = McScreens.preventReplacement(this) { next -> !hasUnsavedChanges }
```

The guard removes itself once your screen is gone. Close the returned `AutoCloseable` to drop it sooner.

## Esc and back

Esc, or B on a controller, goes to the first of these that uses it:

1. The focused element, as a normal key event
2. The open `Dialog`, `Popup` or menu, then your back handlers and the pages of a `NavHost`. The newest one goes first
3. The newest `BackStack` entry
4. The screen, which closes

The second step needs the next release. In 3.3.0, Esc skips dialogs and back handlers and closes the whole screen.

```kotlin
val back = rememberNavigationEventState(NavigationEventInfo.None)
NavigationBackHandler(back, isBackEnabled = page != Page.Home) { page = Page.Home }
```

`NavigationBackHandler` is in `androidx.navigationevent.compose`. The older `BackHandler` from `androidx.compose.ui.backhandler` works too, but Compose has deprecated it.

A `Dialog` or `Popup` with no `onDismissRequest` doesn't use Esc, so it goes on to the next step.

`BackStack` is for popups you draw without Compose's `Popup`. `BackStack.register { closeDropdown() }` returns an `AutoCloseable`. Close it when the popup goes away.

HUD layers follow the first two steps while they take input. After that, a focused text field loses its focus. Without one, `BackStack` is next, and an Esc that nothing uses reaches the game.
