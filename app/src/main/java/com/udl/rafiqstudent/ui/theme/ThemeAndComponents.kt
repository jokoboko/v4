package com.udl.rafiqstudent.ui.theme

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.KeyboardType
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.AppRole
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────
//  Colors
// ─────────────────────────────────────────────────────────────

data class AuroraColors(
    val dark: Boolean,
    val bg: Color,
    val card: Color,
    val border: Color,
    val text: Color,
    val textDim: Color,
    val coral: Color,
    val indigo: Color,
    val good: Color,
    val bad: Color,
    val gold: Color
)

val DarkAurora = AuroraColors(
    dark = true,
    bg = Color(0xFF0B1120),
    card = Color(0xFF131C31),
    border = Color.White.copy(alpha = 0.14f),
    text = Color(0xFFF1F5F9),
    textDim = Color(0xFF9AA8BF),
    coral = Color(0xFFEB8456),
    indigo = Color(0xFF7688F8),
    good = Color(0xFF34D399),
    bad = Color(0xFFF87171),
    gold = Color(0xFFFFD60A)
)

val LightAurora = AuroraColors(
    dark = false,
    bg = Color(0xFFF8FAFC),
    card = Color.White,
    border = Color(0xFFE2E8F0),
    text = Color(0xFF0F172A),
    textDim = Color(0xFF64748B),
    coral = Color(0xFFD9622B),
    indigo = Color(0xFF4F63E0),
    good = Color(0xFF059669),
    bad = Color(0xFFDC2626),
    gold = Color(0xFFB45309)
)

val LocalAurora = staticCompositionLocalOf { DarkAurora }
val LocalLang = staticCompositionLocalOf { AppLang.AR }
val LocalRole = staticCompositionLocalOf { AppRole.STUDENT }

/** Inline 3-language string selector. */
@Composable
fun t(ar: String, fr: String, en: String): String = when (LocalLang.current) {
    AppLang.AR -> ar
    AppLang.FR -> fr
    AppLang.EN -> en
}

val ChartPalette = listOf(
    Color(0xFFEB8456), Color(0xFF7688F8), Color(0xFF34D399),
    Color(0xFFFFD60A), Color(0xFFF87171), Color(0xFFA78BFA)
)

@Composable
fun AuroraTheme(dark: Boolean, lang: AppLang, role: AppRole, content: @Composable () -> Unit) {
    val c = if (dark) DarkAurora else LightAurora
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.coral, secondary = c.indigo, background = c.bg, surface = c.card,
            onSurface = c.text, onBackground = c.text, onPrimary = Color.White, surfaceVariant = c.card
        )
    } else {
        lightColorScheme(
            primary = c.coral, secondary = c.indigo, background = c.bg, surface = c.card,
            onSurface = c.text, onBackground = c.text, onPrimary = Color.White, surfaceVariant = c.card
        )
    }
    CompositionLocalProvider(
        LocalAurora provides c,
        LocalLang provides lang,
        LocalRole provides role,
        LocalLayoutDirection provides (if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr)
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

// ─────────────────────────────────────────────────────────────
//  Helpers
// ─────────────────────────────────────────────────────────────

fun toast(context: Context, msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}

fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Rafiq", text))
}

// ─────────────────────────────────────────────────────────────
//  Background, cards, text, buttons
// ─────────────────────────────────────────────────────────────

@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val c = LocalAurora.current
    Box(
        modifier
            .fillMaxSize()
            .background(c.bg)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(c.coral.copy(alpha = if (c.dark) 0.30f else 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.04f),
                        radius = size.width * 0.95f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(c.indigo.copy(alpha = if (c.dark) 0.28f else 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.96f, size.height * 0.55f),
                        radius = size.width * 1.05f
                    )
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = LocalAurora.current
    val shape = RoundedCornerShape(24.dp)
    var m = modifier.fillMaxWidth()
    if (!c.dark) m = m.shadow(6.dp, shape, ambientColor = Color(0x22000000), spotColor = Color(0x22000000))
    // Liquid Glass: translucent gradient fill — a bright glossy sheen at the
    // top that fades down into the frosted card body — plus a crisp border.
    val glassFill = if (c.dark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.04f),
                c.card.copy(alpha = 0.88f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.38f),
                c.card
            )
        )
    }
    m = m.clip(shape).background(glassFill).border(1.dp, c.border, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(padding), content = content)
}

