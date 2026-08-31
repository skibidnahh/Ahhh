package com.example.data.bluetooth

import android.bluetooth.BluetoothDevice
import java.util.Locale

data class BluetoothDeviceInfo(
    val name: String,
    val address: String,
    val rssi: Int = 0,
    val isBonded: Boolean = false,
    val isBle: Boolean = true,
    val device: BluetoothDevice? = null
)

object HidKeyCodes {
    // Modifier flags (Byte 0 of standard 8-byte HID report)
    const val MOD_NONE: Byte = 0x00
    const val MOD_LCTRL: Byte = 0x01
    const val MOD_LSHIFT: Byte = 0x02
    const val MOD_LALT: Byte = 0x04
    const val MOD_LGUI: Byte = 0x08 // Windows key / Command key
    const val MOD_RCTRL: Byte = 0x10
    const val MOD_RSHIFT: Byte = 0x20
    const val MOD_RALT: Byte = 0x40 // AltGr
    const val MOD_RGUI: Byte = 0x80.toByte()

    // Keycodes (Byte 2 of 8-byte HID report)
    const val KEY_NONE: Byte = 0x00

    // Letters A-Z (0x04 - 0x1D)
    const val KEY_A: Byte = 0x04
    const val KEY_B: Byte = 0x05
    const val KEY_C: Byte = 0x06
    const val KEY_D: Byte = 0x07
    const val KEY_E: Byte = 0x08
    const val KEY_F: Byte = 0x09
    const val KEY_G: Byte = 0x0A
    const val KEY_H: Byte = 0x0B
    const val KEY_I: Byte = 0x0C
    const val KEY_J: Byte = 0x0D
    const val KEY_K: Byte = 0x0E
    const val KEY_L: Byte = 0x0F
    const val KEY_M: Byte = 0x10
    const val KEY_N: Byte = 0x11
    const val KEY_O: Byte = 0x12
    const val KEY_P: Byte = 0x13
    const val KEY_Q: Byte = 0x14
    const val KEY_R: Byte = 0x15
    const val KEY_S: Byte = 0x16
    const val KEY_T: Byte = 0x17
    const val KEY_U: Byte = 0x18
    const val KEY_V: Byte = 0x19
    const val KEY_W: Byte = 0x1A
    const val KEY_X: Byte = 0x1B
    const val KEY_Y: Byte = 0x1C
    const val KEY_Z: Byte = 0x1D

    // Numbers 1-0 (0x1E - 0x27)
    const val KEY_1: Byte = 0x1E
    const val KEY_2: Byte = 0x1F
    const val KEY_3: Byte = 0x20
    const val KEY_4: Byte = 0x21
    const val KEY_5: Byte = 0x22
    const val KEY_6: Byte = 0x23
    const val KEY_7: Byte = 0x24
    const val KEY_8: Byte = 0x25
    const val KEY_9: Byte = 0x26
    const val KEY_0: Byte = 0x27

    // Standard Control & Editing keys
    const val KEY_ENTER: Byte = 0x28
    const val KEY_ESCAPE: Byte = 0x29
    const val KEY_BACKSPACE: Byte = 0x2A
    const val KEY_TAB: Byte = 0x2B
    const val KEY_SPACE: Byte = 0x2C
    const val KEY_MINUS: Byte = 0x2D // - and _
    const val KEY_EQUAL: Byte = 0x2E // = and +
    const val KEY_LEFT_BRACKET: Byte = 0x2F // [ and {
    const val KEY_RIGHT_BRACKET: Byte = 0x30 // ] and }
    const val KEY_BACKSLASH: Byte = 0x31 // \ and |
    const val KEY_SEMICOLON: Byte = 0x33 // ; and :
    const val KEY_APOSTROPHE: Byte = 0x34 // ' and "
    const val KEY_GRAVE: Byte = 0x35 // ` and ~
    const val KEY_COMMA: Byte = 0x36 // , and <
    const val KEY_PERIOD: Byte = 0x37 // . and >
    const val KEY_SLASH: Byte = 0x38 // / and ?
    const val KEY_CAPS_LOCK: Byte = 0x39

