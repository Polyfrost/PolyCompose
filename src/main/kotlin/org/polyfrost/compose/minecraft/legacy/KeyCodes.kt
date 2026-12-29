package org.polyfrost.compose.minecraft.legacy

//? if = 1.8.9 {
/*import java.lang.reflect.Field
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Keyboard.KEYBOARD_SIZE
import org.lwjgl.input.Keyboard.KEY_ADD
import org.lwjgl.input.Keyboard.KEY_APPS
import org.lwjgl.input.Keyboard.KEY_BACK
import org.lwjgl.input.Keyboard.KEY_BACKSLASH
import org.lwjgl.input.Keyboard.KEY_CAPITAL
import org.lwjgl.input.Keyboard.KEY_CONVERT
import org.lwjgl.input.Keyboard.KEY_DECIMAL
import org.lwjgl.input.Keyboard.KEY_DIVIDE
import org.lwjgl.input.Keyboard.KEY_KANA
import org.lwjgl.input.Keyboard.KEY_LBRACKET
import org.lwjgl.input.Keyboard.KEY_LCONTROL
import org.lwjgl.input.Keyboard.KEY_LMENU
import org.lwjgl.input.Keyboard.KEY_LMETA
import org.lwjgl.input.Keyboard.KEY_MULTIPLY
import org.lwjgl.input.Keyboard.KEY_NEXT
import org.lwjgl.input.Keyboard.KEY_NOCONVERT
import org.lwjgl.input.Keyboard.KEY_NONE
import org.lwjgl.input.Keyboard.KEY_NUMLOCK
import org.lwjgl.input.Keyboard.KEY_NUMPAD0
import org.lwjgl.input.Keyboard.KEY_NUMPAD1
import org.lwjgl.input.Keyboard.KEY_NUMPAD2
import org.lwjgl.input.Keyboard.KEY_NUMPAD3
import org.lwjgl.input.Keyboard.KEY_NUMPAD4
import org.lwjgl.input.Keyboard.KEY_NUMPAD5
import org.lwjgl.input.Keyboard.KEY_NUMPAD6
import org.lwjgl.input.Keyboard.KEY_NUMPAD7
import org.lwjgl.input.Keyboard.KEY_NUMPAD8
import org.lwjgl.input.Keyboard.KEY_NUMPAD9
import org.lwjgl.input.Keyboard.KEY_NUMPADCOMMA
import org.lwjgl.input.Keyboard.KEY_NUMPADENTER
import org.lwjgl.input.Keyboard.KEY_NUMPADEQUALS
import org.lwjgl.input.Keyboard.KEY_PRINT_SCREEN
import org.lwjgl.input.Keyboard.KEY_PRIOR
import org.lwjgl.input.Keyboard.KEY_RBRACKET
import org.lwjgl.input.Keyboard.KEY_RCONTROL
import org.lwjgl.input.Keyboard.KEY_RMENU
import org.lwjgl.input.Keyboard.KEY_RMETA
import org.lwjgl.input.Keyboard.KEY_SCROLL
import org.lwjgl.input.Keyboard.KEY_SUBTRACT
import org.lwjgl.input.Keyboard.KEY_WORLD_1
import org.lwjgl.input.Keyboard.KEY_YEN
import org.lwjgl.sdl.SDLScancode
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_APPLICATION
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_BACKSPACE
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_CAPSLOCK
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_COUNT
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_INTERNATIONAL2
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_INTERNATIONAL3
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_INTERNATIONAL4
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_INTERNATIONAL5
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_0
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_1
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_2
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_3
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_4
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_5
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_6
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_7
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_8
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_9
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_COMMA
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_DECIMAL
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_DIVIDE
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_ENTER
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_EQUALS
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_MINUS
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_MULTIPLY
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_PERIOD
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_PLUS
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LALT
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LCTRL
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LEFTBRACKET
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LGUI
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_MENU
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_MODE
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_NONUSBACKSLASH
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_NONUSHASH
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_NUMLOCKCLEAR
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_PAGEDOWN
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_PAGEUP
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_PRINTSCREEN
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_RALT
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_RCTRL
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_RGUI
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_RIGHTBRACKET
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_SCROLLLOCK
import org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_UNKNOWN

internal object KeyCodes {
    private const val UNMAPPED = -1
    private val SDL_TO_LWJGL = createMappings()
    private val LWJGL_TO_SDL = createReverseMappings()

    @JvmStatic
    fun toLegacy(keyCode: Int): Int {
        val translated = translate(keyCode)
        return if (translated == UNMAPPED) KEY_NONE else translated
    }

    @JvmStatic
    fun toLegacy(key: InputConstants.Key): Int {
        if (InputConstants.UNKNOWN == key) return KEY_NONE
        if (key.type == InputConstants.Type.MOUSE) {
            val button = mouseToLegacy(key.value)
            return if (button < 0) KEY_NONE else button - 100
        }
        return toLegacy(key.value)
    }

    @JvmStatic
    fun fromLegacy(keyCode: Int): InputConstants.Key {
        if (keyCode == KEY_NONE) return InputConstants.UNKNOWN
        if (keyCode < 0) {
            val button = mouseFromLegacy(keyCode + 100)
            return if (button == 0) InputConstants.UNKNOWN else InputConstants.Type.MOUSE.getOrCreate(button)
        }
        if (keyCode >= LWJGL_TO_SDL.size) return InputConstants.UNKNOWN
        val scancode = LWJGL_TO_SDL[keyCode]
        return if (scancode == SDL_SCANCODE_UNKNOWN) InputConstants.UNKNOWN else InputConstants.Type.KEYBOARD.getOrCreate(scancode)
    }

    @JvmStatic
    fun mouseToLegacy(button: Int): Int = when (button) {
        InputConstants.MOUSE_BUTTON_LEFT -> 0
        InputConstants.MOUSE_BUTTON_RIGHT -> 1
        InputConstants.MOUSE_BUTTON_MIDDLE -> 2
        else -> if (button >= 4) button - 1 else -1
    }

    @JvmStatic
    fun mouseFromLegacy(button: Int): Int = when (button) {
        0 -> InputConstants.MOUSE_BUTTON_LEFT
        1 -> InputConstants.MOUSE_BUTTON_RIGHT
        2 -> InputConstants.MOUSE_BUTTON_MIDDLE
        else -> if (button >= 3) button + 1 else 0
    }

    private fun translate(scancode: Int): Int = if (scancode >= 0 && scancode < SDL_TO_LWJGL.size) SDL_TO_LWJGL[scancode] else UNMAPPED

    private fun createMappings(): IntArray {
        val mappings = IntArray(SDL_SCANCODE_COUNT)
        mappings.fill(UNMAPPED)

        mapMatchingNames(mappings)

        mappings[SDL_SCANCODE_UNKNOWN] = KEY_NONE
        mappings[SDL_SCANCODE_LEFTBRACKET] = KEY_LBRACKET
        mappings[SDL_SCANCODE_RIGHTBRACKET] = KEY_RBRACKET
        mappings[SDL_SCANCODE_BACKSPACE] = KEY_BACK
        mappings[SDL_SCANCODE_PAGEUP] = KEY_PRIOR
        mappings[SDL_SCANCODE_PAGEDOWN] = KEY_NEXT
        mappings[SDL_SCANCODE_CAPSLOCK] = KEY_CAPITAL
        mappings[SDL_SCANCODE_SCROLLLOCK] = KEY_SCROLL
        mappings[SDL_SCANCODE_NUMLOCKCLEAR] = KEY_NUMLOCK
        mappings[SDL_SCANCODE_PRINTSCREEN] = KEY_PRINT_SCREEN

        mappings[SDL_SCANCODE_KP_0] = KEY_NUMPAD0
        mappings[SDL_SCANCODE_KP_1] = KEY_NUMPAD1
        mappings[SDL_SCANCODE_KP_2] = KEY_NUMPAD2
        mappings[SDL_SCANCODE_KP_3] = KEY_NUMPAD3
        mappings[SDL_SCANCODE_KP_4] = KEY_NUMPAD4
        mappings[SDL_SCANCODE_KP_5] = KEY_NUMPAD5
        mappings[SDL_SCANCODE_KP_6] = KEY_NUMPAD6
        mappings[SDL_SCANCODE_KP_7] = KEY_NUMPAD7
        mappings[SDL_SCANCODE_KP_8] = KEY_NUMPAD8
        mappings[SDL_SCANCODE_KP_9] = KEY_NUMPAD9
        mappings[SDL_SCANCODE_KP_PERIOD] = KEY_DECIMAL
        mappings[SDL_SCANCODE_KP_DECIMAL] = KEY_DECIMAL
        mappings[SDL_SCANCODE_KP_DIVIDE] = KEY_DIVIDE
        mappings[SDL_SCANCODE_KP_MULTIPLY] = KEY_MULTIPLY
        mappings[SDL_SCANCODE_KP_MINUS] = KEY_SUBTRACT
        mappings[SDL_SCANCODE_KP_PLUS] = KEY_ADD
        mappings[SDL_SCANCODE_KP_ENTER] = KEY_NUMPADENTER
        mappings[SDL_SCANCODE_KP_EQUALS] = KEY_NUMPADEQUALS
        mappings[SDL_SCANCODE_KP_COMMA] = KEY_NUMPADCOMMA

        mappings[SDL_SCANCODE_LCTRL] = KEY_LCONTROL
        mappings[SDL_SCANCODE_LALT] = KEY_LMENU
        mappings[SDL_SCANCODE_LGUI] = KEY_LMETA
        mappings[SDL_SCANCODE_RCTRL] = KEY_RCONTROL
        mappings[SDL_SCANCODE_RALT] = KEY_RMENU
        mappings[SDL_SCANCODE_MODE] = KEY_RMENU
        mappings[SDL_SCANCODE_RGUI] = KEY_RMETA
        mappings[SDL_SCANCODE_APPLICATION] = KEY_APPS
        mappings[SDL_SCANCODE_MENU] = KEY_APPS

        mappings[SDL_SCANCODE_NONUSBACKSLASH] = KEY_WORLD_1
        mappings[SDL_SCANCODE_NONUSHASH] = KEY_BACKSLASH
        mappings[SDL_SCANCODE_INTERNATIONAL2] = KEY_KANA
        mappings[SDL_SCANCODE_INTERNATIONAL3] = KEY_YEN
        mappings[SDL_SCANCODE_INTERNATIONAL4] = KEY_CONVERT
        mappings[SDL_SCANCODE_INTERNATIONAL5] = KEY_NOCONVERT

        return mappings
    }

    private fun mapMatchingNames(mappings: IntArray) {
        val scancodes = HashMap<String, Field>()
        for (field in SDLScancode::class.java.fields) {
            if (field.name.startsWith("SDL_SCANCODE_") && field.type == Int::class.javaPrimitiveType) {
                scancodes[field.name.substring("SDL_SCANCODE_".length)] = field
            }
        }

        for (lwjglKey in Keyboard::class.java.fields) {
            if (!lwjglKey.name.startsWith("KEY_") || lwjglKey.type != Int::class.javaPrimitiveType) continue
            val sdlScancode = scancodes[lwjglKey.name.substring(4)] ?: continue

            try {
                mappings[sdlScancode.getInt(null)] = lwjglKey.getInt(null)
            } catch (exception: IllegalAccessException) {
                throw ExceptionInInitializerError(exception)
            }
        }
    }

    private fun createReverseMappings(): IntArray {
        val mappings = IntArray(KEYBOARD_SIZE)
        for (scancode in 1 until SDL_TO_LWJGL.size) {
            val lwjglKey = SDL_TO_LWJGL[scancode]
            if (lwjglKey > KEY_NONE && lwjglKey < mappings.size && mappings[lwjglKey] == SDL_SCANCODE_UNKNOWN) {
                mappings[lwjglKey] = scancode
            }
        }
        return mappings
    }
}
*///?}
