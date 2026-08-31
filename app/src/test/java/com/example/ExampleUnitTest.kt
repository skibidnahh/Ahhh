package com.example

import com.example.data.bluetooth.HidKeyCodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testNumericKeyCodes() {
        assertEquals(HidKeyCodes.KEY_1, HidKeyCodes.getKeyCodeForDigit(1))
        assertEquals(HidKeyCodes.KEY_9, HidKeyCodes.getKeyCodeForDigit(9))
        assertEquals(HidKeyCodes.KEY_0, HidKeyCodes.getKeyCodeForDigit(0))
        assertEquals(0x1E.toByte(), HidKeyCodes.KEY_1)
        assertEquals(0x27.toByte(), HidKeyCodes.KEY_0)
        assertEquals(0x28.toByte(), HidKeyCodes.KEY_ENTER)
    }

    @Test
    fun testAlphabetAndSymbolMapping() {
        val mapA = HidKeyCodes.mapCharToHid('a')
        assertEquals(HidKeyCodes.KEY_A, mapA.keyCode)
        assertEquals(HidKeyCodes.MOD_NONE, mapA.modifier)

        val mapUpperA = HidKeyCodes.mapCharToHid('A')
        assertEquals(HidKeyCodes.KEY_A, mapUpperA.keyCode)
        assertEquals(HidKeyCodes.MOD_LSHIFT, mapUpperA.modifier)

        val mapExclamation = HidKeyCodes.mapCharToHid('!')
        assertEquals(HidKeyCodes.KEY_1, mapExclamation.keyCode)
        assertEquals(HidKeyCodes.MOD_LSHIFT, mapExclamation.modifier)

        val mapEnter = HidKeyCodes.mapCharToHid('\n')
        assertEquals(HidKeyCodes.KEY_ENTER, mapEnter.keyCode)
    }

    @Test
    fun testReportGeneration() {
        val pressReport = HidKeyCodes.createPressReport(HidKeyCodes.KEY_1, HidKeyCodes.MOD_NONE)
        assertEquals(8, pressReport.size)
        assertEquals(0x00.toByte(), pressReport[0]) // Mod
        assertEquals(0x00.toByte(), pressReport[1]) // Reserved
        assertEquals(0x1E.toByte(), pressReport[2]) // Keycode 1

        val releaseReport = HidKeyCodes.createReleaseReport()
        assertEquals(8, releaseReport.size)
        for (b in releaseReport) {
            assertEquals(0x00.toByte(), b)
        }
    }
}
