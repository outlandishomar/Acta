package com.outlandishomar.acta.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.outlandishomar.acta.data.AppSettings
import com.outlandishomar.acta.ui.theme.Blue500
import com.outlandishomar.acta.ui.theme.Divider
import com.outlandishomar.acta.ui.theme.TextPrimary
import com.outlandishomar.acta.ui.theme.TextSecondary
import com.outlandishomar.acta.ui.theme.White
import com.outlandishomar.acta.ui.theme.calculateLuminance
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private enum class CalendarPickerMode {
    DAYS,
    YEARS,
    MONTHS
}

@Composable
fun ActaDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    yearRange: IntRange = (LocalDate.now().year - 10)..(LocalDate.now().year + 10),
    maxDate: LocalDate? = null
) {
    val today = remember { LocalDate.now() }
    val clampedInitial = remember(initialDate, maxDate) {
        if (maxDate != null && initialDate.isAfter(maxDate)) maxDate else initialDate
    }

    var selectedDate by remember { mutableStateOf(clampedInitial) }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(clampedInitial)) }
    var pendingYear by remember { mutableIntStateOf(clampedInitial.year) }
    var mode by remember { mutableStateOf(CalendarPickerMode.DAYS) }

    val selectedContentColor = if (Blue500.calculateLuminance() <= 0.5f) {
        Color.White
    } else {
        Color(0xFF1E1E1E)
    }

    val headerDateText = remember(selectedDate) {
        selectedDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()))
    }
    val monthYearLabel = remember(displayedMonth) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }

    val firstDayOfWeek = AppSettings.firstDayOfWeek
    val daysOfWeekOrdered = remember(firstDayOfWeek) {
        val all = DayOfWeek.values()
        val startIdx = all.indexOf(firstDayOfWeek)
        (0 until 7).map { all[(startIdx + it) % 7] }
    }

    val yearsList = remember(yearRange) { yearRange.toList() }
    val monthsList = remember { Month.values().toList() }

    val canGoPrevMonth = remember(displayedMonth, yearRange) {
        displayedMonth.minusMonths(1).year >= yearRange.first
    }
    val canGoNextMonth = remember(displayedMonth, yearRange, maxDate) {
        val next = displayedMonth.plusMonths(1)
        val withinRange = next.year <= yearRange.last
        val withinMax = maxDate == null || !next.isAfter(YearMonth.from(maxDate))
        withinRange && withinMax
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = White,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // --- Header ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 14.dp)
                ) {
                    Text(
                        text = "Select date",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = headerDateText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                HorizontalDivider(color = Divider, thickness = 0.75.dp)

                // --- Mode / Month Navigation Bar ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val navLabel = when (mode) {
                        CalendarPickerMode.DAYS -> monthYearLabel
                        CalendarPickerMode.YEARS -> monthYearLabel
                        CalendarPickerMode.MONTHS -> pendingYear.toString()
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                mode = when (mode) {
                                    CalendarPickerMode.DAYS -> {
                                        pendingYear = displayedMonth.year
                                        CalendarPickerMode.YEARS
                                    }
                                    CalendarPickerMode.YEARS -> CalendarPickerMode.DAYS
                                    CalendarPickerMode.MONTHS -> CalendarPickerMode.YEARS
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = navLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (mode == CalendarPickerMode.DAYS) {
                                Icons.Filled.ArrowDropDown
                            } else {
                                Icons.Filled.ArrowDropUp
                            },
                            contentDescription = "Switch view",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (mode == CalendarPickerMode.DAYS) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (canGoPrevMonth) {
                                        displayedMonth = displayedMonth.minusMonths(1)
                                    }
                                },
                                enabled = canGoPrevMonth,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronLeft,
                                    contentDescription = "Previous month",
                                    tint = if (canGoPrevMonth) TextPrimary else TextSecondary.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (canGoNextMonth) {
                                        displayedMonth = displayedMonth.plusMonths(1)
                                    }
                                },
                                enabled = canGoNextMonth,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = "Next month",
                                    tint = if (canGoNextMonth) TextPrimary else TextSecondary.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }

                // --- Body (Fixed Height for Smooth Transitions) ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(292.dp)
                        .padding(horizontal = 12.dp)
                ) {
                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "CalendarPickerMode"
                    ) { currentMode ->
                        when (currentMode) {
                            CalendarPickerMode.DAYS -> {
                                DaysCalendarGrid(
                                    displayedMonth = displayedMonth,
                                    selectedDate = selectedDate,
                                    today = today,
                                    maxDate = maxDate,
                                    daysOfWeekOrdered = daysOfWeekOrdered,
                                    selectedContentColor = selectedContentColor,
                                    onDayClick = { date -> selectedDate = date }
                                )
                            }

                            CalendarPickerMode.YEARS -> {
                                YearsCalendarGrid(
                                    years = yearsList,
                                    selectedYear = displayedMonth.year,
                                    currentYear = today.year,
                                    selectedContentColor = selectedContentColor,
                                    onYearClick = { year ->
                                        pendingYear = year
                                        mode = CalendarPickerMode.MONTHS
                                    }
                                )
                            }

                            CalendarPickerMode.MONTHS -> {
                                MonthsCalendarGrid(
                                    months = monthsList,
                                    pendingYear = pendingYear,
                                    displayedMonth = displayedMonth,
                                    today = today,
                                    maxDate = maxDate,
                                    selectedContentColor = selectedContentColor,
                                    onMonthClick = { month ->
                                        displayedMonth = YearMonth.of(pendingYear, month)
                                        mode = CalendarPickerMode.DAYS
                                    }
                                )
                            }
                        }
                    }
                }

                // --- Footer Buttons ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { onDateSelected(selectedDate) }) {
                        Text(
                            text = "OK",
                            color = Blue500,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DaysCalendarGrid(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    maxDate: LocalDate?,
    daysOfWeekOrdered: List<DayOfWeek>,
    selectedContentColor: Color,
    onDayClick: (LocalDate) -> Unit
) {
    val firstOfMonth = displayedMonth.atDay(1)
    val leadingBlanks = (firstOfMonth.dayOfWeek.value - daysOfWeekOrdered.first().value + 7) % 7
    val daysInMonth = displayedMonth.lengthOfMonth()
    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 4.dp)
    ) {
        // Weekday headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            daysOfWeekOrdered.forEach { dow ->
                Text(
                    text = dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Day rows
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - leadingBlanks + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNum in 1..daysInMonth) {
                                val date = displayedMonth.atDay(dayNum)
                                val isSelected = date == selectedDate
                                val isToday = date == today
                                val isEnabled = maxDate == null || !date.isAfter(maxDate)

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .then(
                                            when {
                                                isSelected -> Modifier.background(Blue500)
                                                isToday -> Modifier.border(1.dp, Blue500, CircleShape)
                                                else -> Modifier
                                            }
                                        )
                                        .then(
                                            if (isEnabled) {
                                                Modifier.clickable { onDayClick(date) }
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> selectedContentColor
                                            !isEnabled -> TextSecondary.copy(alpha = 0.35f)
                                            isToday -> Blue500
                                            else -> TextPrimary
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearsCalendarGrid(
    years: List<Int>,
    selectedYear: Int,
    currentYear: Int,
    selectedContentColor: Color,
    onYearClick: (Int) -> Unit
) {
    val selectedIndex = remember(years, selectedYear) {
        years.indexOf(selectedYear).coerceAtLeast(0)
    }
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = (selectedIndex - 6).coerceAtLeast(0)
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        contentPadding = PaddingValues(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(years) { year ->
            val isSelected = year == selectedYear
            val isCurrent = year == currentYear
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .then(
                        if (isSelected) Modifier.background(Blue500)
                        else Modifier
                    )
                    .clickable { onYearClick(year) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = year.toString(),
                    fontSize = 15.sp,
                    fontWeight = if (isSelected || isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        isSelected -> selectedContentColor
                        isCurrent -> Blue500
                        else -> TextPrimary
                    }
                )
            }
        }
    }
}

@Composable
private fun MonthsCalendarGrid(
    months: List<Month>,
    pendingYear: Int,
    displayedMonth: YearMonth,
    today: LocalDate,
    maxDate: LocalDate?,
    selectedContentColor: Color,
    onMonthClick: (Month) -> Unit
) {
    val maxYearMonth = remember(maxDate) { maxDate?.let { YearMonth.from(it) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        months.chunked(3).forEach { rowMonths ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowMonths.forEach { month ->
                    val ym = YearMonth.of(pendingYear, month)
                    val isSelected = ym == displayedMonth
                    val isCurrent = pendingYear == today.year && month == today.month
                    val isEnabled = maxYearMonth == null || !ym.isAfter(maxYearMonth)
                    val label = month.getDisplayName(TextStyle.SHORT, Locale.getDefault())

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .then(
                                if (isSelected && isEnabled) Modifier.background(Blue500)
                                else Modifier
                            )
                            .then(
                                if (isEnabled) {
                                    Modifier.clickable { onMonthClick(month) }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected || isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                isSelected && isEnabled -> selectedContentColor
                                !isEnabled -> TextSecondary.copy(alpha = 0.35f)
                                isCurrent -> Blue500
                                else -> TextPrimary
                            }
                        )
                    }
                }
            }
        }
    }
}
