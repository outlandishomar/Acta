package com.outlandishomar.acta.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AlarmManager forgets every alarm on reboot, and alarm times go stale after a time or
 * time zone change. This receiver re-arms all task alarms in those cases, after an app
 * update, and when the user grants the exact-alarm permission (Android 12+).
 */
class AlarmRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmRescheduleReceiver", "Rescheduling alarms after ${intent.action}")
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AlarmScheduler.rescheduleAll(appContext)
            } catch (e: Exception) {
                Log.e("AlarmRescheduleReceiver", "Failed to reschedule alarms", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