    // Function keys (F1 - F12)
    const val KEY_F1: Byte = 0x3A
    const val KEY_F2: Byte = 0x3B
    const val KEY_F3: Byte = 0x3C
    const val KEY_F4: Byte = 0x3D
    const val KEY_F5: Byte = 0x3E
    const val KEY_F6: Byte = 0x3F
    const val KEY_F7: Byte = 0x40
    const val KEY_F8: Byte = 0x41
    const val KEY_F9: Byte = 0x42
    const val KEY_F10: Byte = 0x43
    const val KEY_F11: Byte = 0x44
    const val KEY_F12: Byte = 0x45

    // Navigation & Editing
    const val KEY_PRINT_SCREEN: Byte = 0x46
    const val KEY_SCROLL_LOCK: Byte = 0x47
    const val KEY_PAUSE: Byte = 0x48
    const val KEY_INSERT: Byte = 0x49
    const val KEY_HOME: Byte = 0x4A
    const val KEY_PAGE_UP: Byte = 0x4B
    const val KEY_DELETE: Byte = 0x4C
    const val KEY_END: Byte = 0x4D
    const val KEY_PAGE_DOWN: Byte = 0x4E
    const val KEY_RIGHT_ARROW: Byte = 0x4F
    const val KEY_LEFT_ARROW: Byte = 0x50
    const val KEY_DOWN_ARROW: Byte = 0x51
    const val KEY_UP_ARROW: Byte = 0x52

    data class KeyMapping(val keyCode: Byte, val modifier: Byte = MOD_NONE)

    fun getKeyCodeForDigit(digit: Int): Byte {
        return when (digit) {
            1 -> KEY_1
            2 -> KEY_2
            3 -> KEY_3
            4 -> KEY_4
            5 -> KEY_5
            6 -> KEY_6
            7 -> KEY_7
            8 -> KEY_8
            9 -> KEY_9
            0 -> KEY_0
            else -> KEY_NONE
        }
    }

