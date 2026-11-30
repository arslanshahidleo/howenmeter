package com.nordcab.meter.bench

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.android.howen.HowenManager
import com.nordcab.meter.deluxeTariffs
import com.nordcab.meter.measurement.*
import com.nordcab.meter.tariff.*
import com.nordcab.meter.timing.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.math.BigDecimal
import java.util.UUID

/** Foreground-only, ten-minute bench session. No operational trip or payment side effects. */
class BenchController(private val context: Context) {
    private val mutable = MutableStateFlow("Ready. Stop generator before starting capture; then run 25 Hz / 50%. Test K=10000, raw scale=2 (vendor sample assumption).")
    val status = mutable.asStateFlow()
    data class Reading(val fare: Long, val mm: Long, val ms: Long, val speed: String)
    private val live = MutableStateFlow<Reading?>(null)
    val readings = live.asStateFlow()
    private sealed interface Event {
        data class Pulse(val count: Int,val total: Long,val width: Long,val at: Long):Event
        data class Tick(val at:Long):Event
    }
    suspend fun capture() = withContext(Dispatchers.IO) {
        coroutineScope {
            val events=Channel<Event>(128)
            var manager: HowenManager?=null
            var ticker: Job?=null
            var distance: PulseDistance?=null
            var duration: TripDuration?=null
            val launched=SystemClock.elapsedRealtime()
            var lastPulse=launched
            var previous: PulseReading?=null
            var speed="�"
            val file=File(context.filesDir,"bench-${UUID.randomUUID()}.csv")
            var writer: java.io.BufferedWriter?=null
            try {
                writer=file.bufferedWriter()
                val boot=Settings.Global.getInt(context.contentResolver,Settings.Global.BOOT_COUNT)
                require(boot>=0) { "Boot identity unavailable" }
                writer.appendLine("kind,boot,elapsed_ms,raw_count,raw_total,raw_width,note")
                writer.appendLine("START,$boot,$launched,,,,test_K_10000_raw_scale_2_day_1_to_4")
                mutable.value="Waiting for first Howen OIML callback…"
                withContext(Dispatchers.Main) {
                    HowenManager.create(context).also { sdk ->
                        manager=sdk
                        sdk.setOimlCallback(object:HowenManager.OimlCallback {
                            override fun onOimlPluseChanged(p:Int,total:Long,width:Long) {
                                val result=events.trySend(Event.Pulse(p,total,width,SystemClock.elapsedRealtime()))
                                if(result.isFailure) events.close(IllegalStateException("Capture buffer overflow or closed"))
                            }
                            override fun onOimlPowerAdcChanged(main:Int,box:Int) { /* No power-control actions in this capture. */ }
                        })
                    }
                }
                ticker=launch { while(isActive) { delay(250);events.send(Event.Tick(SystemClock.elapsedRealtime())) } }
                val pricing=deluxeTariffs.snapshot("1-4",Period.DAY)
                for(event in events) {
                    val now=SystemClock.elapsedRealtime()
                    if(event is Event.Pulse) {
                        writer.appendLine("PULSE,$boot,${event.at},${event.count},${event.total},${event.width},")
                        val reading=PulseReading(event.total,event.at,boot)
                        previous?.let { old ->
                            val dt=reading.elapsedMillis-old.elapsedMillis
                            val delta=reading.rawTotal-old.rawTotal
                            if(dt>0 && delta>=0) speed=java.lang.String.format(java.util.Locale.ROOT,"%.1f",delta.toDouble()*180.0/dt)
                        }
                        previous=reading
                        distance=distance?.observe(reading) ?: PulseDistance.start(reading,PulseCalibration("bench-only-10000-div2-v1",10000,2))
                        if(duration==null) duration=TripDuration.start(ClockReading(boot,event.at))
                        lastPulse=event.at
                    }
                    duration=duration?.observe(ClockReading(boot,now))
                    check(distance?.fault==null) { distance?.fault.orEmpty() }
                    check(duration?.fault==null) { "Clock fault" }
                    check(now-lastPulse<=5000) { "No pulse callbacks for 5 seconds; measurement uncertain" }
                    val mm=distance?.millimetres
                    val ms=duration?.validDurationMillis
                    if(mm!=null && ms!=null) {
                        val fare=calculateFare(pricing,mm,ms)
                        live.value=Reading(fare,mm,ms,if(now-lastPulse>1000) "�" else speed)
                        mutable.value="BENCH ONLY · Day / 1–4 · K=10000 · raw÷2 assumed\nRaw total: ${distance?.latest?.rawTotal}\nDistance: ${BigDecimal.valueOf(mm,6)} km\nDuration: ${ms/1000} s\nCalculated test fare: NOK ${BigDecimal.valueOf(fare,2)}\nTrace: ${file.name}\nLeaving this screen interrupts capture."
                    }
                    if(event is Event.Tick) writer.flush()
                    if(ms!=null && ms>=600000) { mutable.value += "\nTen-minute capture complete.";break }
                }
            } catch(e:CancellationException) {
                mutable.value += "\nCapture interrupted/stopped; no billing continuation."
                throw e
            } catch(e:Exception) {
                mutable.value="BENCH FAULT: ${e.message ?: e.javaClass.simpleName}\nTrace retained: ${file.name}"
                // Original failure remains visible even if storage is unavailable.
            } catch(e:LinkageError) {
                mutable.value="Howen SDK unavailable on this device: ${e.javaClass.simpleName}"
            } finally {
                live.value=null
                ticker?.cancel()
                events.close()
                withContext(NonCancellable + Dispatchers.Main) {
                    try { manager?.release() } catch(e:Exception) { mutable.value += "\nSDK cleanup failed: ${e.javaClass.simpleName}" }
                }
                try {
                    writer?.appendLine("END,,${SystemClock.elapsedRealtime()},,,,capture_closed")
                    writer?.close()
                } catch(e:java.io.IOException) { mutable.value += "\nTrace finalization failed: ${e.javaClass.simpleName}" }
            }
        }
    }
}