@Composable
fun Txt(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    weight: FontWeight = FontWeight.Normal,
    color: Color = LocalAurora.current.text,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size,
        fontWeight = weight,
        textAlign = align,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        fontFamily = FontFamily.SansSerif,
        lineHeight = size * 1.5f
    )
}

@Composable
fun Dim(text: String, modifier: Modifier = Modifier, size: TextUnit = 12.sp, align: TextAlign? = null) {
    Txt(text, modifier, size, color = LocalAurora.current.textDim, align = align)
}

@Composable
fun ScreenHeader(title: String, subtitle: String, emoji: String) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt(emoji, size = 28.sp)
            Spacer(Modifier.width(10.dp))
            Txt(title, size = 24.sp, weight = FontWeight.ExtraBold)
        }
        Dim(subtitle, Modifier.padding(top = 2.dp), 13.sp)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Txt(text, modifier.padding(top = 10.dp, bottom = 2.dp), 17.sp, FontWeight.Bold)
}

@Composable
fun AuroraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = true,
    enabled: Boolean = true
) {
    val c = LocalAurora.current
    val shape = RoundedCornerShape(16.dp)
    var m = modifier.height(46.dp).alpha(if (enabled) 1f else 0.4f).clip(shape)
    m = if (filled) {
        // Liquid Glass: gradient body + a top-down white sheen for wet glass.
        m.background(Brush.horizontalGradient(listOf(c.coral, c.indigo)))
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0f))))
    } else {
        m.background(c.card.copy(alpha = if (c.dark) 0.5f else 1f))
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent)))
            .border(1.dp, c.border, shape)
    }
    Row(
        m.clickable(enabled = enabled, onClick = onClick).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (filled) Color.White else c.text, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Txt(text, size = 13.sp, weight = FontWeight.Bold, color = if (filled) Color.White else c.text, maxLines = 1)
    }
}

@Composable
fun AField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    numeric: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    val c = LocalAurora.current
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 12.sp, fontFamily = FontFamily.SansSerif) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        maxLines = if (singleLine) 1 else 12,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
        keyboardActions = KeyboardActions.Default,
        shape = RoundedCornerShape(14.dp),
        textStyle = TextStyle(fontSize = 14.sp, fontFamily = FontFamily.SansSerif, color = c.text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.text,
            unfocusedTextColor = c.text,
            focusedBorderColor = c.coral,
            unfocusedBorderColor = c.border.copy(alpha = if (c.dark) 0.3f else 1f),
            focusedLabelColor = c.coral,
            unfocusedLabelColor = c.textDim,
            cursorColor = c.coral
        )
    )
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Txt(text, size = 11.sp, weight = FontWeight.Bold, color = color, maxLines = 1)
    }
}

@Composable
fun ChipRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalAurora.current
    LazyRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(options) { i, label ->
            val sel = i == selected
            val shape = RoundedCornerShape(50)
            Box(
                Modifier
                    .clip(shape)
                    .background(if (sel) SolidColor(c.coral) else SolidColor(c.card.copy(alpha = if (c.dark) 0.6f else 1f)))
                    .border(1.dp, if (sel) c.coral else c.border, shape)
                    .clickable { onSelect(i) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Txt(label, size = 12.sp, weight = FontWeight.Bold, color = if (sel) Color.White else c.text, maxLines = 1)
            }
        }
    }
}

