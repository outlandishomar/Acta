package com.outlandishomar.acta.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

var Blue500        by mutableStateOf(Color(0xFF1E1E1E))
var Blue100        by mutableStateOf(Color(0xFFBBDEFB))
var Blue50         by mutableStateOf(Color(0xFFE3F2FD))
var White          by mutableStateOf(Color(0xFFD1D1D1))
var Grey50         by mutableStateOf(Color(0xFFFAFAFA))
var Grey100        by mutableStateOf(Color(0xFFDCDCE0))
var TextPrimary    by mutableStateOf(Color(0xFF212121))
var TextSecondary  by mutableStateOf(Color(0xFF757575))
var TextDisabled   by mutableStateOf(Color(0xFFBDBDBD))
var Divider        by mutableStateOf(Color(0xFF1E1E1E))
var Completed      by mutableStateOf(Color(0xFFBDBDBD))
var AvatarGrey     by mutableStateOf(Color(0xFFE0E0E0))
var Red500         by mutableStateOf(Color(0xFFE63946))

var TopBarBackground    by mutableStateOf(Color(0xFFD1D1D1))
var BottomBarBackground by mutableStateOf(Color(0xFFD1D1D1))

fun Color.calculateLuminance(): Float {
    return 0.299f * red + 0.587f * green + 0.114f * blue
}

fun parseHexColor(hexStr: String): Color? {
    return try {
        val cleanHex = hexStr.trim().removePrefix("#")
        val colorInt = when (cleanHex.length) {
            6 -> android.graphics.Color.parseColor("#FF$cleanHex")
            8 -> android.graphics.Color.parseColor("#$cleanHex")
            3 -> {
                val expanded = cleanHex.map { "$it$it" }.joinToString("")
                android.graphics.Color.parseColor("#FF$expanded")
            }
            else -> null
        }
        colorInt?.let { Color(it) }
    } catch (e: Exception) {
        null
    }
}

