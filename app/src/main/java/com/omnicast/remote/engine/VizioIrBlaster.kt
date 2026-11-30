package com.omnicast.remote.engine

import android.content.Context
import android.hardware.ConsumerIrManager

/**
 * Native 38kHz NEC Infrared transmitter for Android devices equipped with an IR blaster.
 */
object VizioIrBlaster {
    private const val NEC_CARRIER_HZ = 38000

    fun hasIrEmitter(context: Context): Boolean {
        val mgr = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        return mgr?.hasIrEmitter() == true
    }

    fun transmitNecHex(context: Context, necHex: String): Boolean {
        val mgr = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
            ?: return false
        if (!mgr.hasIrEmitter()) return false

        val clean = necHex.trim().removePrefix("0x").removePrefix("0X")
        val code = clean.toLongOrNull(16) ?: return false
        if (code == 0L) return false

        val pattern = encodeNec32(code)
        return try {
            mgr.transmit(NEC_CARRIER_HZ, pattern)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun encodeNec32(code: Long): IntArray {
        val timings = IntArray(67)
        timings[0] = 9000
        timings[1] = 4500
        var idx = 2
        for (bit in 31 downTo 0) {
            timings[idx++] = 560
            val isOne = ((code ushr bit) and 1L) == 1L
            timings[idx++] = if (isOne) 1690 else 560
        }
        timings[idx] = 560
        return timings
    }
}
