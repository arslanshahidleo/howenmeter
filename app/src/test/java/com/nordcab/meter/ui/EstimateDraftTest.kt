package com.nordcab.meter.ui

import org.junit.Assert.*
import org.junit.Test

class EstimateDraftTest {
    private val sample = EstimateSample("Pickup", "Destination", "100 – 120", "5 km", "10 mins")

    @Test fun noSampleCannotInventAResultEvenWithAddresses() {
        val draft = EstimateDraft(null).withOrigin("Pickup").withDestination("Destination").showSample()
        assertFalse(draft.matchesSample)
        assertNull(draft.result)
    }
    @Test fun initialSampleAndFreshDraftShowOnlyInjectedData() {
        assertEquals(sample, EstimateDraft(sample).result)
        val edited = EstimateDraft(sample).withOrigin("Other")
        assertNull(edited.result)
        assertEquals("Pickup", EstimateDraft(sample).origin)
    }
    @Test fun eitherAddressEditInvalidatesResultAndCannotRecalculateAnotherRoute() {
        listOf(EstimateDraft(sample).withOrigin("Other"), EstimateDraft(sample).withDestination("Other"), EstimateDraft(sample).withDestination("")).forEach {
            assertFalse(it.matchesSample)
            assertNull(it.showSample().result)
        }
    }
    @Test fun restoringSampleAddressesRequiresExplicitSampleCalculation() {
        val restored = EstimateDraft(sample).withDestination("Other").withDestination("Destination")
        assertTrue(restored.matchesSample)
        assertNull(restored.result)
        assertEquals(sample, restored.showSample().result)
    }
}
