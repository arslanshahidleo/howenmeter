package com.nordcab.meter

import androidx.test.platform.app.InstrumentationRegistry
import com.nordcab.meter.bench.BenchController
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertTrue
import org.junit.Test

/** Physical Howen integration; requires callbacks, not a particular generator frequency. */
class BenchHardwareTest {
    @Test fun receivesRawCounterAndComputesBenchValues() = runBlocking {
        val controller=BenchController(InstrumentationRegistry.getInstrumentation().targetContext)
        val capture=launch { controller.capture() }
        try {
            val status=withTimeout(10000) { controller.status.first { it.contains("Raw total:") || it.contains("FAULT") || it.contains("unavailable") } }
            assertTrue(status,status.contains("Raw total:"))
            assertTrue(status,status.contains("Calculated test fare:"))
        } finally { capture.cancelAndJoin() }
    }
}