@Composable
fun StatTile(value: Int, suffix: String, label: String, modifier: Modifier = Modifier) {
    val c = LocalAurora.current
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { go = true }
    val shown by animateIntAsState(if (go) value else 0, tween(1200), label = "stat")
    GlassCard(modifier, padding = 12.dp) {
        Txt("$shown$suffix", size = 22.sp, weight = FontWeight.ExtraBold, color = c.coral)
        Dim(label, size = 11.sp)
    }
}

@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier, color: Color = LocalAurora.current.coral) {
    val c = LocalAurora.current
    Box(modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(c.border)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f, 1f)).clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
fun RoleNote(text: String) {
    val c = LocalAurora.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.indigo.copy(alpha = 0.15f))
            .border(1.dp, c.indigo.copy(alpha = 0.4f), RoundedCornerShape(14.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Txt("🔐", size = 14.sp)
        Spacer(Modifier.width(8.dp))
        Txt(text, size = 12.sp, color = c.text)
    }
}

// ─────────────────────────────────────────────────────────────
//  Charts (Compose Canvas)
// ─────────────────────────────────────────────────────────────

@Composable
fun RadarChart(
    labels: List<String>,
    a: List<Float>,
    b: List<Float>,
    modifier: Modifier = Modifier,
    colorA: Color = LocalAurora.current.coral,
    colorB: Color = LocalAurora.current.indigo
) {
    val c = LocalAurora.current
    val textColor = c.text.toArgb()
    val progress = remember { Animatable(0f) }
    LaunchedEffect(a) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900))
    }
    Canvas(modifier) {
        val n = labels.size
        if (n < 3) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(cx, cy) * 0.66f
        fun pt(i: Int, v: Float): Offset {
            val ang = (-PI / 2.0 + 2.0 * PI * i / n).toFloat()
            return Offset(cx + r * v * cos(ang), cy + r * v * sin(ang))
        }
        for (ring in 1..4) {
            val path = Path()
            for (i in 0 until n) {
                val p = pt(i, ring / 4f)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, c.border.copy(alpha = if (c.dark) 0.18f else 0.9f), style = Stroke(1.5f))
        }
        for (i in 0 until n) {
            val p = pt(i, 1f)
            drawLine(c.border.copy(alpha = if (c.dark) 0.18f else 0.9f), Offset(cx, cy), p, 1.5f)
        }
        fun poly(values: List<Float>, color: Color) {
            val path = Path()
            for (i in 0 until n) {
                val p = pt(i, (values.getOrElse(i) { 0f }).coerceIn(0f, 1f) * progress.value)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, color.copy(alpha = 0.22f))
            drawPath(path, color, style = Stroke(4f))
            for (i in 0 until n) {
                val p = pt(i, (values.getOrElse(i) { 0f }).coerceIn(0f, 1f) * progress.value)
                drawCircle(color, 6f, p)
            }
        }
        poly(b, colorB)
        poly(a, colorA)
        val paint = android.graphics.Paint().apply {
            color = textColor
            textSize = 11.sp.toPx()
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        for (i in 0 until n) {
            val p = pt(i, 1.2f)
            drawContext.canvas.nativeCanvas.drawText(labels[i], p.x, p.y + 4.dp.toPx(), paint)
        }
    }
}

