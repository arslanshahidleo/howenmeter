package com.nordcab.meter

import com.nordcab.meter.ui.*
import java.time.LocalDate
import java.time.ZoneId

fun operationsPreview(): OperationsDisplay {
    val today = LocalDate.now(ZoneId.of("Europe/Oslo"))
    return OperationsDisplay(
        rides = listOf(
            RideDisplay("SAMPLE-102", today, "14:32", 75000, "28,40", "35 min", "Fixed", "1–4", "Cash", "Paid (sample)"),
            RideDisplay("SAMPLE-101", today.minusDays(1), "11:05", 83145, "8,00", "13 min", "Metered · Day", "5–8", "Credit Card", "Unknown (sample)"),
        ),
        shifts = listOf(
            ShiftDisplay("SAMPLE-SHIFT-01", today, "08:00", "16:00", "Sample driver", "Sample vehicle", "8 h", "52.00", listOf("SAMPLE-102"),
                ShiftSummary(onlineMinutes = 480, earningsOre = 75000, settlementOre = 75000, synced = true,
                    driverDetails = listOf("Registration number" to "SAMPLE", "Car number" to "104"),
                    metrics = listOf("KM with passenger" to "28.40", "KM without passenger" to "23.60"),
                    stats = listOf("Total income" to "NOK 750.00"),
                    finances = listOf("Cash Sale" to "NOK 750.00"))),
            ShiftDisplay("SAMPLE-SHIFT-02", today.minusDays(1), "09:00", "17:30", "Sample driver", "Sample vehicle", "8 h 30 min", "41.60", listOf("SAMPLE-101"),
                ShiftSummary(onlineMinutes = 510, earningsOre = 83145, synced = false)),
        ),
        sample = true,
        profilePhoto = R.drawable.sample_driver_photo,
    )
}
