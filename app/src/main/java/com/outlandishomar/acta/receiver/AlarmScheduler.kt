package com.outlandishomar.acta.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.outlandishomar.acta.data.model.Task
import com.outlandishomar.acta.data.util.RepeatTaskCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

import com.outlandishomar.acta.data.model.CustomAlert

object AlarmScheduler {

    const val EXTRA_TASK_ID = "EXTRA_TASK_ID"
    const val EXTRA_TASK_TITLE = "EXTRA_TASK_TITLE"
    const val EXTRA_OCCURRENCE_DATE = "EXTRA_OCCURRENCE_DATE"

    // How far ahead to search for the next occurrence of a repeating task.
    // ~11 years covers yearly-style intervals (e.g. every 12 months) with room to spare.
    private const val MAX_SEARCH_DAYS = 4000L

    fun scheduleTaskAlarm(context: Context, task: Task) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

        // Cancel existing alarms to avoid duplicates if they were removed
        cancelTaskAlarm(context, task.id)

        // alertEnabled is the master switch for all alerts (additional alerts are disabled with it).
        // Inbox tasks (date = 0) have no day, so they can't ring.
        if (!task.alertEnabled || task.date == 0L) return

        val date = Instant.ofEpochMilli(task.date).atZone(ZoneId.systemDefault()).toLocalDate()

        // 1. Schedule Primary Alert
        if (task.alertEnabled && task.taskTimeHour != null && task.taskTimeMinute != null) {
            val primaryTime = LocalTime.of(task.taskTimeHour, task.taskTimeMinute)
            scheduleAlarm(context, alarmManager, task, date, primaryTime, task.id * 100, canUseExact)
        }

        // 2. Schedule Additional Alerts
        val customAlerts = CustomAlert.parseList(task.additionalAlerts)
        customAlerts.forEachIndexed { index, alert ->
            if (alert.isEnabled) {
                val time = LocalTime.of(alert.hour, alert.minute)
                scheduleAlarm(context, alarmManager, task, date, time, (task.id * 100) + index + 1, canUseExact)
            }
        }
    }

    /**
     * Returns the first moment at or after now when [task] occurs at [time], or null if it
     * never will again (past ONCE task, or a repeating task past its end date).
     */
    private fun nextAlarmTime(task: Task, startDate: LocalDate, time: LocalTime): LocalDateTime? {
        val now = LocalDateTime.now()

        if (task.repeatMode == "ONCE") {
            val alarmTime = LocalDateTime.of(startDate, time)
            return if (alarmTime.isBefore(now)) null else alarmTime
        }

        var day = if (startDate.isAfter(now.toLocalDate())) startDate else now.toLocalDate()
        val lastDay = day.plusDays(MAX_SEARCH_DAYS)
        while (!day.isAfter(lastDay)) {
            if (RepeatTaskCalculator.doesTaskOccurOnDate(task, startDate, day)) {
                val candidate = LocalDateTime.of(day, time)
                if (!candidate.isBefore(now)) return candidate
            }
            day = day.plusDays(1)
        }
        return null
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        task: Task,
        date: LocalDate,
        time: LocalTime,
        requestCode: Int,
        useExact: Boolean
    ) {
        val alarmTime = nextAlarmTime(task, date, time) ?: return
        val occurrenceMillis = alarmTime.toLocalDate()
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_TITLE, task.title)
            putExtra(EXTRA_OCCURRENCE_DATE, occurrenceMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmTimeMillis = alarmTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        try {
            if (useExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent)
                Log.d("AlarmScheduler", "Scheduled EXACT alarm for task ${task.id} at $alarmTime with code $requestCode")
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent)
                Log.d("AlarmScheduler", "Scheduled INEXACT alarm for task ${task.id} at $alarmTime with code $requestCode")
            }
        } catch (e: SecurityException) {
            // Fallback to inexact if exact throws
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent)
                Log.d("AlarmScheduler", "Fallback: scheduled INEXACT alarm for task ${task.id} at $alarmTime")
            } catch (e2: Exception) {
                Log.e("AlarmScheduler", "Failed to schedule any alarm: ${e2.message}")
            }
        }
    }

    fun cancelTaskAlarm(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskAlarmReceiver::class.java)

        // Cancel primary and up to 50 additional alerts
        for (i in 0..50) {
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (taskId * 100) + i,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
        Log.d("AlarmScheduler", "Canceled alarms for task $taskId")
    }

    /** Re-arms every task that has an alert. Call after boot, app update, time/zone change or restore. */
    suspend fun rescheduleAll(context: Context) {
        val dao = com.outlandishomar.acta.data.local.AppDatabase.getInstance(context).taskDao()
        dao.getTasksWithAlerts().forEach { scheduleTaskAlarm(context, it) }
    }
}
