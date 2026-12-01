package com.reisiegel.quickremote.util

import com.reisiegel.quickremote.data.local.entity.CatalogButtonEntity
import com.reisiegel.quickremote.data.local.entity.CatalogRemoteEntity
import kotlin.math.max

object IrSignalGenerator {

    private const val LIRC_RC5          = 0x0002
    private const val LIRC_RC6          = 0x0004
    private const val LIRC_REVERSE      = 0x0010
    private const val LIRC_CONST_LENGTH = 0x0020

    /**
     * Constructs carrier frequency and timings array (in microseconds)
     * purely from database entity parameters [CatalogRemoteEntity] and [CatalogButtonEntity].
     */
    fun generateIrSignal(remote: CatalogRemoteEntity, button: CatalogButtonEntity): Pair<Int, IntArray> {
        val codeStr = button.code.trim()

        // Raw pattern support (e.g. "[38000, 9000, 4500, ...]")
        if (codeStr.startsWith("[") || (codeStr.contains(",") && !codeStr.startsWith("0x", ignoreCase = true))) {
            val parsedRaw = parseRawPattern(codeStr)
            if (parsedRaw != null) {
                return parsedRaw
            }
        }

        // Frequency from DB
        val frequency = remote.frequency

        // Flags from DB
        val flagsInt = remote.flags.toIntOrNull() ?: 0
        val isRC5 = (flagsInt and LIRC_RC5) != 0
        val isRC6 = (flagsInt and LIRC_RC6) != 0
        val isReverse = (flagsInt and LIRC_REVERSE) != 0 || (flagsInt and 0x20000) != 0
        val isConstLength = (flagsInt and LIRC_CONST_LENGTH) != 0

        // Timing parameters from DB
        val onePulse = remote.onePulse
        val oneSpace = remote.oneSpace
        val zeroPulse = remote.zeroPulse
        val zeroSpace = remote.zeroSpace

        val frameBuilder = IrPatternBuilder()

        // Header / Lead from DB
        if (remote.headerPulse > 0) {
            frameBuilder.addPulse(remote.headerPulse)
            if (remote.headerSpace > 0) {
                frameBuilder.addSpace(remote.headerSpace)
            }
        }

        if (remote.plead > 0) {
            frameBuilder.addPulse(remote.plead)
        }

        // Helper function to emit bits
        fun emitBits(value: ULong, bitCount: Int) {
            if (bitCount <= 0) return
            for (i in 0 until bitCount) {
                val shift = if (isReverse) i else (bitCount - 1 - i)
                val bit = ((value shr shift) and 1uL) == 1uL

                if (isRC5) {
                    if (bit) {
                        frameBuilder.addSpace(oneSpace)
                        frameBuilder.addPulse(onePulse)
                    } else {
                        frameBuilder.addPulse(zeroPulse)
                        frameBuilder.addSpace(zeroSpace)
                    }
                } else if (isRC6) {
                    if (bit) {
                        frameBuilder.addPulse(onePulse)
                        frameBuilder.addSpace(oneSpace)
                    } else {
                        frameBuilder.addSpace(zeroSpace)
                        frameBuilder.addPulse(zeroPulse)
                    }
                } else {
                    if (bit) {
                        frameBuilder.addPulse(onePulse)
                        frameBuilder.addSpace(oneSpace)
                    } else {
                        frameBuilder.addPulse(zeroPulse)
                        frameBuilder.addSpace(zeroSpace)
                    }
                }
            }
        }

        // Data payload from DB: pre_data -> code -> post_data
        if (remote.preDataBits > 0 && !remote.preData.isNullOrBlank()) {
            val preVal = parseCodeValue(remote.preData)
            emitBits(preVal, remote.preDataBits)
        }

        if (remote.bits > 0) {
            val codeVal = parseCodeValue(codeStr)
            emitBits(codeVal, remote.bits)
        }

        if (remote.postDataBits > 0 && !remote.postData.isNullOrBlank()) {
            val postVal = parseCodeValue(remote.postData)
            emitBits(postVal, remote.postDataBits)
        }

        // Trailing pulse (ptrail) from DB
        if (remote.ptrail > 0) {
            frameBuilder.addPulse(remote.ptrail)
        }

        // Gap space calculation from DB
        val framePattern = frameBuilder.toIntArray()
        val frameDuration = framePattern.sum()

        val gapSpace = if (isConstLength && remote.gap > 0) {
            max(0, remote.gap - frameDuration)
        } else {
            max(0, remote.gap)
        }

        // Frame repeat from DB (minRepeat)
        val repeatCount = max(1, remote.minRepeat + 1)
        val fullBuilder = IrPatternBuilder()

        repeat(repeatCount) {
            for (i in framePattern.indices) {
                if (i % 2 == 0) {
                    fullBuilder.addPulse(framePattern[i])
                } else {
                    fullBuilder.addSpace(framePattern[i])
                }
            }
            if (gapSpace > 0) {
                fullBuilder.addSpace(gapSpace)
            }
        }

        return Pair(frequency, fullBuilder.toIntArray())
    }

    private fun parseCodeValue(str: String?): ULong {
        if (str.isNullOrBlank()) return 0uL
        val trimmed = str.trim().removeSurrounding("[", "]").replace("\"", "")
        return try {
            if (trimmed.startsWith("0x", ignoreCase = true)) {
                trimmed.substring(2).toULong(16)
            } else {
                val longVal = trimmed.toLong()
                longVal.toULong()
            }
        } catch (_: Exception) {
            0uL
        }
    }

    private fun parseRawPattern(codeStr: String): Pair<Int, IntArray>? {
        val trimmed = codeStr.trim().removeSurrounding("[", "]").replace("\"", "")
        val tokens = trimmed.split(Regex("[,\\s]+"))
            .filter { it.isNotBlank() }
            .mapNotNull { token ->
                val t = token.trim()
                if (t.startsWith("0x", ignoreCase = true)) {
                    t.substring(2).toLongOrNull(16)?.toInt()
                } else {
                    t.toIntOrNull()
                }
            }
        if (tokens.size < 2) return null

        val carrierFreq = if (tokens[0] in 20000..60000) tokens[0] else 38000
        val rawPattern = if (tokens[0] in 20000..60000) tokens.drop(1).toIntArray() else tokens.toIntArray()
        val positivePattern = rawPattern.map { kotlin.math.abs(it) }.toIntArray()
        return if (positivePattern.isNotEmpty()) Pair(carrierFreq, positivePattern) else null
    }

    private class IrPatternBuilder {
        private val list = mutableListOf<Int>()
        private var lastIsPulse = false

        fun addPulse(duration: Int) {
            if (duration <= 0) return
            if (list.isEmpty()) {
                list.add(duration)
                lastIsPulse = true
            } else if (lastIsPulse) {
                list[list.lastIndex] = list.last() + duration
            } else {
                list.add(duration)
                lastIsPulse = true
            }
        }

        fun addSpace(duration: Int) {
            if (duration <= 0) return
            if (list.isEmpty()) return
            if (!lastIsPulse) {
                list[list.lastIndex] = list.last() + duration
            } else {
                list.add(duration)
                lastIsPulse = false
            }
        }

        fun toIntArray(): IntArray = list.toIntArray()
    }
}