    /**
     * Map any ASCII character to HID KeyCode and Modifier (e.g. 'A' -> KEY_A + MOD_LSHIFT)
     */
    fun mapCharToHid(char: Char): KeyMapping {
        return when (char) {
            in 'a'..'z' -> KeyMapping((KEY_A + (char - 'a')).toByte(), MOD_NONE)
            in 'A'..'Z' -> KeyMapping((KEY_A + (char - 'A')).toByte(), MOD_LSHIFT)
            '1' -> KeyMapping(KEY_1, MOD_NONE)
            '2' -> KeyMapping(KEY_2, MOD_NONE)
            '3' -> KeyMapping(KEY_3, MOD_NONE)
            '4' -> KeyMapping(KEY_4, MOD_NONE)
            '5' -> KeyMapping(KEY_5, MOD_NONE)
            '6' -> KeyMapping(KEY_6, MOD_NONE)
            '7' -> KeyMapping(KEY_7, MOD_NONE)
            '8' -> KeyMapping(KEY_8, MOD_NONE)
            '9' -> KeyMapping(KEY_9, MOD_NONE)
            '0' -> KeyMapping(KEY_0, MOD_NONE)
            '!' -> KeyMapping(KEY_1, MOD_LSHIFT)
            '@' -> KeyMapping(KEY_2, MOD_LSHIFT)
            '#' -> KeyMapping(KEY_3, MOD_LSHIFT)
            '$' -> KeyMapping(KEY_4, MOD_LSHIFT)
            '%' -> KeyMapping(KEY_5, MOD_LSHIFT)
            '^' -> KeyMapping(KEY_6, MOD_LSHIFT)
            '&' -> KeyMapping(KEY_7, MOD_LSHIFT)
            '*' -> KeyMapping(KEY_8, MOD_LSHIFT)
            '(' -> KeyMapping(KEY_9, MOD_LSHIFT)
            ')' -> KeyMapping(KEY_0, MOD_LSHIFT)
            '\n', '\r' -> KeyMapping(KEY_ENTER, MOD_NONE)
            ' ' -> KeyMapping(KEY_SPACE, MOD_NONE)
            '\t' -> KeyMapping(KEY_TAB, MOD_NONE)
            '-' -> KeyMapping(KEY_MINUS, MOD_NONE)
            '_' -> KeyMapping(KEY_MINUS, MOD_LSHIFT)
            '=' -> KeyMapping(KEY_EQUAL, MOD_NONE)
            '+' -> KeyMapping(KEY_EQUAL, MOD_LSHIFT)
            '[' -> KeyMapping(KEY_LEFT_BRACKET, MOD_NONE)
            '{' -> KeyMapping(KEY_LEFT_BRACKET, MOD_LSHIFT)
            ']' -> KeyMapping(KEY_RIGHT_BRACKET, MOD_NONE)
            '}' -> KeyMapping(KEY_RIGHT_BRACKET, MOD_LSHIFT)
            '\\' -> KeyMapping(KEY_BACKSLASH, MOD_NONE)
            '|' -> KeyMapping(KEY_BACKSLASH, MOD_LSHIFT)
            ';' -> KeyMapping(KEY_SEMICOLON, MOD_NONE)
            ':' -> KeyMapping(KEY_SEMICOLON, MOD_LSHIFT)
            '\'' -> KeyMapping(KEY_APOSTROPHE, MOD_NONE)
            '"' -> KeyMapping(KEY_APOSTROPHE, MOD_LSHIFT)
            '`' -> KeyMapping(KEY_GRAVE, MOD_NONE)
            '~' -> KeyMapping(KEY_GRAVE, MOD_LSHIFT)
            ',' -> KeyMapping(KEY_COMMA, MOD_NONE)
            '<' -> KeyMapping(KEY_COMMA, MOD_LSHIFT)
            '.' -> KeyMapping(KEY_PERIOD, MOD_NONE)
            '>' -> KeyMapping(KEY_PERIOD, MOD_LSHIFT)
            '/' -> KeyMapping(KEY_SLASH, MOD_NONE)
            '?' -> KeyMapping(KEY_SLASH, MOD_LSHIFT)
            else -> KeyMapping(KEY_NONE, MOD_NONE)
        }
    }

    fun getKeyCodeForChar(char: Char): Byte {
        return mapCharToHid(char).keyCode
    }

