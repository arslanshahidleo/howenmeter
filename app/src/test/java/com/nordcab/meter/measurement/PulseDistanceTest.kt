package com.nordcab.meter.measurement
import org.junit.Assert.*
import org.junit.Test
class PulseDistanceTest {
    private val calibration=PulseCalibration("bench",10000,2)
    private fun sample(count:Long, time:Long=100, boot:Int=1)=PulseReading(count,time,boot)
    @Test fun baselineAndNominalTenMinuteRun() {
        val d=PulseDistance.start(sample(100),calibration)
        assertEquals(0L,d.millimetres)
        assertEquals(1500000L,d.observe(sample(30100,600100)).millimetres)
    }
    @Test fun oddRawUnitsAreNotLostBetweenUpdates() {
        var d=PulseDistance.start(sample(0),calibration)
        (1L..3L).forEach { d=d.observe(sample(it,100+it)) }
        assertEquals(150L,d.millimetres)
    }
    @Test fun repeatedCounterDoesNotAddDistance() {
        val d=PulseDistance.start(sample(0),calibration).observe(sample(20,200))
        assertEquals(d.millimetres,d.observe(sample(20,300)).millimetres)
    }
    @Test fun faultsLatchAndRetainLastValidEvidence() {
        val d=PulseDistance.start(sample(10),calibration).observe(sample(20,200))
        listOf(sample(19,300),sample(30,199),sample(30,300,2)).forEach {
            val bad=d.observe(it)
            assertNotNull(bad.fault);assertNull(bad.millimetres)
            assertEquals(d.latest,bad.latest);assertEquals(bad,bad.observe(sample(40,400)))
        }
    }
    @Test fun cumulativeConversionRetainsSubmillimetreRemainders() {
        var d=PulseDistance.start(sample(0),PulseCalibration("fine",1000000,3))
        (1L..3L).forEach { d=d.observe(sample(it,100+it)) }
        assertEquals(1L,d.millimetres)
    }
    @Test(expected=IllegalArgumentException::class) fun zeroCalibrationRejected() { PulseCalibration("bad",0,2) }
}
