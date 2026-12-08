package com.outlandishomar.acta.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ColorFilter as AndroidColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outlandishomar.acta.ui.theme.Blue500
import com.outlandishomar.acta.ui.theme.InterText
import com.outlandishomar.acta.ui.theme.TextDisabled
import com.outlandishomar.acta.ui.theme.TextPrimary
import com.outlandishomar.acta.ui.theme.TextSecondary
import com.outlandishomar.acta.ui.theme.ThemeState
import com.outlandishomar.acta.ui.theme.White
import com.outlandishomar.acta.ui.theme.calculateLuminance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/** Rounded card shape matching keepIT's `NoteCardShape` (18dp). */
val TaskCardShape = RoundedCornerShape(18.dp)

@Immutable
data class TaskColorSwatch(
    val key: String,
    val label: String,
    val bg: Color,
    val border: Color,
    val isDark: Boolean,
    val isDefault: Boolean = key == "default"
) {
    // Matte fill: only a whisper of gradient so cards feel soft and tactile, not glossy
    val topColor: Color
        get() = if (isDark) bg else bg.mixSrgb(Color.White, 0.18f)

    val bottomColor: Color
        get() = if (isDark) bg.mixSrgb(Color.Black, 0.04f) else bg

    // Calm stencils: ~45% ink on colored cards, barely-there on default cards
    val patternInk: Color
        get() = if (isDefault) {
            if (isDark) Color.White.copy(alpha = 0.055f) else Color.Black.copy(alpha = 0.055f)
        } else {
            border.copy(alpha = 0.45f)
        }

    /**
     * Outer card border (cards, chips, widget windows): ultra-subtle so cards never glow.
     * Pickers keep using the full [border].
     */
    val outline: Color
        get() = if (isDefault) {
            if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.06f)
        } else {
            border.copy(alpha = 0.30f)
        }

    val textPrimary: Color
        get() = if (isDefault) TextPrimary else if (isDark) Color(0xFFECECEE) else Color(0xFF18181B)

    val textSecondary: Color
        get() = if (isDefault) TextSecondary else if (isDark) Color(0xFFC4C4CE) else Color(0xFF4A4A55)

    val textDisabled: Color
        get() = if (isDefault) TextDisabled else textSecondary.copy(alpha = 0.62f)

    fun sheenBrush(): Brush =
        Brush.verticalGradient(0f to topColor, 0.55f to bg, 1f to bottomColor)
}

fun Color.mixSrgb(other: Color, fraction: Float): Color = Color(
    red = (red + (other.red - red) * fraction).coerceIn(0f, 1f),
    green = (green + (other.green - green) * fraction).coerceIn(0f, 1f),
    blue = (blue + (other.blue - blue) * fraction).coerceIn(0f, 1f),
    alpha = (alpha + (other.alpha - alpha) * fraction).coerceIn(0f, 1f)
)

/**
 * Exact 10-swatch keepIT palette (`KeepItPalette.Dim` for dark themes, `KeepItPalette.Light` for light themes),
 * with `"default"` dynamically derived from [baseSurface] so uncolored cards visibly lift off any built-in or
 * user-picked custom theme color.
 */
object TaskBackgrounds {
    private const val FOLDER = "backgrounds"

    data class PatternEntry(val name: String, val file: String) {
        val label: String
            get() = name.replace('-', ' ').replaceFirstChar { it.uppercaseChar() }
    }

    private val MutedDarkBase = Color(0xFF2A2A2D)

    private val darkNamedSwatches = listOf(
        "rose" to ("Rose" to (Color(0xFF652635) to Color(0xFF7B3444))),
        "coral" to ("Coral" to (Color(0xFF633317) to Color(0xFF7E4728))),
        "amber" to ("Amber" to (Color(0xFF503F0E) to Color(0xFF665114))),
        "sage" to ("Sage" to (Color(0xFF0F4B2D) to Color(0xFF256642))),
        "teal" to ("Teal" to (Color(0xFF104949) to Color(0xFF1A6262))),
        "sky" to ("Sky" to (Color(0xFF104566) to Color(0xFF215D84))),
        "indigo" to ("Indigo" to (Color(0xFF2F3883) to Color(0xFF424FA4))),
        "violet" to ("Violet" to (Color(0xFF4E297F) to Color(0xFF683FA1))),
        "mauve" to ("Mauve" to (Color(0xFF5F2662) to Color(0xFF7D3C80)))
    )