    fun getKeyCodeName(keyCode: Byte, modifier: Byte = MOD_NONE): String {
        val modPrefix = buildString {
            if ((modifier.toInt() and MOD_LCTRL.toInt()) != 0 || (modifier.toInt() and MOD_RCTRL.toInt()) != 0) append("Ctrl+")
            if ((modifier.toInt() and MOD_LALT.toInt()) != 0 || (modifier.toInt() and MOD_RALT.toInt()) != 0) append("Alt+")
            if ((modifier.toInt() and MOD_LGUI.toInt()) != 0 || (modifier.toInt() and MOD_RGUI.toInt()) != 0) append("Win+")
            if ((modifier.toInt() and MOD_LSHIFT.toInt()) != 0 || (modifier.toInt() and MOD_RSHIFT.toInt()) != 0) append("Shift+")
        }

        val keyName = when (keyCode) {
            KEY_0 -> "0 (0x27)"
            KEY_1 -> "1 (0x1E)"
            KEY_2 -> "2 (0x1F)"
            KEY_3 -> "3 (0x20)"
            KEY_4 -> "4 (0x21)"
            KEY_5 -> "5 (0x22)"
            KEY_6 -> "6 (0x23)"
            KEY_7 -> "7 (0x24)"
            KEY_8 -> "8 (0x25)"
            KEY_9 -> "9 (0x26)"
            in KEY_A..KEY_Z -> "${('A' + (keyCode - KEY_A))} (0x%02X)".format(Locale.US, keyCode)
            KEY_ENTER -> "Enter (0x28)"
            KEY_BACKSPACE -> "Backspace (0x2A)"
            KEY_ESCAPE -> "Esc (0x29)"
            KEY_TAB -> "Tab (0x2B)"
            KEY_SPACE -> "Space (0x2C)"
            KEY_MINUS -> "- / _ (0x2D)"
            KEY_EQUAL -> "= / + (0x2E)"
            KEY_LEFT_BRACKET -> "[ / { (0x2F)"
            KEY_RIGHT_BRACKET -> "] / } (0x30)"
            KEY_BACKSLASH -> "\\ / | (0x31)"
            KEY_SEMICOLON -> "; / : (0x33)"
            KEY_APOSTROPHE -> "' / \" (0x34)"
            KEY_GRAVE -> "` / ~ (0x35)"
            KEY_COMMA -> ", / < (0x36)"
            KEY_PERIOD -> ". / > (0x37)"
            KEY_SLASH -> "/ / ? (0x38)"
            KEY_CAPS_LOCK -> "Caps Lock (0x39)"
            in KEY_F1..KEY_F12 -> "F${keyCode - KEY_F1 + 1} (0x%02X)".format(Locale.US, keyCode)
            KEY_UP_ARROW -> "↑ Up (0x52)"
            KEY_DOWN_ARROW -> "↓ Down (0x51)"
            KEY_LEFT_ARROW -> "← Left (0x50)"
            KEY_RIGHT_ARROW -> "→ Right (0x4F)"
            KEY_HOME -> "Home (0x4A)"
            KEY_END -> "End (0x4D)"
            KEY_PAGE_UP -> "PgUp (0x4B)"
            KEY_PAGE_DOWN -> "PgDn (0x4E)"
            KEY_INSERT -> "Insert (0x49)"
            KEY_DELETE -> "Delete (0x4C)"
            KEY_NONE -> "Release (0x00)"
            else -> "0x%02X".format(Locale.US, keyCode)
        }
        return modPrefix + keyName
    }

    fun createPressReport(keyCode: Byte, modifier: Byte = MOD_NONE): ByteArray {
        return byteArrayOf(
            modifier,
            0x00,
            keyCode,
            0x00,
            0x00,
            0x00,
            0x00,
            0x00
        )
    }

    fun createReleaseReport(): ByteArray {
        return byteArrayOf(
            0x00,
            0x00,
            0x00,
            0x00,
            0x00,
            0x00,
            0x00,
            0x00
        )
    }

    fun formatReportHex(report: ByteArray): String {
        return report.joinToString(" ") { "0x%02X".format(Locale.US, it) }
    }
}

sealed class ConnectionStatus {
    object Disconnected : ConnectionStatus()
    data class Scanning(val isBle: Boolean = true) : ConnectionStatus()
    data class Advertising(
        val deviceName: String = "BLE Keyboard",
        val serviceUuid: String = "0x1812 (HID)"
    ) : ConnectionStatus()
    data class Connecting(val deviceName: String = "") : ConnectionStatus()
    data class Connected(
        val deviceName: String,
        val address: String,
        val isBleHid: Boolean = true,
        val isHostServer: Boolean = true
    ) : ConnectionStatus()
    data class Error(val message: String, val errorCode: String = "") : ConnectionStatus()
}

data class TransmitLog(
    val id: Long = System.currentTimeMillis(),
    val timestamp: Long = System.currentTimeMillis(),
    val data: String,
    val keyCodesHex: String = "",
    val reportHex: String = "",
    val isSuccess: Boolean = true,
    val note: String = ""
)

