package com.nordcab.meter.ui
import org.junit.Assert.*
import org.junit.Test
class FixedAmountTest {
    @Test fun acceptsPositiveDecimalAmounts() {
        listOf("1", "0,01", "750,50", "750.50", "999999999.99").forEach { assertTrue(it, isValidFixedAmount(it)) }
    }
    @Test fun rejectsInvalidPastedAndIncompleteAmounts() {
        listOf("", "0", "0,00", "-1", "1e3", "NaN", "1,234", "750 NOK", "1.2,3", "1,", " 1", "1000000000").forEach { assertFalse(it, isValidFixedAmount(it)) }
    }
}
