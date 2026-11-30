package com.nordcab.meter.tariff

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId

// Pure Kotlin contract. No Android, clock reads, hardware, persistence or network side effects.
data class PassengerBand(val id: String, val minimum: Int, val maximum: Int) {
    init { require(id.isNotBlank() && minimum > 0 && maximum >= minimum) }
    val label: String get() = "$minimum–$maximum Passengers"
}
enum class Period { DAY, EVENING, NIGHT, WEEKEND, HOLIDAY }
enum class Charging { TIME_AND_DISTANCE, DISTANCE_ONLY, TIME_ONLY }
enum class BoundaryPolicy { FREEZE_AT_START, CHANGE_AT_BOUNDARY }
data class Rate(val startOre: Long, val perKmOre: Long, val perMinuteOre: Long, val minimumOre: Long) {
    init { require(listOf(startOre, perKmOre, perMinuteOre, minimumOre).all { it >= 0 }) }
}
data class Rules(val charging: Charging = Charging.TIME_AND_DISTANCE, val boundary: BoundaryPolicy = BoundaryPolicy.FREEZE_AT_START, val rounding: RoundingMode = RoundingMode.HALF_UP)

class TariffCatalog(val version: String, bands: List<PassengerBand>, rates: Map<Pair<String, Period>, Rate>, val rules: Rules = Rules()) {
    private val entries = bands.toList()
    val bands: List<PassengerBand> get() = entries.toList()
    private val prices = rates.toMap()
    init {
        require(version.isNotBlank() && entries.isNotEmpty())
        require(entries.map { it.id }.distinct().size == entries.size)
        val sorted = entries.sortedBy { it.minimum }
        require(sorted.zipWithNext().all { (a,b) -> a.maximum < b.minimum })
        require(entries.all { band -> Period.entries.all { prices.containsKey(band.id to it) } })
    }
    fun rate(bandId: String, period: Period): Rate = requireNotNull(prices[bandId to period])
    fun snapshot(bandId: String, period: Period, fixedOre: Long? = null): TripPricing {
        require(rules.boundary == BoundaryPolicy.FREEZE_AT_START) { "Boundary switching requires a reviewed segment contract" }
        val band = entries.single { it.id == bandId }
        return if (fixedOre != null) TripPricing.Fixed(version, band, rules, fixedOre)
        else TripPricing.Metered(version, band, rules, period, rate(bandId, period))
    }
}

/** Holiday status must come from a reviewed calendar; null must never silently select ordinary rates. */
fun selectPeriod(at: Instant, holiday: Boolean?): Period {
    requireNotNull(holiday) { "Holiday calendar decision required" }
    if (holiday) return Period.HOLIDAY
    val local = at.atZone(ZoneId.of("Europe/Oslo"))
    val day = local.dayOfWeek.value
    val hour = local.hour
    return when {
        (day == 5 && hour >= 16) || day == 6 || day == 7 || (day == 1 && hour < 7) -> Period.WEEKEND
        hour in 7..15 -> Period.DAY
        hour in 16..20 -> Period.EVENING
        else -> Period.NIGHT
    }
}

sealed interface TripPricing {
    val version: String
    val band: PassengerBand
    val rules: Rules
    data class Fixed(override val version: String, override val band: PassengerBand, override val rules: Rules, val amountOre: Long): TripPricing {
        init { require(amountOre > 0) }
    }
    data class Metered(override val version: String, override val band: PassengerBand, override val rules: Rules, val period: Period, val rate: Rate): TripPricing
}

/** Cumulative validated measurements supplied by a future adapter; never GPS or cross-boot clock deltas. */
fun calculateFare(pricing: TripPricing, distanceMillimetres: Long, elapsedMillis: Long): Long {
    require(distanceMillimetres >= 0 && elapsedMillis >= 0)
    require(pricing.rules.boundary == BoundaryPolicy.FREEZE_AT_START)
    if (pricing is TripPricing.Fixed) return pricing.amountOre // Includes every supplement.
    pricing as TripPricing.Metered
    val rate = pricing.rate
    // Common denominator represents mm/km and ms/min exactly; no intermediate rounding or overflow.
    val denominator = BigInteger.valueOf(3_000_000)
    var numerator = BigInteger.valueOf(rate.startOre).multiply(denominator)
    if (pricing.rules.charging != Charging.TIME_ONLY)
        numerator += BigInteger.valueOf(distanceMillimetres).multiply(BigInteger.valueOf(rate.perKmOre)).multiply(BigInteger.valueOf(3))
    if (pricing.rules.charging != Charging.DISTANCE_ONLY)
        numerator += BigInteger.valueOf(elapsedMillis).multiply(BigInteger.valueOf(rate.perMinuteOre)).multiply(BigInteger.valueOf(50))
    val rounded = BigDecimal(numerator).divide(BigDecimal(denominator), 0, pricing.rules.rounding).longValueExact()
    return maxOf(rate.minimumOre, rounded)
}

/** History payload contract only. Durable trip storage is a separate integration. */
data class TripFareRecord(val tripId: String, val pricing: TripPricing, val distanceMillimetres: Long, val elapsedMillis: Long) {
    init { require(tripId.isNotBlank() && distanceMillimetres >= 0 && elapsedMillis >= 0) }
    val fareType: String get() = if (pricing is TripPricing.Fixed) "Fixed" else "Metered"
    val totalOre: Long get() = calculateFare(pricing, distanceMillimetres, elapsedMillis)
}
