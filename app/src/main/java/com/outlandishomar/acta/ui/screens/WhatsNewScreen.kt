package com.outlandishomar.acta.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outlandishomar.acta.ui.theme.Blue500
import com.outlandishomar.acta.ui.theme.Divider
import com.outlandishomar.acta.ui.theme.GoogleSansFlexHeader
import com.outlandishomar.acta.ui.theme.InterText
import com.outlandishomar.acta.ui.theme.TextPrimary
import com.outlandishomar.acta.ui.theme.TextSecondary
import com.outlandishomar.acta.ui.theme.ThemeState
import com.outlandishomar.acta.ui.theme.TopBarBackground
import com.outlandishomar.acta.ui.theme.calculateLuminance

private enum class ChangelogBadgeType(val label: String) {
    NEW("New"),
    IMPROVED("Improved"),
    FIXED("Fixed")
}

private data class ChangelogEntry(
    val title: String,
    val badge: ChangelogBadgeType,
    val description: String
)

private data class ChangelogRelease(
    val version: String,
    val dateLabel: String,
    val initiallyExpanded: Boolean = false,
    val entries: List<ChangelogEntry>
)

private val changelogReleases = listOf(
    ChangelogRelease(
        version = "3.2",
        dateLabel = "December 2026",
        initiallyExpanded = true,
        entries = listOf(
            ChangelogEntry(
                title = "Dynamic Color",
                badge = ChangelogBadgeType.NEW,
                description = "Follow your device wallpaper accent color on Android 12+."
            ),
            ChangelogEntry(
                title = "Year–Month–Day calendar picker",
                badge = ChangelogBadgeType.NEW,
                description = "Pick a year, then choose the month and day."
            ),
            ChangelogEntry(
                title = "Updated icons",
                badge = ChangelogBadgeType.IMPROVED,
                description = "Refreshed the Tasks tab, What's new?, and About icons."
            ),
            ChangelogEntry(
                title = "Header & profile polish",
                badge = ChangelogBadgeType.IMPROVED,
                description = "Cleaner Tasks header, birthday greeting, and Settings profile card."
            ),
            ChangelogEntry(
                title = "Subtask button color",
                badge = ChangelogBadgeType.IMPROVED,
                description = "Matches your active accent color when adding tasks."
            ),
            ChangelogEntry(
                title = "Birthday date picker",
                badge = ChangelogBadgeType.FIXED,
                description = "Opens on the current year by default."
            ),
            ChangelogEntry(
                title = "Color picker shade slider",
                badge = ChangelogBadgeType.FIXED,
                description = "Fixed horizontal dragging on the shade bar."
            )
        )
    ),
    ChangelogRelease(
        version = "3.1",
        dateLabel = "December 2026",
        initiallyExpanded = false,
        entries = listOf(
            ChangelogEntry(
                title = "Task Style (Minimal & Expressive)",
                badge = ChangelogBadgeType.NEW,
                description = "Switch between Minimal flat lists and Expressive rounded task cards with 10 custom colors and 25 background patterns across your lists, pop-ups, and widget."
            ),
            ChangelogEntry(
                title = "New app icon & logo",
                badge = ChangelogBadgeType.NEW,
                description = "Refreshed Acta's identity with a cleaner, unified app icon and in-app logo."
            ),
            ChangelogEntry(
                title = "New header typography",
                badge = ChangelogBadgeType.NEW,
                description = "Added Google Sans Flex for main screen headers across Tasks, Inbox, and Settings."
            ),
            ChangelogEntry(
                title = "Strict 100% offline privacy",
                badge = ChangelogBadgeType.IMPROVED,
                description = "Disabled Android Cloud Auto Backup so your data never leaves your device or syncs to Google Drive."
            ),
            ChangelogEntry(
                title = "Complete offline backup & restore",
                badge = ChangelogBadgeType.FIXED,
                description = "Backups now include your profile (name & birthday), custom themes, hide settings, subtask completions, repeating exceptions, task style, and task backgrounds."
            ),
            ChangelogEntry(
                title = "Alarms & recurring reminders",
                badge = ChangelogBadgeType.FIXED,
                description = "Fixed scheduled reminders so they reliably survive device reboots and re-arm properly for repeating tasks."
            )
        )
    ),
    ChangelogRelease(
        version = "3.0",
        dateLabel = "December 2026",
        initiallyExpanded = false,
        entries = listOf(
            ChangelogEntry(
                title = "Widget system overhaul",
                badge = ChangelogBadgeType.IMPROVED,
                description = "Redesigned the home screen widget and quick capture window with support for task icons, times, notification bells, repeat indicators, and inline Advanced scheduling."
            ),
            ChangelogEntry(
                title = "Task icons",
                badge = ChangelogBadgeType.NEW,
                description = "You can now assign custom icons to your tasks from 10 organized categories that automatically adapt to your selected theme."
            ),
            ChangelogEntry(
                title = "Braille art backgrounds",
                badge = ChangelogBadgeType.NEW,
                description = "Added customizable Braille art backgrounds so you can personalize your Settings and workspace look."
            ),
            ChangelogEntry(
                title = "Drag to delete",
                badge = ChangelogBadgeType.NEW,
                description = "Press and hold any task and drag it down to the bottom bar to quickly delete it with visual feedback."
            )
        )
    ),
    ChangelogRelease(
        version = "2.2",
        dateLabel = "November 2026",
        initiallyExpanded = false,
        entries = listOf(
            ChangelogEntry(
                title = "Theme colors & visual polish",
                badge = ChangelogBadgeType.IMPROVED,
                description = "Refined color palettes across light, dark, and custom themes with smoother transitions and contrast adjustments."
            )
        )
    ),
    ChangelogRelease(
        version = "2.1",
        dateLabel = "October 2026",
        initiallyExpanded = false,
        entries = listOf(
            ChangelogEntry(
                title = "Privacy & backup tools",
                badge = ChangelogBadgeType.NEW,
                description = "Added offline backup export/import, App Lock security options, and controls to hide sensitive task groups."
            )
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewScreen(onBackClick: () -> Unit) {
    val isDark = ThemeState.isThemeDark || TopBarBackground.calculateLuminance() <= 0.5f
    val circleButtonBg = if (isDark) {
        lerp(TopBarBackground, Color.White, 0.12f)
    } else {
        lerp(TopBarBackground, Color.Black, 0.08f)
    }

    Scaffold(
        containerColor = TopBarBackground,
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "What's new?",
                            color = TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GoogleSansFlexHeader
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    Spacer(modifier = Modifier.width(48.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TopBarBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            changelogReleases.forEach { release ->
                ReleaseSection(
                    release = release,
                    isDark = isDark,
                    circleButtonBg = circleButtonBg
                )
                HorizontalDivider(color = Divider.copy(alpha = 0.35f), thickness = 1.dp)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ReleaseSection(
    release: ChangelogRelease,
    isDark: Boolean,
    circleButtonBg: Color
) {
    var expanded by remember(release.version) { mutableStateOf(release.initiallyExpanded) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { expanded = !expanded }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = release.version,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = InterText,
                    color = Blue500
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = release.dateLabel,
                    fontSize = 13.5.sp,
                    fontFamily = InterText,
                    color = TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(circleButtonBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = Blue500,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp, end = 20.dp, bottom = 10.dp)
            ) {
                release.entries.forEachIndexed { index, entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = entry.title,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = InterText,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ChangelogBadgePill(type = entry.badge, isDark = isDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = entry.description,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = InterText,
                            color = TextSecondary
                        )
                    }
                    if (index < release.entries.lastIndex) {
                        HorizontalDivider(
                            color = Divider.copy(alpha = 0.25f),
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangelogBadgePill(type: ChangelogBadgeType, isDark: Boolean) {
    val (bgColor, contentColor) = when (type) {
        ChangelogBadgeType.NEW -> Color(0xFF4CAF50) to Color.White
        ChangelogBadgeType.IMPROVED -> Color(0xFF2196F3) to Color.White
        ChangelogBadgeType.FIXED -> if (isDark) {
            Color(0xFF2C2C2E) to Color(0xFFE5E5EA)
        } else {
            Color(0xFFE5E5EA) to Color(0xFF2C2C2E)
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = type.label,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = InterText,
            color = contentColor
        )
    }
}
