package com.nordcab.meter.timing

/** Boot count and uptime belong to this enrolled device only; never restore across devices. */
data class ClockReading(val bootCount: Int, val elapsedMillis: Long) {
    init { require(bootCount >= 0 && elapsedMillis >= 0) }
}
enum class TimingFault { CLOCK_UNAVAILABLE, BOOT_CHANGED, CLOCK_WENT_BACKWARDS }

/** Immutable checkpoint contract; storage and command authorisation are owned by the trip coordinator. */
data class TripDuration private constructor(
    val started: ClockReading,
    val latest: ClockReading,
    val stopped: Boolean,
    val fault: TimingFault?,
) {
    init { require(started.bootCount == latest.bootCount && latest.elapsedMillis >= started.elapsedMillis) }
    val knownDurationMillis: Long get() = latest.elapsedMillis - started.elapsedMillis
    /** Null prevents treating a last-known duration as a current valid billing input. */
    val validDurationMillis: Long? get() = knownDurationMillis.takeIf { fault == null }

    fun observe(reading: ClockReading?): TripDuration {
        if (stopped || fault != null) return this
        val failure = when {
            reading == null -> TimingFault.CLOCK_UNAVAILABLE
            reading.bootCount != started.bootCount -> TimingFault.BOOT_CHANGED
            reading.elapsedMillis < latest.elapsedMillis -> TimingFault.CLOCK_WENT_BACKWARDS
            else -> null
        }
        return if (failure != null) copy(fault = failure) else copy(latest = requireNotNull(reading))
    }
    fun stop(reading: ClockReading?): TripDuration {
        val updated = observe(reading)
        return if (updated.fault == null) updated.copy(stopped = true) else updated
    }
    companion object {
        fun start(reading: ClockReading): TripDuration = TripDuration(reading, reading, false, null)
        fun restore(started: ClockReading, latest: ClockReading, stopped: Boolean, fault: TimingFault?): TripDuration =
            TripDuration(started, latest, stopped, fault)
    }
}
