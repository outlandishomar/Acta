package com.outlandishomar.acta.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeState {
    var currentThemeMode by mutableStateOf("SYSTEM") // LIGHT, DARK, SYSTEM
    var isThemeDark by mutableStateOf(false)
    var isDynamicColorEnabled by mutableStateOf(false)
}

fun applyThemeMode(context: Context, isSystemDark: Boolean) {
    val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
    var savedMode = prefs.getString("mode", "SYSTEM") ?: "SYSTEM"
    if (savedMode == "GREY") {
        savedMode = "DARK"
        prefs.edit().putString("mode", "DARK").apply()
    }
    ThemeState.currentThemeMode = savedMode
    ThemeState.isDynamicColorEnabled =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        prefs.getBoolean("dynamic_color_enabled", false)

    updateThemeColors(context, savedMode, isSystemDark)
}

fun saveThemeMode(context: Context, mode: String, isSystemDark: Boolean) {
    context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit().putString("mode", mode).apply()
    ThemeState.currentThemeMode = mode

    updateThemeColors(context, mode, isSystemDark)
}

fun saveDynamicColorEnabled(context: Context, enabled: Boolean, isSystemDark: Boolean) {
    val effectiveEnabled = enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("dynamic_color_enabled", effectiveEnabled)
        .apply()
    ThemeState.isDynamicColorEnabled = effectiveEnabled

    updateThemeColors(context, ThemeState.currentThemeMode, isSystemDark)
}