    private val lightNamedSwatches = listOf(
        "rose" to ("Rose" to (Color(0xFFFBCBD2) to Color(0xFFF9A2B1))),
        "coral" to ("Coral" to (Color(0xFFFCD7BF) to Color(0xFFF8B181))),
        "amber" to ("Amber" to (Color(0xFFFDEC9E) to Color(0xFFF7DA51))),
        "sage" to ("Sage" to (Color(0xFFC6F3AD) to Color(0xFFA6E57F))),
        "teal" to ("Teal" to (Color(0xFFA3F6EC) to Color(0xFF75E7DB))),
        "sky" to ("Sky" to (Color(0xFFC1E5FB) to Color(0xFF96D1F2))),
        "indigo" to ("Indigo" to (Color(0xFFD3DDFB) to Color(0xFFADBDF8))),
        "violet" to ("Violet" to (Color(0xFFE3D3FB) to Color(0xFFCBAAF8))),
        "mauve" to ("Mauve" to (Color(0xFFFCD2F0) to Color(0xFFF4ABE1)))
    )

    fun palette(baseSurface: Color, isDark: Boolean): List<TaskColorSwatch> {
        val defaultBg = if (isDark) {
            // Darker than the screen (Acta dark is a medium grey #38383A), so uncolored cards never wash
            // the list out; only lift a near-black custom background, which can't get darker.
            if (baseSurface.calculateLuminance() < 0.03f) {
                baseSurface.mixSrgb(Color.White, 0.04f)
            } else {
                baseSurface.mixSrgb(Color.Black, 0.14f)
            }
        } else {
            if (baseSurface.calculateLuminance() > 0.92f) {
                baseSurface.mixSrgb(Color.Black, 0.035f)
            } else {
                baseSurface.mixSrgb(Color.White, 0.35f)
            }
        }
        val defaultBorder = if (isDark) {
            Color.White.copy(alpha = 0.08f)
        } else {
            baseSurface.mixSrgb(Color.Black, 0.11f)
        }
        val defaultSwatch = TaskColorSwatch(
            key = "default",
            label = "Default",
            bg = defaultBg,
            border = defaultBorder,
            isDark = isDark,
            isDefault = true
        )
        val named = (if (isDark) darkNamedSwatches else lightNamedSwatches).map { (key, pair) ->
            val (label, colors) = pair
            TaskColorSwatch(
                key = key,
                label = label,
                // Dark swatches are muted ~13% toward a neutral charcoal so they feel rich, not loud
                bg = if (isDark) colors.first.mixSrgb(MutedDarkBase, 0.13f) else colors.first,
                border = colors.second,
                isDark = isDark,
                isDefault = false
            )
        }
        return listOf(defaultSwatch) + named
    }

    fun swatch(key: String?, baseSurface: Color, isDark: Boolean): TaskColorSwatch {
        val list = palette(baseSurface, isDark)
        if (key.isNullOrBlank() || key == "default") return list[0]
        return list.firstOrNull { it.key == key } ?: list[0]
    }

    @Volatile
    private var cachedEntries: List<PatternEntry>? = null
    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()
    private val composeTileCache = ConcurrentHashMap<String, ImageBitmap>()

    fun allPatterns(context: Context): List<PatternEntry> = cachedEntries ?: run {
        val files = runCatching { context.assets.list(FOLDER).orEmpty().toList() }.getOrDefault(emptyList())
        val parsed = files
            .filter { it.endsWith(".png") || it.endsWith(".webp") }
            .sorted()
            .map { file ->
                val name = file.substringBeforeLast('.')
                PatternEntry(name = name, file = file)
            }
        parsed.also { cachedEntries = it }
    }

