package com.nordcab.meter.ui

/** Input validation only; no fare calculation or trip acceptance. */
internal fun isValidFixedAmount(value: String): Boolean {
    if (!Regex("[0-9]{1,9}([.,][0-9]{1,2})?").matches(value)) return false
    return value.replace(',', '.').toBigDecimalOrNull()?.signum() == 1
}
