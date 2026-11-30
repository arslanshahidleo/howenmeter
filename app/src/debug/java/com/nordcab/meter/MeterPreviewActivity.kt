package com.nordcab.meter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.nordcab.meter.bench.BenchController
import com.nordcab.meter.ui.*
import com.nordcab.meter.ui.theme.MeterAppTheme
import java.math.BigDecimal

class MeterPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val controller=BenchController(applicationContext)
        val sampleOperations = operationsPreview()
        setContent {
            val reading by controller.readings.collectAsState()
            val status by controller.status.collectAsState()
            LaunchedEffect(Unit) { lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { controller.capture() } }
            val r=reading
            MeterAppTheme {
                LiveMeterScreen(MeterDisplayValues(
                    fare=r?.let { BigDecimal.valueOf(it.fare,2).toPlainString() } ?: "�",
                    distance=r?.let { BigDecimal.valueOf(it.mm,6).setScale(3,java.math.RoundingMode.HALF_UP).toPlainString()+" km" } ?: "� km",
                    duration=r?.let { "%02d:%02d".format(it.ms/60000,(it.ms/1000)%60) } ?: "�",
                    tariff="TEST ONLY � K=10000 � Day 1�4 � " + (r?.let { "Howen live" } ?: status.lineSequence().first()),
                    operations = sampleOperations,
                    previewShiftControls = true,
                    speed=r?.speed?.plus(" km/h") ?: "� km/h"
                ))
            }
        }
    }
}