@Composable
fun BarChart(
    labels: List<String>,
    values: List<Double>,
    modifier: Modifier = Modifier,
    maxValue: Double? = null
) {
    val c = LocalAurora.current
    val textColor = c.text.toArgb()
    val dimColor = c.textDim.toArgb()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(values) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(900))
    }
    Canvas(modifier) {
        if (values.isEmpty()) return@Canvas
        val mx = max(1.0, maxValue ?: (values.maxOrNull() ?: 1.0)).toFloat()
        val bottom = size.height - 28.dp.toPx()
        val top = 20.dp.toPx()
        val slot = size.width / values.size
        val barW = slot * 0.5f
        drawLine(c.border, Offset(0f, bottom), Offset(size.width, bottom), 2f)
        val vPaint = android.graphics.Paint().apply {
            color = textColor; textSize = 11.sp.toPx(); isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER
        }
        val lPaint = android.graphics.Paint().apply {
            color = dimColor; textSize = 10.sp.toPx(); isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER
        }
        values.forEachIndexed { i, v ->
            val h = ((bottom - top) * (v.toFloat() / mx)).coerceAtLeast(2f) * anim.value
            val x = slot * i + (slot - barW) / 2f
            drawRoundRect(
                ChartPalette[i % ChartPalette.size], Offset(x, bottom - h), Size(barW, h), CornerRadius(10f, 10f)
            )
            val vs = if (v == Math.floor(v)) v.toLong().toString() else String.format(java.util.Locale.US, "%.1f", v)
            drawContext.canvas.nativeCanvas.drawText(vs, x + barW / 2f, bottom - h - 6.dp.toPx(), vPaint)
            val lab = labels.getOrElse(i) { "" }.take(9)
            drawContext.canvas.nativeCanvas.drawText(lab, x + barW / 2f, bottom + 16.dp.toPx(), lPaint)
        }
    }
}

@Composable
fun PieChart(labels: List<String>, values: List<Double>, modifier: Modifier = Modifier) {
    val c = LocalAurora.current
    val total = max(0.0001, values.sum())
    val anim = remember { Animatable(0f) }
    LaunchedEffect(values) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(900))
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Canvas(Modifier.size(140.dp)) {
            var start = -90f
            values.forEachIndexed { i, v ->
                val sweep = (v / total * 360.0).toFloat() * anim.value
                drawArc(ChartPalette[i % ChartPalette.size], start, sweep, true, Offset.Zero, size)
                start += sweep
            }
            drawCircle(c.card, size.minDimension * 0.28f)
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.forEachIndexed { i, l ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(ChartPalette[i % ChartPalette.size]))
                    Spacer(Modifier.width(8.dp))
                    val pct = values.getOrElse(i) { 0.0 } / total * 100.0
                    Txt(l.take(18) + " — " + String.format(java.util.Locale.US, "%.0f", pct) + "%", size = 12.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  Floating bottom dock (7 tabs, sliding indicator)
// ─────────────────────────────────────────────────────────────

data class DockItem(val label: String, val icon: ImageVector)

@Composable
fun FloatingBottomDock(
    items: List<DockItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalAurora.current
    val shape = RoundedCornerShape(24.dp)
    BoxWithConstraints(
        modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .fillMaxWidth()
            .height(64.dp)
            .shadow(14.dp, shape, ambientColor = Color(0x55000000), spotColor = Color(0x55000000))
            .clip(shape)
            // Liquid Glass: translucent frosted body + a top sheen + border.
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (c.dark) Color(0xFF16233C) else Color.White,
                        if (c.dark) Color(0xFF10192E) else Color(0xFFF8FAFC)
                    )
                )
            )
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (c.dark) 0.10f else 0.45f), Color.Transparent)))
            .border(1.dp, c.border, shape)
    ) {
        val itemW = maxWidth / items.size
        val offsetX by animateDpAsState(
            targetValue = itemW * selected.coerceAtLeast(0),
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
            label = "dockIndicator"
        )
        Box(
            Modifier
                .offset(x = offsetX)
                .alpha(if (selected < 0) 0f else 1f)
                .width(itemW)
                .fillMaxHeight()
                .padding(4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(c.coral, c.indigo)))
        )
        Row(Modifier.fillMaxSize()) {
            items.forEachIndexed { i, item ->
                val sel = i == selected
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(item.icon, null, tint = if (sel) Color.White else c.textDim, modifier = Modifier.size(22.dp))
                    Text(
                        item.label,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        color = if (sel) Color.White else c.textDim
                    )
                }
            }
        }
    }
}
