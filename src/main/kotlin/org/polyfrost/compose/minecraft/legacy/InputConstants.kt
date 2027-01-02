package org.polyfrost.compose.minecraft.legacy

//? if = 1.8.9 {
/*import java.util.Objects
import java.util.OptionalInt
import org.lwjgl.sdl.SDLKeyboard

private val KEYS_BY_NAME = HashMap<String, InputConstants.Key>()

// open with a public constructor, like the vanilla class it stands in for
open class InputConstants {
    class Key internal constructor(val name: String, val type: Type, val value: Int) {
        init {
            KEYS_BY_NAME[name] = this
        }

        val numericKeyValue: OptionalInt
            get() = when (value) {
                30, 89 -> OptionalInt.of(1)
                31, 90 -> OptionalInt.of(2)
                32, 91 -> OptionalInt.of(3)
                33, 92 -> OptionalInt.of(4)
                34, 93 -> OptionalInt.of(5)
                35, 94 -> OptionalInt.of(6)
                36, 95 -> OptionalInt.of(7)
                37, 96 -> OptionalInt.of(8)
                38, 97 -> OptionalInt.of(9)
                39, 98 -> OptionalInt.of(0)
                else -> OptionalInt.empty()
            }

        override fun equals(other: Any?): Boolean = this === other || (other is Key && value == other.value && type == other.type)

        override fun hashCode(): Int = Objects.hash(type, value)

        override fun toString(): String = name
    }

    enum class Type(internal val defaultPrefix: String) {
        KEYBOARD("key.keyboard"),
        MOUSE("key.mouse"),
        ;

        private val map = HashMap<Int, Key>()

        fun getOrCreate(value: Int): Key = map.getOrPut(value) { Key("$defaultPrefix.$value", this, value) }

        private fun addKey(name: String, value: Int) {
            map[value] = Key(name, this, value)
        }

        private companion object {
            init {
                KEYBOARD.addKey("key.keyboard.unknown", 0)
                MOUSE.addKey("key.mouse.left", 1)
                MOUSE.addKey("key.mouse.right", 3)
                MOUSE.addKey("key.mouse.middle", 2)
                MOUSE.addKey("key.mouse.4", 4)
                MOUSE.addKey("key.mouse.5", 5)
                MOUSE.addKey("key.mouse.6", 6)
                MOUSE.addKey("key.mouse.7", 7)
                MOUSE.addKey("key.mouse.8", 8)
                KEYBOARD.addKey("key.keyboard.a", 4)
                KEYBOARD.addKey("key.keyboard.b", 5)
                KEYBOARD.addKey("key.keyboard.c", 6)
                KEYBOARD.addKey("key.keyboard.d", 7)
                KEYBOARD.addKey("key.keyboard.e", 8)
                KEYBOARD.addKey("key.keyboard.f", 9)
                KEYBOARD.addKey("key.keyboard.g", 10)
                KEYBOARD.addKey("key.keyboard.h", 11)
                KEYBOARD.addKey("key.keyboard.i", 12)
                KEYBOARD.addKey("key.keyboard.j", 13)
                KEYBOARD.addKey("key.keyboard.k", 14)
                KEYBOARD.addKey("key.keyboard.l", 15)
                KEYBOARD.addKey("key.keyboard.m", 16)
                KEYBOARD.addKey("key.keyboard.n", 17)
                KEYBOARD.addKey("key.keyboard.o", 18)
                KEYBOARD.addKey("key.keyboard.p", 19)
                KEYBOARD.addKey("key.keyboard.q", 20)
                KEYBOARD.addKey("key.keyboard.r", 21)
                KEYBOARD.addKey("key.keyboard.s", 22)
                KEYBOARD.addKey("key.keyboard.t", 23)
                KEYBOARD.addKey("key.keyboard.u", 24)
                KEYBOARD.addKey("key.keyboard.v", 25)
                KEYBOARD.addKey("key.keyboard.w", 26)
                KEYBOARD.addKey("key.keyboard.x", 27)
                KEYBOARD.addKey("key.keyboard.y", 28)
                KEYBOARD.addKey("key.keyboard.z", 29)
                KEYBOARD.addKey("key.keyboard.1", 30)
                KEYBOARD.addKey("key.keyboard.2", 31)
                KEYBOARD.addKey("key.keyboard.3", 32)
                KEYBOARD.addKey("key.keyboard.4", 33)
                KEYBOARD.addKey("key.keyboard.5", 34)
                KEYBOARD.addKey("key.keyboard.6", 35)
                KEYBOARD.addKey("key.keyboard.7", 36)
                KEYBOARD.addKey("key.keyboard.8", 37)
                KEYBOARD.addKey("key.keyboard.9", 38)
                KEYBOARD.addKey("key.keyboard.0", 39)
                KEYBOARD.addKey("key.keyboard.enter", 40)
                KEYBOARD.addKey("key.keyboard.escape", 41)
                KEYBOARD.addKey("key.keyboard.backspace", 42)
                KEYBOARD.addKey("key.keyboard.tab", 43)
                KEYBOARD.addKey("key.keyboard.space", 44)
                KEYBOARD.addKey("key.keyboard.minus", 45)
                KEYBOARD.addKey("key.keyboard.equal", 46)
                KEYBOARD.addKey("key.keyboard.left.bracket", 47)
                KEYBOARD.addKey("key.keyboard.right.bracket", 48)
                KEYBOARD.addKey("key.keyboard.backslash", 49)
                KEYBOARD.addKey("key.keyboard.world.2", 50)
                KEYBOARD.addKey("key.keyboard.semicolon", 51)
                KEYBOARD.addKey("key.keyboard.apostrophe", 52)
                KEYBOARD.addKey("key.keyboard.grave.accent", 53)
                KEYBOARD.addKey("key.keyboard.comma", 54)
                KEYBOARD.addKey("key.keyboard.period", 55)
                KEYBOARD.addKey("key.keyboard.slash", 56)
                KEYBOARD.addKey("key.keyboard.caps.lock", 57)
                KEYBOARD.addKey("key.keyboard.f1", 58)
                KEYBOARD.addKey("key.keyboard.f2", 59)
                KEYBOARD.addKey("key.keyboard.f3", 60)
                KEYBOARD.addKey("key.keyboard.f4", 61)
                KEYBOARD.addKey("key.keyboard.f5", 62)
                KEYBOARD.addKey("key.keyboard.f6", 63)
                KEYBOARD.addKey("key.keyboard.f7", 64)
                KEYBOARD.addKey("key.keyboard.f8", 65)
                KEYBOARD.addKey("key.keyboard.f9", 66)
                KEYBOARD.addKey("key.keyboard.f10", 67)
                KEYBOARD.addKey("key.keyboard.f11", 68)
                KEYBOARD.addKey("key.keyboard.f12", 69)
                KEYBOARD.addKey("key.keyboard.print.screen", 70)
                KEYBOARD.addKey("key.keyboard.scroll.lock", 71)
                KEYBOARD.addKey("key.keyboard.pause", 72)
                KEYBOARD.addKey("key.keyboard.insert", 73)
                KEYBOARD.addKey("key.keyboard.home", 74)
                KEYBOARD.addKey("key.keyboard.page.up", 75)
                KEYBOARD.addKey("key.keyboard.delete", 76)
                KEYBOARD.addKey("key.keyboard.end", 77)
                KEYBOARD.addKey("key.keyboard.page.down", 78)
                KEYBOARD.addKey("key.keyboard.right", 79)
                KEYBOARD.addKey("key.keyboard.left", 80)
                KEYBOARD.addKey("key.keyboard.down", 81)
                KEYBOARD.addKey("key.keyboard.up", 82)
                KEYBOARD.addKey("key.keyboard.num.lock", 83)
                KEYBOARD.addKey("key.keyboard.keypad.divide", 84)
                KEYBOARD.addKey("key.keyboard.keypad.multiply", 85)
                KEYBOARD.addKey("key.keyboard.keypad.subtract", 86)
                KEYBOARD.addKey("key.keyboard.keypad.add", 87)
                KEYBOARD.addKey("key.keyboard.keypad.enter", 88)
                KEYBOARD.addKey("key.keyboard.keypad.1", 89)
                KEYBOARD.addKey("key.keyboard.keypad.2", 90)
                KEYBOARD.addKey("key.keyboard.keypad.3", 91)
                KEYBOARD.addKey("key.keyboard.keypad.4", 92)
                KEYBOARD.addKey("key.keyboard.keypad.5", 93)
                KEYBOARD.addKey("key.keyboard.keypad.6", 94)
                KEYBOARD.addKey("key.keyboard.keypad.7", 95)
                KEYBOARD.addKey("key.keyboard.keypad.8", 96)
                KEYBOARD.addKey("key.keyboard.keypad.9", 97)
                KEYBOARD.addKey("key.keyboard.keypad.0", 98)
                KEYBOARD.addKey("key.keyboard.keypad.period", 99)
                KEYBOARD.addKey("key.keyboard.world.1", 100)
                KEYBOARD.addKey("key.keyboard.application", 101)
                KEYBOARD.addKey("key.keyboard.power", 102)
                KEYBOARD.addKey("key.keyboard.keypad.equal", 103)
                KEYBOARD.addKey("key.keyboard.f13", 104)
                KEYBOARD.addKey("key.keyboard.f14", 105)
                KEYBOARD.addKey("key.keyboard.f15", 106)
                KEYBOARD.addKey("key.keyboard.f16", 107)
                KEYBOARD.addKey("key.keyboard.f17", 108)
                KEYBOARD.addKey("key.keyboard.f18", 109)
                KEYBOARD.addKey("key.keyboard.f19", 110)
                KEYBOARD.addKey("key.keyboard.f20", 111)
                KEYBOARD.addKey("key.keyboard.f21", 112)
                KEYBOARD.addKey("key.keyboard.f22", 113)
                KEYBOARD.addKey("key.keyboard.f23", 114)
                KEYBOARD.addKey("key.keyboard.f24", 115)
                KEYBOARD.addKey("key.keyboard.execute", 116)
                KEYBOARD.addKey("key.keyboard.help", 117)
                KEYBOARD.addKey("key.keyboard.menu", 118)
                KEYBOARD.addKey("key.keyboard.select", 119)
                KEYBOARD.addKey("key.keyboard.stop", 120)
                KEYBOARD.addKey("key.keyboard.again", 121)
                KEYBOARD.addKey("key.keyboard.undo", 122)
                KEYBOARD.addKey("key.keyboard.cut", 123)
                KEYBOARD.addKey("key.keyboard.copy", 124)
                KEYBOARD.addKey("key.keyboard.paste", 125)
                KEYBOARD.addKey("key.keyboard.find", 126)
                KEYBOARD.addKey("key.keyboard.mute", 127)
                KEYBOARD.addKey("key.keyboard.volume.up", 128)
                KEYBOARD.addKey("key.keyboard.volume.down", 129)
                KEYBOARD.addKey("key.keyboard.keypad.comma", 133)
                KEYBOARD.addKey("key.keyboard.keypad.equals.as400", 134)
                KEYBOARD.addKey("key.keyboard.international1", 135)
                KEYBOARD.addKey("key.keyboard.international2", 136)
                KEYBOARD.addKey("key.keyboard.international3", 137)
                KEYBOARD.addKey("key.keyboard.international4", 138)
                KEYBOARD.addKey("key.keyboard.international5", 139)
                KEYBOARD.addKey("key.keyboard.international6", 140)
                KEYBOARD.addKey("key.keyboard.international7", 141)
                KEYBOARD.addKey("key.keyboard.international8", 142)
                KEYBOARD.addKey("key.keyboard.international9", 143)
                KEYBOARD.addKey("key.keyboard.lang1", 144)
                KEYBOARD.addKey("key.keyboard.lang2", 145)
                KEYBOARD.addKey("key.keyboard.lang3", 146)
                KEYBOARD.addKey("key.keyboard.lang4", 147)
                KEYBOARD.addKey("key.keyboard.lang5", 148)
                KEYBOARD.addKey("key.keyboard.lang6", 149)
                KEYBOARD.addKey("key.keyboard.lang7", 150)
                KEYBOARD.addKey("key.keyboard.lang8", 151)
                KEYBOARD.addKey("key.keyboard.lang9", 152)
                KEYBOARD.addKey("key.keyboard.alternate.erase", 153)
                KEYBOARD.addKey("key.keyboard.sys.req", 154)
                KEYBOARD.addKey("key.keyboard.cancel", 155)
                KEYBOARD.addKey("key.keyboard.clear", 156)
                KEYBOARD.addKey("key.keyboard.prior", 157)
                KEYBOARD.addKey("key.keyboard.enter2", 158)
                KEYBOARD.addKey("key.keyboard.separator", 159)
                KEYBOARD.addKey("key.keyboard.out", 160)
                KEYBOARD.addKey("key.keyboard.oper", 161)
                KEYBOARD.addKey("key.keyboard.clear.again", 162)
                KEYBOARD.addKey("key.keyboard.crsel", 163)
                KEYBOARD.addKey("key.keyboard.exsel", 164)
                KEYBOARD.addKey("key.keyboard.keypad.00", 176)
                KEYBOARD.addKey("key.keyboard.keypad.000", 177)
                KEYBOARD.addKey("key.keyboard.thousands.separator", 178)
                KEYBOARD.addKey("key.keyboard.decimal.separator", 179)
                KEYBOARD.addKey("key.keyboard.currency.unit", 180)
                KEYBOARD.addKey("key.keyboard.currency.subunit", 181)
                KEYBOARD.addKey("key.keyboard.keypad.left.parenthesis", 182)
                KEYBOARD.addKey("key.keyboard.keypad.right.parenthesis", 183)
                KEYBOARD.addKey("key.keyboard.keypad.left.brace", 184)
                KEYBOARD.addKey("key.keyboard.keypad.right.brace", 185)
                KEYBOARD.addKey("key.keyboard.keypad.tab", 186)
                KEYBOARD.addKey("key.keyboard.keypad.backspace", 187)
                KEYBOARD.addKey("key.keyboard.keypad.a", 188)
                KEYBOARD.addKey("key.keyboard.keypad.b", 189)
                KEYBOARD.addKey("key.keyboard.keypad.c", 190)
                KEYBOARD.addKey("key.keyboard.keypad.d", 191)
                KEYBOARD.addKey("key.keyboard.keypad.e", 192)
                KEYBOARD.addKey("key.keyboard.keypad.f", 193)
                KEYBOARD.addKey("key.keyboard.keypad.xor", 194)
                KEYBOARD.addKey("key.keyboard.keypad.power", 195)
                KEYBOARD.addKey("key.keyboard.keypad.percent", 196)
                KEYBOARD.addKey("key.keyboard.keypad.less", 197)
                KEYBOARD.addKey("key.keyboard.keypad.greater", 198)
                KEYBOARD.addKey("key.keyboard.keypad.ampersand", 199)
                KEYBOARD.addKey("key.keyboard.keypad.double.ampersand", 200)
                KEYBOARD.addKey("key.keyboard.keypad.vertical.bar", 201)
                KEYBOARD.addKey("key.keyboard.keypad.double.vertical.bar", 202)
                KEYBOARD.addKey("key.keyboard.keypad.colon", 203)
                KEYBOARD.addKey("key.keyboard.keypad.hash", 204)
                KEYBOARD.addKey("key.keyboard.keypad.space", 205)
                KEYBOARD.addKey("key.keyboard.keypad.at", 206)
                KEYBOARD.addKey("key.keyboard.keypad.exclamation", 207)
                KEYBOARD.addKey("key.keyboard.keypad.memory.store", 208)
                KEYBOARD.addKey("key.keyboard.keypad.memory.recall", 209)
                KEYBOARD.addKey("key.keyboard.keypad.memory.clear", 210)
                KEYBOARD.addKey("key.keyboard.keypad.memory.add", 211)
                KEYBOARD.addKey("key.keyboard.keypad.memory.subtract", 212)
                KEYBOARD.addKey("key.keyboard.keypad.memory.multiply", 213)
                KEYBOARD.addKey("key.keyboard.keypad.memory.divide", 214)
                KEYBOARD.addKey("key.keyboard.keypad.plus.minus", 215)
                KEYBOARD.addKey("key.keyboard.keypad.clear", 216)
                KEYBOARD.addKey("key.keyboard.keypad.clear.entry", 217)
                KEYBOARD.addKey("key.keyboard.keypad.binary", 218)
                KEYBOARD.addKey("key.keyboard.keypad.octal", 219)
                KEYBOARD.addKey("key.keyboard.keypad.decimal", 220)
                KEYBOARD.addKey("key.keyboard.keypad.hexadecimal", 221)
                KEYBOARD.addKey("key.keyboard.left.control", 224)
                KEYBOARD.addKey("key.keyboard.left.shift", 225)
                KEYBOARD.addKey("key.keyboard.left.alt", 226)
                KEYBOARD.addKey("key.keyboard.left.win", 227)
                KEYBOARD.addKey("key.keyboard.right.control", 228)
                KEYBOARD.addKey("key.keyboard.right.shift", 229)
                KEYBOARD.addKey("key.keyboard.right.alt", 230)
                KEYBOARD.addKey("key.keyboard.right.win", 231)
                KEYBOARD.addKey("key.keyboard.mode", 257)
                KEYBOARD.addKey("key.keyboard.sleep", 258)
                KEYBOARD.addKey("key.keyboard.wake", 259)
                KEYBOARD.addKey("key.keyboard.channel.up", 260)
                KEYBOARD.addKey("key.keyboard.channel.down", 261)
                KEYBOARD.addKey("key.keyboard.media.play", 262)
                KEYBOARD.addKey("key.keyboard.media.pause", 263)
                KEYBOARD.addKey("key.keyboard.media.record", 264)
                KEYBOARD.addKey("key.keyboard.media.fast.forward", 265)
                KEYBOARD.addKey("key.keyboard.media.rewind", 266)
                KEYBOARD.addKey("key.keyboard.media.next.track", 267)
                KEYBOARD.addKey("key.keyboard.media.previous.track", 268)
                KEYBOARD.addKey("key.keyboard.media.stop", 269)
                KEYBOARD.addKey("key.keyboard.media.eject", 270)
                KEYBOARD.addKey("key.keyboard.media.play.pause", 271)
                KEYBOARD.addKey("key.keyboard.media.select", 272)
                KEYBOARD.addKey("key.keyboard.ac.new", 273)
                KEYBOARD.addKey("key.keyboard.ac.open", 274)
                KEYBOARD.addKey("key.keyboard.ac.close", 275)
                KEYBOARD.addKey("key.keyboard.ac.exit", 276)
                KEYBOARD.addKey("key.keyboard.ac.save", 277)
                KEYBOARD.addKey("key.keyboard.ac.print", 278)
                KEYBOARD.addKey("key.keyboard.ac.properties", 279)
                KEYBOARD.addKey("key.keyboard.ac.search", 280)
                KEYBOARD.addKey("key.keyboard.ac.home", 281)
                KEYBOARD.addKey("key.keyboard.ac.back", 282)
                KEYBOARD.addKey("key.keyboard.ac.forward", 283)
                KEYBOARD.addKey("key.keyboard.ac.stop", 284)
                KEYBOARD.addKey("key.keyboard.ac.refresh", 285)
                KEYBOARD.addKey("key.keyboard.ac.bookmarks", 286)
                KEYBOARD.addKey("key.keyboard.soft.left", 287)
                KEYBOARD.addKey("key.keyboard.soft.right", 288)
                KEYBOARD.addKey("key.keyboard.call", 289)
                KEYBOARD.addKey("key.keyboard.end.call", 290)
            }
        }
    }

    @Retention(AnnotationRetention.BINARY)
    @Target(AnnotationTarget.TYPE)
    annotation class Value

    companion object {
        const val KEY_0 = 39
        const val KEY_1 = 30
        const val KEY_2 = 31
        const val KEY_3 = 32
        const val KEY_4 = 33
        const val KEY_5 = 34
        const val KEY_6 = 35
        const val KEY_7 = 36
        const val KEY_8 = 37
        const val KEY_9 = 38
        const val KEY_A = 4
        const val KEY_B = 5
        const val KEY_C = 6
        const val KEY_D = 7
        const val KEY_E = 8
        const val KEY_F = 9
        const val KEY_G = 10
        const val KEY_H = 11
        const val KEY_I = 12
        const val KEY_J = 13
        const val KEY_K = 14
        const val KEY_L = 15
        const val KEY_M = 16
        const val KEY_N = 17
        const val KEY_O = 18
        const val KEY_P = 19
        const val KEY_Q = 20
        const val KEY_R = 21
        const val KEY_S = 22
        const val KEY_T = 23
        const val KEY_U = 24
        const val KEY_V = 25
        const val KEY_W = 26
        const val KEY_X = 27
        const val KEY_Y = 28
        const val KEY_Z = 29
        const val KEY_F1 = 58
        const val KEY_F2 = 59
        const val KEY_F3 = 60
        const val KEY_F4 = 61
        const val KEY_F5 = 62
        const val KEY_F6 = 63
        const val KEY_F7 = 64
        const val KEY_F8 = 65
        const val KEY_F9 = 66
        const val KEY_F10 = 67
        const val KEY_F11 = 68
        const val KEY_F12 = 69
        const val KEY_F13 = 104
        const val KEY_F14 = 105
        const val KEY_F15 = 106
        const val KEY_F16 = 107
        const val KEY_F17 = 108
        const val KEY_F18 = 109
        const val KEY_F19 = 110
        const val KEY_F20 = 111
        const val KEY_F21 = 112
        const val KEY_F22 = 113
        const val KEY_F23 = 114
        const val KEY_F24 = 115
        const val KEY_NUMLOCK = 83
        const val KEY_NUMPAD0 = 98
        const val KEY_NUMPAD1 = 89
        const val KEY_NUMPAD2 = 90
        const val KEY_NUMPAD3 = 91
        const val KEY_NUMPAD4 = 92
        const val KEY_NUMPAD5 = 93
        const val KEY_NUMPAD6 = 94
        const val KEY_NUMPAD7 = 95
        const val KEY_NUMPAD8 = 96
        const val KEY_NUMPAD9 = 97
        const val KEY_NUMPADCOMMA = 220
        const val KEY_NUMPADENTER = 88
        const val KEY_NUMPADEQUALS = 103
        const val KEY_DOWN = 81
        const val KEY_LEFT = 80
        const val KEY_RIGHT = 79
        const val KEY_UP = 82
        const val KEY_ADD = 87
        const val KEY_APOSTROPHE = 52
        const val KEY_BACKSLASH = 49
        const val KEY_COMMA = 54
        const val KEY_EQUALS = 46
        const val KEY_GRAVE = 53
        const val KEY_LBRACKET = 47
        const val KEY_MINUS = 45
        const val KEY_MULTIPLY = 85
        const val KEY_PERIOD = 55
        const val KEY_RBRACKET = 48
        const val KEY_SEMICOLON = 51
        const val KEY_SLASH = 56
        const val KEY_SPACE = 44
        const val KEY_TAB = 43
        const val KEY_LALT = 226
        const val KEY_LCONTROL = 224
        const val KEY_LSHIFT = 225
        const val KEY_LGUI = 227
        const val KEY_RALT = 230
        const val KEY_RCONTROL = 228
        const val KEY_RSHIFT = 229
        const val KEY_RGUI = 231
        const val KEY_RETURN = 40
        const val KEY_ESCAPE = 41
        const val KEY_BACKSPACE = 42
        const val KEY_DELETE = 76
        const val KEY_END = 77
        const val KEY_HOME = 74
        const val KEY_INSERT = 73
        const val KEY_PAGEDOWN = 78
        const val KEY_PAGEUP = 75
        const val KEY_CAPSLOCK = 57
        const val KEY_PAUSE = 72
        const val KEY_SCROLLLOCK = 71
        const val KEY_PRINTSCREEN = 70
        const val PRESS = 1
        const val RELEASE = 0
        const val REPEAT = -1
        const val MOUSE_BUTTON_LEFT = 1
        const val MOUSE_BUTTON_MIDDLE = 2
        const val MOUSE_BUTTON_RIGHT = 3
        const val MOUSE_BUTTON_4 = 4
        const val MOUSE_BUTTON_5 = 5
        const val MOUSE_BUTTON_6 = 6
        const val MOUSE_BUTTON_7 = 7
        const val MOUSE_BUTTON_8 = 8
        const val MOD_SHIFT = 3
        const val MOD_CONTROL = 192
        const val MOD_ALT = 768
        const val MOD_SUPER = 3072
        const val MOD_CAPS_LOCK = 8192
        const val MOD_NUM_LOCK = 4096
        const val KEYCODE_A = 97
        const val KEYCODE_B = 98
        const val KEYCODE_C = 99
        const val KEYCODE_E = 101
        const val KEYCODE_F = 102
        const val KEYCODE_L = 108
        const val KEYCODE_M = 109
        const val KEYCODE_O = 111
        const val KEYCODE_R = 114
        const val KEYCODE_U = 117
        const val KEYCODE_V = 118
        const val KEYCODE_W = 119
        const val KEYCODE_X = 120
        const val KEYCODE_Y = 121
        const val KEYCODE_Z = 122
        const val KEYCODE_RETURN = 13
        const val KEYCODE_NUMPADENTER = 1073741912
        const val KEYCODE_PAGEUP = 1073741899
        const val KEYCODE_PAGEDOWN = 1073741902
        const val KEYCODE_BACKSPACE = 8
        const val KEYCODE_UP = 1073741906
        const val KEYCODE_DOWN = 1073741905
        const val KEYCODE_FORWARD = 1073741906
        const val KEYCODE_BACKWARD = 1073741905
        const val KEYCODE_LEFT = 1073741904
        const val KEYCODE_RIGHT = 1073741903
        const val KEYCODE_NUMPAD9 = 1073741921
        const val KEYCODE_NUMPAD3 = 1073741915
        const val KEYCODE_DELETE = 127
        const val KEYCODE_HOME = 1073741898
        const val KEYCODE_END = 1073741901
        const val KEYCODE_F5 = 1073741886
        const val KEYCODE_TAB = 9
        const val KEYCODE_LCONTROL = 1073742048
        const val KEYCODE_RCONTROL = 1073742052
        const val KEYCODE_SPACE = 32

        @JvmField
        val UNKNOWN: Key = Type.KEYBOARD.getOrCreate(0)

        @JvmStatic
        fun getKey(name: String): Key {
            KEYS_BY_NAME[name]?.let { return it }

            for (type in Type.entries) {
                if (name.startsWith(type.defaultPrefix)) {
                    return type.getOrCreate(name.substring(type.defaultPrefix.length + 1).toInt())
                }
            }

            throw IllegalArgumentException("Unknown key name: $name")
        }

        @JvmStatic
        fun isKeyDown(key: Int): Boolean {
            val keyboardState = SDLKeyboard.SDL_GetKeyboardState()
            return keyboardState != null && keyboardState[key].toInt() != 0
        }
    }
}
*///?}
