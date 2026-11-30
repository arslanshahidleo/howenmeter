package com.nordcab.meter.timing

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** No timer loop or callback accumulation. The coordinator requests readings off the UI thread. */
class AndroidTripClock(context: Context) {
    private val resolver = context.applicationContext.contentResolver
    suspend fun read(): ClockReading? = withContext(Dispatchers.IO) {
        try {
            val boot = Settings.Global.getInt(resolver, Settings.Global.BOOT_COUNT)
            if (boot < 0) null else ClockReading(boot, SystemClock.elapsedRealtime())
        } catch (_: Settings.SettingNotFoundException) {
            null // Caller converts unavailable identity to an explicit timing fault.
        } catch (_: SecurityException) {
            null
        }
    }
}
