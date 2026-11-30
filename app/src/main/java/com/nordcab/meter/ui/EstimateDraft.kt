package com.nordcab.meter.ui

/** Display strings supplied only by a development host, never a routing or billing result. */
data class EstimateSample(val origin: String, val destination: String, val cost: String, val distance: String, val time: String)

/** Address edits invalidate the sample immediately. No persistence, routing or fare side effects. */
data class EstimateDraft(
    private val sample: EstimateSample?,
    val origin: String = sample?.origin.orEmpty(),
    val destination: String = sample?.destination.orEmpty(),
    private val sampleVisible: Boolean = sample != null,
) {
    val matchesSample: Boolean get() = sample != null && origin == sample.origin && destination == sample.destination
    val result: EstimateSample? get() = sample.takeIf { sampleVisible && matchesSample }
    fun withOrigin(value: String): EstimateDraft = copy(origin = value, sampleVisible = false)
    fun withDestination(value: String): EstimateDraft = copy(destination = value, sampleVisible = false)
    fun showSample(): EstimateDraft = copy(sampleVisible = matchesSample)
}
