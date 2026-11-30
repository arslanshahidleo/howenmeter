package com.nordcab.meter

import com.nordcab.meter.tariff.*

/** Published 2026-01-15 rates, retrieved 2026-11-19; development reference, not signed configuration. */
val deluxeTariffs: TariffCatalog = run {
    val standard = PassengerBand("1-4", 1, 4)
    val maxi = PassengerBand("5-8", 5, 8)
    val standardRates = listOf(
        Rate(9700,2730,1520,22400), Rate(11400,3090,1835,24900),
        Rate(12600,3250,2014,27500), Rate(13400,3520,2190,34900), Rate(15300,4190,2620,42000))
    val maxiRates = listOf(
        Rate(21400,4850,1765,42000), Rate(24500,6050,2230,51000),
        Rate(24900,6340,2520,54000), Rate(32500,6820,2640,62000), Rate(39000,7990,3240,74000))
    TariffCatalog("deluxe-2026-01-15-reference-v1", listOf(standard,maxi),
        Period.entries.mapIndexed { index, period -> (standard.id to period) to standardRates[index] }.toMap() +
        Period.entries.mapIndexed { index, period -> (maxi.id to period) to maxiRates[index] }.toMap())
}
