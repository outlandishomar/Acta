package com.outlandishomar.acta.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outlandishomar.acta.data.AppSettings
import com.outlandishomar.acta.data.TaskStyle
import com.outlandishomar.acta.data.saveTaskStyle
import com.outlandishomar.acta.ui.theme.*

/**
 * Task Style picker (Appearance screen): two mini phone mockups, Minimal and Expressive.
 * Tapping one saves it right away. Switching never touches the tasks' stored
 * bgColor / bgPattern, so Expressive choices come back intact.
 */
@Composable
fun TaskStylePicker(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val selected = AppSettings.taskStyle
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
    ) {
        TaskStyle.entries.forEach { style ->
            PhonePreviewOption(
                style = style,
                isSelected = selected == style,
                onClick = { if (style != AppSettings.taskStyle) saveTaskStyle(context, style) },
                // Compact fixed width keeps the mockups proportional and centered in the Appearance scroll
                modifier = Modifier.width(124.dp)
            )
        }
    }
}

private val selectionSpring = spring<Dp>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)

@Composable
private fun PhonePreviewOption(
    style: TaskStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val frameShape = RoundedCornerShape(22.dp)
    val borderWidth by animateDpAsState(if (isSelected) 2.dp else 1.dp, selectionSpring, label = "frameBorder")
    val borderColor by animateColorAsState(
        if (isSelected) Blue500 else Divider.copy(alpha = 0.25f),
        label = "frameBorderColor"
    )
    val labelColor by animateColorAsState(if (isSelected) Blue500 else TextSecondary, label = "labelColor")
    val pillWidth by animateDpAsState(if (isSelected) 18.dp else 0.dp, selectionSpring, label = "pillWidth")
    val pillAlpha by animateFloatAsState(if (isSelected) 1f else 0f, label = "pillAlpha")

    Column(
        modifier = modifier.appleClickable(onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.56f)
                .clip(frameShape)
                .background(White)
                .border(borderWidth, borderColor, frameShape)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                MockTopBar()
                Spacer(Modifier.height(8.dp))
                if (style == TaskStyle.MINIMAL) MinimalMockList() else ExpressiveMockList()
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = style.displayName,
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = labelColor
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .height(4.dp)
                .width(pillWidth)
                .clip(CircleShape)
                .background(Blue500.copy(alpha = pillAlpha))
        )
    }
}

/** Header strip with a title bar and a tiny week row, like the real Home screen. */
@Composable
private fun MockTopBar() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBackground)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        MockLine(width = 44.dp, height = 6.dp, color = TextPrimary.copy(alpha = 0.85f))
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(7) { i ->
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i == 3) Blue500.copy(alpha = 0.7f) else TextSecondary.copy(alpha = 0.25f))
                )
            }
        }
    }
}

@Composable
private fun MinimalMockList() {
    Column(modifier = Modifier.fillMaxWidth()) {
        MockTaskRow(lineWidth = 0.7f, checked = true, contentColor = TextPrimary, horizontalPadding = 10.dp)
        MockTaskRow(lineWidth = 0.55f, contentColor = TextPrimary, horizontalPadding = 10.dp)
        MockSubtaskTree(contentColor = TextPrimary, startPadding = 10.dp)
        MockTaskRow(lineWidth = 0.62f, contentColor = TextPrimary, horizontalPadding = 10.dp)
    }
}

@Composable
private fun ExpressiveMockList() {
    // Real swatches so the preview matches what Expressive cards look like on this theme
    val defaultSwatch = rememberTaskSwatch(null)
    val accentSwatch = rememberTaskSwatch("sky")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        MockCard(defaultSwatch) {
            MockTaskRow(lineWidth = 0.7f, checked = true, contentColor = defaultSwatch.textPrimary, horizontalPadding = 6.dp)
        }
        MockCard(accentSwatch, withPattern = true) {
            MockTaskRow(lineWidth = 0.55f, contentColor = accentSwatch.textPrimary, horizontalPadding = 6.dp)
            MockSubtaskTree(contentColor = accentSwatch.textPrimary, startPadding = 6.dp)
        }
        MockCard(defaultSwatch) {
            MockTaskRow(lineWidth = 0.62f, contentColor = defaultSwatch.textPrimary, horizontalPadding = 6.dp)
        }
    }
}

@Composable
private fun MockCard(
    swatch: TaskColorSwatch,
    withPattern: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    val ink = swatch.patternInk
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(swatch.sheenBrush())
            .then(
                if (withPattern) Modifier.drawBehind {
                    // Tiny dot stencil standing in for the tiled patterns
                    val step = 7.dp.toPx()
                    val r = 0.9.dp.toPx()
                    var y = step / 2
                    var row = 0
                    while (y < size.height) {
                        var x = if (row % 2 == 0) step / 2 else step
                        while (x < size.width) {
                            drawCircle(ink, r, Offset(x, y))
                            x += step
                        }
                        y += step
                        row++
                    }
                } else Modifier
            )
            .border(0.75.dp, swatch.outline, shape)
            .padding(vertical = 2.dp),
        content = content
    )
}

@Composable
private fun MockTaskRow(
    lineWidth: Float,
    contentColor: Color,
    horizontalPadding: Dp,
    checked: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MockCheckbox(size = 9.dp, checked = checked, color = contentColor)
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(lineWidth)
                .height(4.dp)
                .clip(CircleShape)
                .background(contentColor.copy(alpha = if (checked) 0.25f else 0.55f))
        )
    }
}

/** Two subtasks hanging off a vertical connector, like the real subtask tree. */
@Composable
private fun MockSubtaskTree(contentColor: Color, startPadding: Dp) {
    val lineColor = contentColor.copy(alpha = 0.35f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .drawBehind {
                val x = startPadding.toPx() + 4.5.dp.toPx()
                val stroke = 0.75.dp.toPx()
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height - 8.dp.toPx()), stroke)
            }
    ) {
        listOf(0.4f, 0.32f).forEach { w ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = startPadding + 4.5.dp, top = 3.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(6.dp)
                        .height(0.75.dp)
                        .background(lineColor)
                )
                MockCheckbox(size = 7.dp, checked = false, color = contentColor)
                Spacer(Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(w)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.4f))
                )
            }
        }
    }
}

@Composable
private fun MockCheckbox(size: Dp, checked: Boolean, color: Color) {
    val shape = RoundedCornerShape(size * 0.3f)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .then(
                if (checked) Modifier.background(color.copy(alpha = 0.45f))
                else Modifier.drawBehind {
                    drawRoundRect(
                        color = color.copy(alpha = 0.6f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(this.size.minDimension * 0.3f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            )
    )
}

@Composable
private fun MockLine(width: Dp, height: Dp, color: Color) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(CircleShape)
            .background(color)
    )
}

