package com.sahabatmuslim.app.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.sahabatmuslim.app.SahabatMuslimApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerTypeName = intent.getStringExtra(EXTRA_PRAYER_TYPE)
        val serviceIntent = Intent(context, AdhanPlaybackService::class.java).apply {
            putExtra(AdhanPlaybackService.EXTRA_PRAYER_TYPE, prayerTypeName)
        }
        ContextCompat.startForegroundService(context, serviceIntent)

        val pendingResult = goAsync()
        val appContainer = (context.applicationContext as SahabatMuslimApp).appContainer
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val location = appContainer.observeSavedLocationUseCase().firstOrNull()
                if (location != null) {
                    appContainer.reschedulePrayerAlarmsUseCase(location)
                }
            }
            pendingResult.finish()
        }
    }

    companion object {
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
    }
}