    fun tileBitmap(context: Context, name: String?, density: Float): Bitmap? {
        if (name.isNullOrBlank()) return null
        val entry = allPatterns(context).firstOrNull { it.name == name } ?: return null
        val cacheKey = "${entry.file}@$density"
        bitmapCache[cacheKey]?.let { return it }
        val decoded = runCatching {
            context.assets.open("$FOLDER/${entry.file}").use { BitmapFactory.decodeStream(it) }
        }.getOrNull() ?: return null
        val scale = density / 2f
        val width = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val height = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = if (width == decoded.width && height == decoded.height) {
            decoded
        } else {
            Bitmap.createScaledBitmap(decoded, width, height, true)
        }
        return scaled.also { bitmapCache[cacheKey] = it }
    }

    fun tileImageBitmap(context: Context, name: String?, density: Float): ImageBitmap? {
        if (name.isNullOrBlank()) return null
        val cacheKey = "$name@$density"
        composeTileCache[cacheKey]?.let { return it }
        val bmp = tileBitmap(context, name, density) ?: return null
        return bmp.asImageBitmap().also { composeTileCache[cacheKey] = it }
    }
}

@Composable
fun rememberTaskSwatch(
    colorKey: String?,
    baseSurface: Color = White
): TaskColorSwatch {
    val isDark = ThemeState.isThemeDark || baseSurface.calculateLuminance() <= 0.5f
    return remember(colorKey, baseSurface, isDark) {
        TaskBackgrounds.swatch(colorKey, baseSurface, isDark)
    }
}

/**
 * Tiles the keepIT background stencil [patternName] over a card or sheet in [swatch]'s ink.
 */
@Composable
fun Modifier.taskBackgroundPattern(
    patternName: String?,
    swatch: TaskColorSwatch,
    scrolledBy: () -> Int = { 0 }
): Modifier {
    if (patternName.isNullOrBlank()) return this
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val ink = swatch.patternInk
    val tile by produceState<ImageBitmap?>(null, patternName, density) {
        value = withContext(Dispatchers.IO) {
            TaskBackgrounds.tileImageBitmap(context, patternName, density)
        }
    }
    val shader = remember(tile) {
        tile?.let { ImageShader(it, TileMode.Repeated, TileMode.Repeated) }
    }
    val brush = remember(shader) { shader?.let(::ShaderBrush) }
    val shift = remember { Matrix() }
    val tint = remember(ink) { ColorFilter.tint(ink, BlendMode.SrcIn) }
    return if (shader == null || brush == null) {
        this
    } else {
        drawBehind {
            shift.setTranslate(0f, -scrolledBy().toFloat())
            shader.setLocalMatrix(shift)
            drawRect(brush, colorFilter = tint)
        }
    }
}

/**
 * Inline Background picker (10 keepIT color circles + horizontal scrolling stencil pattern tiles)
 * placed inside the `Advanced ^` section of `AddTaskDialog` and `QuickCaptureActivity`.
 */