fun updateThemeColors(context: Context, mode: String, isSystemDark: Boolean) {
    var isDark = when (mode) {
        "DARK" -> true
        "LIGHT", "ROSY_TAUPE", "SEASHELL", "DUST_GREY", "SILVER", "ASH_GREY" -> false
        else -> isSystemDark
    }

    when (mode) {
        "ROSY_TAUPE" -> {
            Blue500        = Color(0xFF1E1E1E)
            White          = Color(0xFFC89F9C)
            Grey100        = Color(0xFFD8B2AF)
            Grey50         = Color(0xFFDFC0BD)
            TextPrimary    = Color(0xFF1E1E1E)
            TextSecondary  = Color(0xFF5A4341)
            TextDisabled   = Color(0xFF8A6E6C)
            Divider        = Color(0xFF1E1E1E).copy(alpha = 0.2f)
            Completed      = Color(0xFF8A6E6C)
            AvatarGrey     = Color(0xFFDFC0BD)
            TopBarBackground    = Color(0xFFB58A87)
            BottomBarBackground = Color(0xFFD9B6B3)
            isDark = false
        }
        "DUST_GREY" -> {
            Blue500        = Color(0xFF1E1E1E)
            White          = Color(0xFFD1D1D1)
            Grey100        = Color(0xFFDCDCE0)
            Grey50         = Color(0xFFFAFAFA)
            TextPrimary    = Color(0xFF212121)
            TextSecondary  = Color(0xFF757575)
            TextDisabled   = Color(0xFFBDBDBD)
            Divider        = Color(0xFF1E1E1E)
            Completed      = Color(0xFFBDBDBD)
            AvatarGrey     = Color(0xFFE0E0E0)
            Red500         = Color(0xFFE63946)
            TopBarBackground    = Color(0xFFBEBEBE)
            BottomBarBackground = Color(0xFFE4E4E6)
            isDark = false
        }
        "SILVER" -> {
            Blue500        = Color(0xFF212121)
            White          = Color(0xFFB0BBBF)
            Grey100        = Color(0xFFC0CBCE)
            Grey50         = Color(0xFFCCD6D9)
            TextPrimary    = Color(0xFF212121)
            TextSecondary  = Color(0xFF4F575B)
            TextDisabled   = Color(0xFF7C8589)
            Divider        = Color(0xFF212121).copy(alpha = 0.2f)
            Completed      = Color(0xFF7C8589)
            AvatarGrey     = Color(0xFFCCD6D9)
            TopBarBackground    = Color(0xFF9CA8AC)
            BottomBarBackground = Color(0xFFC5CFD2)
            isDark = false
        }
        "ASH_GREY" -> {
            Blue500        = Color(0xFF212121)
            White          = Color(0xFFA1A499)
            Grey100        = Color(0xFFB1B4A9)
            Grey50         = Color(0xFFBDBFA6)
            TextPrimary    = Color(0xFF212121)
            TextSecondary  = Color(0xFF4A4D43)
            TextDisabled   = Color(0xFF75786E)
            Divider        = Color(0xFF212121).copy(alpha = 0.2f)
            Completed      = Color(0xFF75786E)
            AvatarGrey     = Color(0xFFBDBFA6)
            TopBarBackground    = Color(0xFF8E9186)
            BottomBarBackground = Color(0xFFB5B8AE)
            isDark = false
        }
        "SEASHELL" -> {
            Blue500        = Color(0xFF212121)
            White          = Color(0xFFEEE2DF)
            Grey100        = Color(0xFFF8EFEF)
            Grey50         = Color(0xFFFAF3F3)
            TextPrimary    = Color(0xFF212121)
            TextSecondary  = Color(0xFF6E6462)
            TextDisabled   = Color(0xFFA09694)
            Divider        = Color(0xFF212121).copy(alpha = 0.2f)
            Completed      = Color(0xFFA09694)
            AvatarGrey     = Color(0xFFF8EFEF)
            TopBarBackground    = Color(0xFFDDD0CC)
            BottomBarBackground = Color(0xFFF8F1EF)
            isDark = false
        }
        else -> {
            if (isDark) {
                Blue500        = Color(0xFFE0E0E0)
                Blue100        = Color(0xFF454548)
                Blue50         = Color(0xFF2C2C2E)
                White          = Color(0xFF343436)
                Grey50         = Color(0xFF404043)
                Grey100        = Color(0xFF444447)
                TextPrimary    = Color(0xFFF2F2F7)
                TextSecondary  = Color(0xFFAEAEB2)
                TextDisabled   = Color(0xFF757575)
                Divider        = Color(0xFF454548)
                Completed      = Color(0xFF757575)
                AvatarGrey     = Color(0xFF444447)
                Red500         = Color(0xFFE63946)
                TopBarBackground    = Color(0xFF1C1C1E)
                BottomBarBackground = Color(0xFF4D4D4D)
            } else {
                Blue500        = Color(0xFF212121)
                White          = Color(0xFFEEE2DF)
                Grey100        = Color(0xFFF8EFEF)
                Grey50         = Color(0xFFFAF3F3)
                TextPrimary    = Color(0xFF212121)
                TextSecondary  = Color(0xFF6E6462)
                TextDisabled   = Color(0xFFA09694)
                Divider        = Color(0xFF212121).copy(alpha = 0.2f)
                Completed      = Color(0xFFA09694)
                AvatarGrey     = Color(0xFFF8EFEF)
                TopBarBackground    = Color(0xFFDDD0CC)
                BottomBarBackground = Color(0xFFF8F1EF)
            }
        }
    }

    val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
    val customPrimary = prefs.getString("custom_primary", null)
    val customSecondary = prefs.getString("custom_secondary", null)

    if (!customPrimary.isNullOrBlank()) {
        parseHexColor(customPrimary)?.let { color ->
            White = color
            TopBarBackground = color
            BottomBarBackground = color

            val bgLuminance = color.calculateLuminance()
            val isCustomDark = bgLuminance <= 0.5f
            isDark = isCustomDark

            if (isCustomDark) {
                // Dark background custom theme (opaque tonal surfaces prevent shadow bleed-through):
                TextPrimary = Color(0xFFFFFFFF)
                TextSecondary = Color(0xFFAAAAAA)
                TextDisabled = Color(0xFF757575)
                Completed = Color(0xFF757575)
                Divider = Color(0xFFFFFFFF).copy(alpha = 0.15f)
                Grey50 = lerp(color, Color.White, 0.08f)
                Grey100 = lerp(color, Color.White, 0.14f)
                AvatarGrey = lerp(color, Color.White, 0.16f)
                if (customSecondary.isNullOrBlank()) {
                    Blue500 = Color(0xFFE0E0E0)
                }
            } else {
                // Light background custom theme (opaque tonal surfaces prevent shadow bleed-through):
                TextPrimary = Color(0xFF1E1E1E)
                TextSecondary = Color(0xFF555555)
                TextDisabled = Color(0xFF888888)
                Completed = Color(0xFF888888)
                Divider = Color(0xFF000000).copy(alpha = 0.15f)
                val useDarkTint = bgLuminance > 0.85f
                Grey50 = if (useDarkTint) lerp(color, Color.Black, 0.05f) else lerp(color, Color.White, 0.28f)
                Grey100 = if (useDarkTint) lerp(color, Color.Black, 0.09f) else lerp(color, Color.White, 0.20f)
                AvatarGrey = if (useDarkTint) lerp(color, Color.Black, 0.10f) else lerp(color, Color.White, 0.26f)
                if (customSecondary.isNullOrBlank()) {
                    Blue500 = Color(0xFF1E1E1E)
                }
            }
        }
    }

    val useDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        prefs.getBoolean("dynamic_color_enabled", false)
    ThemeState.isDynamicColorEnabled = useDynamicColor

    if (useDynamicColor) {
        val dynamicScheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        Blue500 = dynamicScheme.primary
        Blue100 = dynamicScheme.primaryContainer
        Blue50  = dynamicScheme.secondaryContainer
    } else if (!customSecondary.isNullOrBlank()) {
        parseHexColor(customSecondary)?.let { color ->
            Blue500 = color
        }
    }

    ThemeState.isThemeDark = isDark
}