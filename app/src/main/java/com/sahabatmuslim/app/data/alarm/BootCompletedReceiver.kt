package com.sahabatmuslim.app.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sahabatmuslim.app.SahabatMuslimApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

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
}
