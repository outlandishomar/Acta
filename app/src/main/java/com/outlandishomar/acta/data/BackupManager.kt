package com.outlandishomar.acta.data

import android.content.Context
import android.content.SharedPreferences
import com.outlandishomar.acta.data.local.AppDatabase
import com.outlandishomar.acta.data.model.SubTask
import com.outlandishomar.acta.data.model.SubTaskCompletion
import com.outlandishomar.acta.data.model.Task
import com.outlandishomar.acta.data.model.TaskCompletion
import com.outlandishomar.acta.data.model.TaskException
import com.outlandishomar.acta.receiver.AlarmScheduler
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant

/**
 * JSON backup of all user data.
 *
 * Version 2 adds subtask completions, deleted occurrences (task exceptions), custom colors,
 * saved custom themes, hide-tasks settings and the user profile. Version 1 files still import.
 *
 * App lock data (PIN, recovery code, security answer) is deliberately NOT backed up: the backup
 * is a plain-text file, and restoring a lock on another device could lock the user out.
 */
class BackupManager(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).taskDao()

    // SharedPreferences keys included in the backup, by file. Values are String or Boolean.
    private val themeStringKeys = listOf("custom_primary", "custom_secondary", "last_picked_hex", "saved_custom_themes")
    private val themeBooleanKeys = listOf("dynamic_color_enabled")
    private val appStringKeys = listOf("hide_mode_task_ids", "user_name", "user_birthday", "tasks_style")
    private val appBooleanKeys = listOf("hide_all_tasks", "hide_regular_tasks", "hide_today_tasks", "hide_inbox_tasks")

    // ── Export ────────────────────────────────────────────────────────

    suspend fun exportToStream(outputStream: OutputStream) {
        val tasks = dao.getAllTasks()
        val subTasks = dao.getAllSubTasks()
        val completions = dao.getAllCompletions()
        val subTaskCompletions = dao.getAllSubTaskCompletions()
        val exceptions = dao.getAllExceptions()
        val orders = dao.getAllTaskOrders()

        val themePrefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        val appPrefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        val root = JSONObject().apply {
            put("version", 2)
            put("exportDate", Instant.now().toString())

            put("settings", JSONObject().apply {
                put("themeMode", themePrefs.getString("mode", "SYSTEM"))
                put("firstDayOfWeek", appPrefs.getInt("first_day_of_week", 1))
                put("themePrefs", prefsToJson(themePrefs, themeStringKeys, themeBooleanKeys))
                put("appPrefs", prefsToJson(appPrefs, appStringKeys, appBooleanKeys))
            })

            put("tasks", JSONArray().apply {
                tasks.forEach { t -> put(taskToJson(t)) }
            })

            put("subTasks", JSONArray().apply {
                subTasks.forEach { s -> put(subTaskToJson(s)) }
            })

            put("completions", JSONArray().apply {
                completions.forEach { c -> put(completionToJson(c)) }
            })

            put("subTaskCompletions", JSONArray().apply {
                subTaskCompletions.forEach { c -> put(JSONObject().put("subTaskId", c.subTaskId).put("dateMillis", c.dateMillis)) }
            })

            put("exceptions", JSONArray().apply {
                exceptions.forEach { e -> put(JSONObject().put("taskId", e.taskId).put("dateMillis", e.dateMillis)) }
            })

            put("orders", JSONArray().apply {
                orders.forEach { o -> put(orderToJson(o)) }
            })
        }

        outputStream.bufferedWriter().use { it.write(root.toString(2)) }
    }

    // ── Import ────────────────────────────────────────────────────────

    suspend fun importFromStream(inputStream: InputStream) {
        val json = inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(json)

        // Parse data first, so a malformed file fails before anything is changed
        val tasks = jsonArrayToList(root.optJSONArray("tasks")) { jsonToTask(it) }
        val subTasks = jsonArrayToList(root.optJSONArray("subTasks")) { jsonToSubTask(it) }
        val completions = jsonArrayToList(root.optJSONArray("completions")) { jsonToCompletion(it) }
        val subTaskCompletions = jsonArrayToList(root.optJSONArray("subTaskCompletions")) {
            SubTaskCompletion(subTaskId = it.getInt("subTaskId"), dateMillis = it.getLong("dateMillis"))
        }
        val exceptions = jsonArrayToList(root.optJSONArray("exceptions")) {
            TaskException(taskId = it.getInt("taskId"), dateMillis = it.getLong("dateMillis"))
        }
        val orders = jsonArrayToList(root.optJSONArray("orders")) { jsonToOrder(it) }

        // Parse settings
        val settings = root.optJSONObject("settings")
        if (settings != null) {
            val themePrefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
            val appPrefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

            val themeMode = settings.optString("themeMode", "SYSTEM")
            themePrefs.edit().putString("mode", themeMode).apply()

            val firstDay = settings.optInt("firstDayOfWeek", 1)
            appPrefs.edit().putInt("first_day_of_week", firstDay).apply()

            // Version 2+ only; older backups leave these settings untouched
            settings.optJSONObject("themePrefs")?.let { jsonToPrefs(it, themePrefs, themeStringKeys, themeBooleanKeys) }
            settings.optJSONObject("appPrefs")?.let { jsonToPrefs(it, appPrefs, appStringKeys, appBooleanKeys) }
        }

        // Drop alarms of the tasks being replaced
        dao.getAllTasks().forEach { AlarmScheduler.cancelTaskAlarm(context, it.id) }

        // Clear and insert (deleteAllTasks cascades to every child table).
        // Parents before children because of foreign keys.
        dao.deleteAllTasks()
        dao.insertTasks(tasks)
        dao.insertSubTasks(subTasks)
        dao.insertCompletions(completions)
        dao.insertSubTaskCompletions(subTaskCompletions)
        dao.insertExceptions(exceptions)
        dao.insertTaskOrdersBackup(orders)

        // Arm alarms for the restored tasks
        AlarmScheduler.rescheduleAll(context)
    }

    // ── SharedPreferences ↔ JSON ──────────────────────────────────────

    private fun prefsToJson(prefs: SharedPreferences, stringKeys: List<String>, booleanKeys: List<String>) =
        JSONObject().apply {
            // A missing key is written as null so import clears it (e.g. no custom color)
            stringKeys.forEach { put(it, prefs.getString(it, null) ?: JSONObject.NULL) }
            booleanKeys.forEach { put(it, prefs.getBoolean(it, false)) }
        }

    private fun jsonToPrefs(j: JSONObject, prefs: SharedPreferences, stringKeys: List<String>, booleanKeys: List<String>) {
        val editor = prefs.edit()
        stringKeys.filter { j.has(it) }.forEach { key ->
            if (j.isNull(key)) editor.remove(key) else editor.putString(key, j.getString(key))
        }
        booleanKeys.filter { j.has(it) }.forEach { key -> editor.putBoolean(key, j.getBoolean(key)) }
        editor.apply()
    }

    // ── JSON ↔ Model helpers ──────────────────────────────────────────

    private fun taskToJson(t: Task) = JSONObject().apply {
        put("id", t.id)
        put("title", t.title)
        put("description", t.description)
        put("date", t.date)
        put("isCompleted", t.isCompleted)
        put("isHighlighted", t.isHighlighted)
        put("iconName", t.iconName ?: JSONObject.NULL)
        put("orderIndex", t.orderIndex)
        put("createdAt", t.createdAt)
        put("taskTimeHour", t.taskTimeHour ?: JSONObject.NULL)
        put("taskTimeMinute", t.taskTimeMinute ?: JSONObject.NULL)
        put("repeatMode", t.repeatMode)
        put("repeatInterval", t.repeatInterval)
        put("repeatDays", t.repeatDays)
        put("endDate", t.endDate ?: JSONObject.NULL)
        put("alertEnabled", t.alertEnabled)
        put("additionalAlerts", t.additionalAlerts)
        put("bgColor", t.bgColor ?: JSONObject.NULL)
        put("bgPattern", t.bgPattern ?: JSONObject.NULL)
    }

    private fun jsonToTask(j: JSONObject) = Task(
        id = j.getInt("id"),
        title = j.getString("title"),
        description = j.optString("description", ""),
        date = j.getLong("date"),
        isCompleted = j.optBoolean("isCompleted", false),
        isHighlighted = j.optBoolean("isHighlighted", false),
        iconName = j.opt("iconName")?.takeIf { it != JSONObject.NULL }?.toString(),
        orderIndex = j.optInt("orderIndex", 0),
        createdAt = j.optLong("createdAt", System.currentTimeMillis()),
        taskTimeHour = j.opt("taskTimeHour")?.takeIf { it != JSONObject.NULL }?.toString()?.toIntOrNull(),
        taskTimeMinute = j.opt("taskTimeMinute")?.takeIf { it != JSONObject.NULL }?.toString()?.toIntOrNull(),
        repeatMode = j.optString("repeatMode", "ONCE"),
        repeatInterval = j.optInt("repeatInterval", 1),
        repeatDays = j.optString("repeatDays", ""),
        endDate = j.opt("endDate")?.takeIf { it != JSONObject.NULL }?.toString()?.toLongOrNull(),
        alertEnabled = j.optBoolean("alertEnabled", false),
        additionalAlerts = j.optString("additionalAlerts", ""),
        bgColor = j.opt("bgColor")?.takeIf { it != JSONObject.NULL }?.toString()?.ifBlank { null },
        bgPattern = j.opt("bgPattern")?.takeIf { it != JSONObject.NULL }?.toString()?.ifBlank { null }
    )

    private fun subTaskToJson(s: SubTask) = JSONObject().apply {
        put("id", s.id)
        put("taskId", s.taskId)
        put("title", s.title)
        put("isCompleted", s.isCompleted)
        put("createdAt", s.createdAt)
    }

    private fun jsonToSubTask(j: JSONObject) = SubTask(
        id = j.getInt("id"),
        taskId = j.getInt("taskId"),
        title = j.getString("title"),
        isCompleted = j.optBoolean("isCompleted", false),
        createdAt = j.optLong("createdAt", System.currentTimeMillis())
    )

    private fun completionToJson(c: TaskCompletion) = JSONObject().apply {
        put("taskId", c.taskId)
        put("dateMillis", c.dateMillis)
    }

    private fun jsonToCompletion(j: JSONObject) = TaskCompletion(
        taskId = j.getInt("taskId"),
        dateMillis = j.getLong("dateMillis")
    )

    private fun orderToJson(o: com.outlandishomar.acta.data.model.TaskOrder) = JSONObject().apply {
        put("taskId", o.taskId)
        put("dateMillis", o.dateMillis)
        put("orderIndex", o.orderIndex)
    }

    private fun jsonToOrder(j: JSONObject) = com.outlandishomar.acta.data.model.TaskOrder(
        taskId = j.getInt("taskId"),
        dateMillis = j.getLong("dateMillis"),
        orderIndex = j.getInt("orderIndex")
    )

    private fun <T> jsonArrayToList(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { mapper(arr.getJSONObject(it)) }
    }
}
