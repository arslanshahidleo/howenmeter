package com.nordcab.meter.tariff
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
class TariffsTest {
    private val band = PassengerBand("1-4",1,4)
    private val rate = Rate(9700,2730,1520,22400)
    private fun trip(rules: Rules = Rules()) = TripPricing.Metered("v1",band,rules,Period.DAY,rate)
    @Test fun parallelAndMinimum() {
        assertEquals(22400L, calculateFare(trip(),0,0))
        assertEquals(51300L, calculateFare(trip(),8_000_000,780_000)) // 97 + 8*27.30 + 13*15.20
    }
    @Test fun fixedIncludesEverythingAndHistoryRetainsType() {
        val fixed=TripPricing.Fixed("v1",band,Rules(),75000)
        assertEquals(75000L,calculateFare(fixed,Long.MAX_VALUE,Long.MAX_VALUE))
        assertEquals("Fixed",TripFareRecord("trip-1",fixed,0,0).fareType)
    }
    @Test fun alternativeChargingPolicies() {
        assertEquals(37000L,calculateFare(trip(Rules(charging=Charging.DISTANCE_ONLY)),10_000_000,600000))
        assertEquals(24900L,calculateFare(trip(Rules(charging=Charging.TIME_ONLY)),10_000_000,600000))
    }
    @Test fun exactRoundingOnlyOnce() {
        val p=trip().copy(rate=Rate(0,1,1,0))
        assertEquals(1L,calculateFare(p,250000,15000)) // .25 + .25 ore
    }
    @Test fun extensibleCatalogAndFrozenCopy() {
        val extra=PassengerBand("10-15",10,15)
        val bands=mutableListOf(band,extra)
        val prices=bands.flatMap { b -> Period.entries.map { (b.id to it) to rate } }.toMap().toMutableMap()
        val catalog=TariffCatalog("v1",bands,prices)
        val snapshot=catalog.snapshot(extra.id,Period.NIGHT)
        bands.clear();prices.clear()
        assertEquals(2,catalog.bands.size)
        assertEquals(51300L,calculateFare(snapshot,8000000,780000))
    }
    @Test fun osloBoundariesAndWeekend() {
        val cases=mapOf("2026-11-19T05:59:59Z" to Period.NIGHT,"2026-11-19T06:00:00Z" to Period.DAY,
        "2026-11-19T15:00:00Z" to Period.EVENING,"2026-11-19T20:00:00Z" to Period.NIGHT,
        "2026-11-20T15:00:00Z" to Period.WEEKEND,"2026-11-23T06:00:00Z" to Period.DAY,
        "2026-07-06T05:00:00Z" to Period.DAY)
        cases.forEach { (at,expected)->assertEquals(at,expected,selectPeriod(Instant.parse(at),false)) }
        assertEquals(Period.HOLIDAY,selectPeriod(Instant.EPOCH,true))
    }
    @Test(expected=IllegalArgumentException::class) fun unknownHolidayRejected() { selectPeriod(Instant.EPOCH,null) }
    @Test(expected=IllegalArgumentException::class) fun negativeMeasurementRejected() { calculateFare(trip(),-1,0) }
    @Test(expected=ArithmeticException::class) fun overflowIsNotSilentlyWrapped() { calculateFare(trip().copy(rate=Rate(Long.MAX_VALUE,1,1,0)),1000000,0) }
    @Test(expected=IllegalArgumentException::class) fun unsupportedBoundaryPolicyRejected() { calculateFare(trip(Rules(boundary=BoundaryPolicy.CHANGE_AT_BOUNDARY)),0,0) }
}
