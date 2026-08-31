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
    const val KEY_NONE: Byte = 0x00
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
    const val KEY_ENTER: Byte = 0x28
    const val KEY_ESCAPE: Byte = 0x29
    const val KEY_BACKSPACE: Byte = 0x2A
    const val KEY_TAB: Byte = 0x2B
    const val KEY_SPACE: Byte = 0x2C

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

    fun getKeyCodeForChar(char: Char): Byte {
        return when (char) {
            '1' -> KEY_1
            '2' -> KEY_2
            '3' -> KEY_3
            '4' -> KEY_4
            '5' -> KEY_5
            '6' -> KEY_6
            '7' -> KEY_7
            '8' -> KEY_8
            '9' -> KEY_9
            '0' -> KEY_0
            '\n', '\r' -> KEY_ENTER
            ' ' -> KEY_SPACE
            '\t' -> KEY_TAB
            else -> KEY_NONE
        }
    }

    fun getKeyCodeName(keyCode: Byte): String {
        return when (keyCode) {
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
            KEY_ENTER -> "Enter (0x28)"
            KEY_BACKSPACE -> "Backspace (0x2A)"
            KEY_ESCAPE -> "Clear/Esc (0x29)"
            KEY_NONE -> "Release (0x00)"
            else -> "0x%02X".format(Locale.US, keyCode)
        }
    }

    fun createPressReport(keyCode: Byte, modifier: Byte = 0x00): ByteArray {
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
