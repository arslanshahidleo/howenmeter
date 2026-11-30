package com.nordcab.meter.timing

import org.junit.Assert.*
import org.junit.Test

class TripDurationTest {
    private fun reading(ms: Long, boot: Int = 7) = ClockReading(boot, ms)
    @Test fun startsAtZeroAndIncludesStationaryOrSleepingTime() {
        val timer = TripDuration.start(reading(1000))
        assertEquals(0L,timer.validDurationMillis)
        assertEquals(600000L,timer.observe(reading(601000)).validDurationMillis)
    }
    @Test fun sparseAndFrequentUpdatesGiveSameDuration() {
        val initial=TripDuration.start(reading(1000))
        val frequent=(2L..10L).fold(initial) { timer, second -> timer.observe(reading(second*1000)) }
        assertEquals(initial.observe(reading(10000)),frequent)
    }
    @Test fun duplicateReadingsDoNotDoubleCount() {
        val timer=TripDuration.start(reading(1000)).observe(reading(2500))
        assertEquals(timer,timer.observe(reading(2500)))
    }
    @Test fun sameBootRestoredCheckpointContinuesFromOriginalStart() {
        val original=TripDuration.start(reading(1000)).observe(reading(2000))
        val restored=TripDuration.restore(original.started,original.latest,false,null)
        assertEquals(8000L,restored.observe(reading(9000)).validDurationMillis)
    }
    @Test fun rebootRejectsEvenWhenNewUptimeIsGreater() {
        val timer=TripDuration.start(reading(1000)).observe(reading(2000)).observe(reading(9000,8))
        assertEquals(TimingFault.BOOT_CHANGED,timer.fault)
        assertNull(timer.validDurationMillis)
        assertEquals(1000L,timer.knownDurationMillis)
        assertEquals(timer,timer.observe(reading(10000,8)))
    }
    @Test fun backwardsUpdatePreservesEvidenceAndStaysFaulted() {
        val timer=TripDuration.start(reading(1000)).observe(reading(2000)).observe(reading(1999))
        assertEquals(TimingFault.CLOCK_WENT_BACKWARDS,timer.fault)
        assertEquals(1000L,timer.knownDurationMillis)
        assertEquals(timer,timer.stop(reading(3000)))
    }
    @Test fun missingClockIsExplicitFault() {
        val timer=TripDuration.start(reading(0)).observe(null)
        assertEquals(TimingFault.CLOCK_UNAVAILABLE,timer.fault)
        assertNull(timer.validDurationMillis)
    }
    @Test fun stopFreezesDurationAndRetriesCannotExtendIt() {
        val timer=TripDuration.start(reading(1000)).stop(reading(4000))
        assertTrue(timer.stopped)
        assertEquals(3000L,timer.validDurationMillis)
        assertEquals(timer,timer.stop(reading(9000)))
        assertEquals(timer,timer.observe(reading(0,8)))
    }
    @Test fun maximumNonnegativeIntervalDoesNotOverflow() {
        assertEquals(Long.MAX_VALUE,TripDuration.start(reading(0)).stop(reading(Long.MAX_VALUE)).validDurationMillis)
    }
    @Test(expected=IllegalArgumentException::class) fun corruptCheckpointRejected() {
        TripDuration.restore(reading(2000),reading(1000),false,null)
    }
    @Test(expected=IllegalArgumentException::class) fun mixedBootCheckpointRejected() {
        TripDuration.restore(reading(1000),reading(2000,8),false,null)
    }
}