@Composable
fun TaskBackgroundSection(
    selectedColorKey: String?,
    selectedPatternName: String?,
    onColorSelected: (String?) -> Unit,
    onPatternSelected: (String?) -> Unit,
    baseSurface: Color = White
) {
    val context = LocalContext.current
    val isDark = ThemeState.isThemeDark || baseSurface.calculateLuminance() <= 0.5f
    val swatches = remember(baseSurface, isDark) { TaskBackgrounds.palette(baseSurface, isDark) }
    val activeSwatch = remember(selectedColorKey, swatches) {
        swatches.firstOrNull { it.key == (selectedColorKey ?: "default") } ?: swatches[0]
    }
    val patterns = remember(context) { TaskBackgrounds.allPatterns(context) }

    val selectionRingColor = if (!activeSwatch.isDefault) {
        activeSwatch.textPrimary
    } else {
        Blue500
    }
    val sectionTitleColor = activeSwatch.textPrimary
    val mutedLabelColor = activeSwatch.textSecondary

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Background",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = sectionTitleColor,
            fontFamily = InterText
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2 rows of 5 color swatches (exact keepIT layout)
        swatches.chunked(5).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                row.forEach { option ->
                    val isDefault = option.isDefault
                    val isSelected = (selectedColorKey ?: "default") == option.key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(58.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onColorSelected(if (isDefault) null else option.key)
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(option.bg, CircleShape)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = when {
                                        isSelected -> selectionRingColor
                                        isDefault -> mutedLabelColor.copy(alpha = 0.45f)
                                        else -> option.border
                                    },
                                    shape = CircleShape
                                )
                        ) {
                            when {
                                isSelected -> Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (isDefault) selectionRingColor else option.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                isDefault -> Icon(
                                    imageVector = Icons.Filled.FormatColorReset,
                                    contentDescription = null,
                                    tint = mutedLabelColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = option.label,
                            color = if (isSelected) sectionTitleColor else mutedLabelColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontFamily = InterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        if (patterns.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            val tileShape = RoundedCornerShape(12.dp)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                (listOf<TaskBackgrounds.PatternEntry?>(null) + patterns).forEach { entry ->
                    val name = entry?.name
                    val isSelected = selectedPatternName == name
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(60.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onPatternSelected(name)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(tileShape)
                                .background(activeSwatch.bg)
                                .taskBackgroundPattern(name, activeSwatch)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) selectionRingColor else activeSwatch.border,
                                    shape = tileShape
                                )
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = selectionRingColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (entry == null) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = mutedLabelColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = entry?.label ?: "None",
                            color = if (isSelected) sectionTitleColor else mutedLabelColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontFamily = InterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Android View [Drawable] that paints the keepIT card gradient sheen + tiled stencil pattern + rounded border,
 * used by floating XML windows (`QuickCaptureActivity` and `TaskPeekActivity`).
 */
class TaskCardBackgroundDrawable(
    private val topColor: Int,
    private val midColor: Int,
    private val bottomColor: Int,
    private val borderColor: Int,
    private val patternInkColor: Int,
    private val patternTile: Bitmap?,
    private val cornerRadiusPx: Float,
    private val strokeWidthPx: Float
) : Drawable() {

    private val rect = RectF()
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        if (patternTile != null) {
            shader = BitmapShader(patternTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            colorFilter = PorterDuffColorFilter(patternInkColor, PorterDuff.Mode.SRC_IN)
        }
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        color = borderColor
    }

    override fun onBoundsChange(bounds: android.graphics.Rect) {
        super.onBoundsChange(bounds)
        val inset = strokeWidthPx / 2f
        rect.set(
            bounds.left + inset,
            bounds.top + inset,
            bounds.right - inset,
            bounds.bottom - inset
        )
        fillPaint.shader = LinearGradient(
            0f,
            rect.top,
            0f,
            rect.bottom.coerceAtLeast(rect.top + 1f),
            intArrayOf(topColor, midColor, bottomColor),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, fillPaint)
        if (patternTile != null) {
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, patternPaint)
        }
        if (strokeWidthPx > 0f) {
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, borderPaint)
        }
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        patternPaint.alpha = alpha
        borderPaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: AndroidColorFilter?) {
        fillPaint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        fun fromSwatch(
            context: Context,
            swatch: TaskColorSwatch,
            patternName: String?,
            cornerRadiusDp: Float = 22f,
            strokeWidthDp: Float = 0.75f
        ): TaskCardBackgroundDrawable {
            val density = context.resources.displayMetrics.density
            val tile = TaskBackgrounds.tileBitmap(context, patternName, density)
            return TaskCardBackgroundDrawable(
                topColor = swatch.topColor.toArgb(),
                midColor = swatch.bg.toArgb(),
                bottomColor = swatch.bottomColor.toArgb(),
                borderColor = swatch.outline.toArgb(),
                patternInkColor = swatch.patternInk.toArgb(),
                patternTile = tile,
                cornerRadiusPx = cornerRadiusDp * density,
                strokeWidthPx = strokeWidthDp * density
            )
        }
    }
}
