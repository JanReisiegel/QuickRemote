package com.reisiegel.quickremote

import com.reisiegel.quickremote.data.local.entity.CatalogButtonEntity
import com.reisiegel.quickremote.data.local.entity.CatalogRemoteEntity
import com.reisiegel.quickremote.util.IrSignalGenerator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class IrSignalGeneratorTest {

    @Test
    fun testNec32BitGeneration() {
        val remote = CatalogRemoteEntity(
            brand = "3m",
            name = "MP8640",
            frequency = 38000,
            bits = 32,
            flags = "16",
            eps = 20,
            aeps = 200,
            headerPulse = 9000,
            headerSpace = 4500,
            onePulse = 550,
            oneSpace = 1650,
            zeroPulse = 550,
            zeroSpace = 550,
            ptrail = 550,
            plead = 0,
            gap = 38500,
            preDataBits = 0,
            preData = null,
            postDataBits = 0,
            postData = null,
            minRepeat = 0
        )
        val button = CatalogButtonEntity(
            id = 1,
            remoteBrand = "3m",
            remoteName = "MP8640",
            name = "STANDBY/ON",
            code = "0x000000000AF5E817"
        )

        val (frequency, pattern) = IrSignalGenerator.generateIrSignal(remote, button)

        assertEquals(38000, frequency)
        assertNotNull(pattern)
        // Check Header for 1st frame
        assertEquals(9000, pattern[0])
        assertEquals(4500, pattern[1])

        // Single frame: header (2) + 32 bits (64) + ptrail (1) + gap (1) = 68 elements.
        assertEquals(68, pattern.size)

        // Verify trailing pulse and gap of 1st frame
        assertEquals(550, pattern[66])
        assertEquals(38500, pattern[67])
    }

    @Test
    fun testNecWithPreDataGeneration() {
        val remote = CatalogRemoteEntity(
            brand = "2wire",
            name = "2wire",
            frequency = 38000,
            bits = 16,
            flags = "16400",
            eps = 30,
            aeps = 100,
            headerPulse = 9000,
            headerSpace = 4500,
            onePulse = 585,
            oneSpace = 1662,
            zeroPulse = 585,
            zeroSpace = 538,
            ptrail = 588,
            plead = 0,
            gap = 107941,
            preDataBits = 16,
            preData = "1273",
            postDataBits = 0,
            postData = null,
            minRepeat = 0
        )
        val button = CatalogButtonEntity(
            id = 1,
            remoteBrand = "2wire",
            remoteName = "2wire",
            name = "KEY_POWER",
            code = "0x00000000000000FF"
        )

        val (frequency, pattern) = IrSignalGenerator.generateIrSignal(remote, button)

        assertEquals(38000, frequency)
        // Single frame: header (2) + 16 bits pre_data (32) + 16 bits code (32) + ptrail (1) + gap (1) = 68.
        assertEquals(68, pattern.size)
        assertEquals(9000, pattern[0])
        assertEquals(4500, pattern[1])
        assertEquals(588, pattern[66])
        assertEquals(107941, pattern[67])
    }

    @Test
    fun testRawPatternParsing() {
        val remote = CatalogRemoteEntity(
            brand = "Custom",
            name = "Raw",
            frequency = 38000,
            bits = 0,
            flags = "0",
            eps = 0,
            aeps = 0,
            headerPulse = 0,
            headerSpace = 0,
            onePulse = 0,
            oneSpace = 0,
            zeroPulse = 0,
            zeroSpace = 0,
            ptrail = 0,
            plead = 0,
            gap = 0,
            preDataBits = 0,
            preData = null,
            postDataBits = 0,
            postData = null,
            minRepeat = 0
        )
        val button = CatalogButtonEntity(
            id = 1,
            remoteBrand = "Custom",
            remoteName = "Raw",
            name = "RAW_BTN",
            code = "[38000, 9000, 4500, 560, 1690, 560, 560]"
        )

        val (frequency, pattern) = IrSignalGenerator.generateIrSignal(remote, button)

        assertEquals(38000, frequency)
        assertArrayEquals(intArrayOf(9000, 4500, 560, 1690, 560, 560), pattern)
    }
}
