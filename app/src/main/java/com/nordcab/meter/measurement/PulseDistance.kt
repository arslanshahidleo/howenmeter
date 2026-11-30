package com.nordcab.meter.measurement

import java.math.BigInteger

/** Exact cumulative conversion; raw scale is explicit and must be approved per SDK/firmware. */
data class PulseCalibration(val version: String, val pulsesPerKm: Long, val rawUnitsPerPulse: Long) {
    init { require(version.isNotBlank() && pulsesPerKm > 0 && rawUnitsPerPulse > 0) }
}
data class PulseReading(val rawTotal: Long, val elapsedMillis: Long, val bootCount: Int) {
    init { require(rawTotal >= 0 && elapsedMillis >= 0 && bootCount >= 0) }
}
data class PulseDistance(val baseline: PulseReading, val latest: PulseReading, val calibration: PulseCalibration, val fault: String? = null) {
    val millimetres: Long? get() {
        if (fault != null) return null
        val numerator = BigInteger.valueOf(latest.rawTotal - baseline.rawTotal).multiply(BigInteger.valueOf(1_000_000))
        return java.math.BigDecimal(numerator.divide(BigInteger.valueOf(calibration.pulsesPerKm).multiply(BigInteger.valueOf(calibration.rawUnitsPerPulse)))).longValueExact()
    }
    fun observe(next: PulseReading): PulseDistance {
        if (fault != null) return this
        val error = when {
            next.bootCount != baseline.bootCount -> "Boot changed"
            next.elapsedMillis < latest.elapsedMillis -> "Out-of-order reading"
            next.rawTotal < latest.rawTotal -> "Counter decreased"
            else -> null
        }
        return if (error == null) copy(latest = next) else copy(fault = error)
    }
    companion object {
        fun start(first: PulseReading, calibration: PulseCalibration) = PulseDistance(first, first, calibration)
    }
}
