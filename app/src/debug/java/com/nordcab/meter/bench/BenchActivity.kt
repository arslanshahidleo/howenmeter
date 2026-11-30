package com.nordcab.meter.bench

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.nordcab.meter.ui.theme.MeterAppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class BenchActivity:ComponentActivity() {
    private lateinit var controller:BenchController
    private var capture:Job?=null
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        controller=BenchController(applicationContext)
        setContent { MeterAppTheme {
            val status by controller.status.collectAsState()
            Surface { Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Text("Pulse-generator bench · NOT FOR PASSENGER BILLING",fontSize=22.sp)
                Text(status,fontSize=18.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                    Button(onClick={ if(capture?.isActive!=true) capture=lifecycleScope.launch { controller.capture() } }) { Text("Start bench capture") }
                    OutlinedButton(onClick={capture?.cancel()}) { Text("Stop capture") }
                }
            } }
        } }
    }
    override fun onStop() { capture?.cancel();super.onStop() }
}
