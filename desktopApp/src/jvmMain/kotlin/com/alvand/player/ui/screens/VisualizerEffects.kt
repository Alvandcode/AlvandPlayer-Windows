package com.alvand.player.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ۱۵ سبک افکت ویژوالایزر.
 *
 * همه از همان دادهٔ واقعی `EngineState.spectrum` (۴۸ میله، ۰..۱) تغذیه می‌شوند؛
 * فرق فقط در رندر است. هیچ افکتی دادهٔ قلابی نمی‌سازد — وقتی پخش متوقف است همه
 * صفر می‌مانند. حالت‌های متحرک (چرخش/سوسو) از انیمیشن Compose می‌آیند نه از داده.
 */
object VisualizerStyles {
    const val RING = 0            // حلقهٔ دور کاور (پیش‌فرض)
    const val BARS = 1            // میله‌های کلاسیک
    const val MIRROR = 2          // آینه‌ای از خط وسط
    const val WAVE = 3            // موج پیوستهٔ نرم
    const val PULSE = 4           // دایره نبضی با شعاع متغیر
    const val FIRE = 5            // میله‌های آتشِ گرادیانی
    const val BUBBLES = 6         // حباب‌های شناور مطابق دامنه
    const val ORBIT = 7           // ذرات مداری
    const val HEX = 8             // شش‌ضلعی نبضی
    const val SKYLINE = 9         // افق شهر
    const val RIBBON = 10         // نوار موج سه‌لایه
    const val STARBURST = 11      // پرتو از مرکز
    const val LED_GRID = 12       // ماتریس LED
    const val SCOPE = 13          // اسیلوسکوپ
    const val CASCADE = 14        // آبشار عمودی

    val COUNT = 15
}

/** نام افکت — دوزبانه در Strings نگه داشته می‌شود */
fun vizStyleName(strings: com.alvand.player.i18n.Strings, id: Int): String =
    strings.vizStyleName(id)

/**
 * زمان پایه برای انیمیشن‌ها — بیرون Canvas تا در هر فریم تغییر نکند.
 *
 * فقط وقتی «play» است انیمیشن ساخته می‌شود؛ در حالت توقف مقدار ثابت
 * برمی‌گردد و هیچ انیمیشن بی‌نهایتی فریم‌ها را دوباره‌رسم نمی‌کند.
 */
@Composable
fun rememberVizTime(play: Boolean): Long {
    if (!play) return 0L
    val t = rememberInfiniteTransition(label = "vizTime")
    val x by t.animateFloat(
        0f, 1000f,
        infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    return (x * 60L).toLong()
}

/** مرز مشترک همهٔ افکت‌ها */
fun DrawScope.drawVisualizer(style: Int, bars: List<Float>, accent: Color, enabled: Boolean, timeMs: Long) {
    val f = if (enabled) 1f else 0f
    when (style) {
        VisualizerStyles.RING -> ringEffect(bars, accent, f)
        VisualizerStyles.BARS -> barEffect(bars, accent, f, mirrored = false)
        VisualizerStyles.MIRROR -> barEffect(bars, accent, f, mirrored = true)
        VisualizerStyles.WAVE -> waveEffect(bars, accent, f)
        VisualizerStyles.PULSE -> pulseEffect(bars, accent, f)
        VisualizerStyles.FIRE -> fireEffect(bars, accent, f)
        VisualizerStyles.BUBBLES -> bubbleEffect(bars, accent, f, timeMs)
        VisualizerStyles.ORBIT -> orbitEffect(bars, accent, f, timeMs)
        VisualizerStyles.HEX -> hexEffect(bars, accent, f)
        VisualizerStyles.SKYLINE -> skylineEffect(bars, accent, f)
        VisualizerStyles.RIBBON -> ribbonEffect(bars, accent, f)
        VisualizerStyles.STARBURST -> starburstEffect(bars, accent, f, timeMs)
        VisualizerStyles.LED_GRID -> ledGridEffect(bars, accent, f)
        VisualizerStyles.SCOPE -> scopeEffect(bars, accent, f)
        VisualizerStyles.CASCADE -> cascadeEffect(bars, accent, f)
        else -> ringEffect(bars, accent, f)
    }
}

// ---------------------------------------------------------------- helpers

private fun DrawScope.center() = Offset(size.width / 2f, size.height / 2f)

private fun DrawScope.baseRadius(): Float {
    val c = center()
    return minOf(c.x, c.y) - 16.dp.toPx()
}

// ---------------------------------------------------------------- effects

private fun DrawScope.ringEffect(bars: List<Float>, accent: Color, f: Float) {
    val center = center()
    val maxRadius = baseRadius()
    drawCircle(
        brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.10f), Color.Transparent), center = center, radius = maxRadius),
        radius = maxRadius, center = center
    )
    drawCircle(color = accent.copy(alpha = 0.35f), radius = maxRadius - 18.dp.toPx(), center = center, style = Stroke(1.dp.toPx()))
    val n = bars.size
    val inner = maxRadius - 30.dp.toPx()
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val angle = (i.toFloat() / n) * 2f * Math.PI.toFloat()
        val h = amp * 24.dp.toPx()
        val mid = inner - h / 2f
        drawLine(
            brush = Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.35f))),
            start = Offset(center.x + mid * cos(angle), center.y + mid * sin(angle)),
            end = Offset(center.x + (mid + h) * cos(angle), center.y + (mid + h) * sin(angle)),
            strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.barEffect(bars: List<Float>, accent: Color, f: Float, mirrored: Boolean) {
    val n = bars.size
    val gap = 4.dp.toPx()
    val barW = (size.width - gap * (n - 1)) / n
    val baseY = if (mirrored) size.height / 2f else size.height - 12.dp.toPx()
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val h = (amp * (size.height / 2f - 24.dp.toPx())).coerceAtLeast(3.dp.toPx())
        val x = i * (barW + gap)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.25f))),
            topLeft = Offset(x, baseY - h),
            size = androidx.compose.ui.geometry.Size(barW, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2f)
        )
        if (mirrored) drawRoundRect(
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.25f), accent)),
            topLeft = Offset(x, baseY),
            size = androidx.compose.ui.geometry.Size(barW, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2f)
        )
    }
}

private fun DrawScope.waveEffect(bars: List<Float>, accent: Color, f: Float) {
    val path = Path()
    val n = bars.size
    for (i in 0..n) {
        val x = (i.toFloat() / n) * size.width
        val amp = bars[(i % n)].coerceIn(0f, 1f) * f
        val y = size.height / 2f - amp * (size.height / 3f)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color = accent, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    // بازتاب ملایم زیر موج
    val reflect = Path()
    for (i in 0..n) {
        val x = (i.toFloat() / n) * size.width
        val amp = bars[(i % n)].coerceIn(0f, 1f) * f
        val y = size.height / 2f + amp * (size.height / 4f)
        if (i == 0) reflect.moveTo(x, y) else reflect.lineTo(x, y)
    }
    drawPath(reflect, color = accent.copy(alpha = 0.3f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.pulseEffect(bars: List<Float>, accent: Color, f: Float) {
    val center = center()
    val maxR = baseRadius()
    val energy = bars.take(12).average().toFloat().coerceIn(0f, 1f) * f
    repeat(5) { ring ->
        val r = maxR * (0.35f + 0.15f * ring) + energy * 26.dp.toPx() * ring
        drawCircle(
            color = accent.copy(alpha = (0.45f - ring * 0.08f) * (0.35f + energy)),
            radius = r.coerceAtLeast(4.dp.toPx()),
            center = center,
            style = Stroke((2.5f - ring * 0.3f).dp.toPx())
        )
    }
}

private fun DrawScope.fireEffect(bars: List<Float>, accent: Color, f: Float) {
    val n = bars.size
    val gap = 3.dp.toPx()
    val barW = (size.width - gap * (n - 1)) / n
    val hot = Color(0xFFFFB347)
    val cool = Color(0xFFB3183C)
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val h = (amp * (size.height - 24.dp.toPx())).coerceAtLeast(2.dp.toPx())
        val x = i * (barW + gap)
        val heat = if (amp > 0.66f) hot else if (amp > 0.33f) accent else cool
        drawRect(
            brush = Brush.verticalGradient(
                listOf(hot.copy(alpha = 0.9f), heat, cool.copy(alpha = 0.6f)),
                startY = size.height - h, endY = size.height
            ),
            topLeft = Offset(x, size.height - h),
            size = androidx.compose.ui.geometry.Size(barW, h)
        )
    }
}

private fun DrawScope.bubbleEffect(bars: List<Float>, accent: Color, f: Float, timeMs: Long) {
    val n = bars.size
    val step = size.width / n
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        if (amp < 0.05f) continue
        val seed = (i * 97) % 211
        val speed = 0.4f + (seed % 7) / 9f
        val phase = ((timeMs / 16L) * speed + seed) % size.height
        val y = size.height - phase
        val r = (4.dp.toPx() * (0.6f + amp)) * (0.8f + (seed % 5) / 10f)
        drawCircle(
            color = accent.copy(alpha = 0.15f + amp * 0.5f),
            radius = r,
            center = Offset(i * step + step / 2f, y)
        )
        drawCircle(
            color = accent,
            radius = r,
            center = Offset(i * step + step / 2f, y),
            style = Stroke(1.dp.toPx())
        )
    }
}

private fun DrawScope.orbitEffect(bars: List<Float>, accent: Color, f: Float, timeMs: Long) {
    val center = center()
    val maxR = baseRadius()
    val n = bars.size
    val energy = bars.average().toFloat().coerceIn(0f, 1f) * f
    val spin = (timeMs / 40L) % 3600L / 3600f * 2f * Math.PI.toFloat()
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val ring = maxR * (0.45f + 0.5f * amp)
        val angle = spin + (i.toFloat() / n) * 2f * Math.PI.toFloat()
        val pos = Offset(center.x + ring * cos(angle), center.y + ring * sin(angle))
        drawCircle(
            color = accent.copy(alpha = 0.25f + amp * 0.7f),
            radius = (1.5f + amp * 4f).dp.toPx(),
            center = pos
        )
    }
    drawCircle(
        color = accent.copy(alpha = 0.2f + energy * 0.6f),
        radius = maxR * 0.42f + energy * 12.dp.toPx(),
        center = center,
        style = Stroke(1.5.dp.toPx())
    )
}

private fun DrawScope.hexEffect(bars: List<Float>, accent: Color, f: Float) {
    val center = center()
    val maxR = baseRadius()
    val energy = bars.average().toFloat().coerceIn(0f, 1f) * f
    val layers = listOf(1f, 0.72f, 0.48f, 0.28f)
    layers.forEachIndexed { idx, scale ->
        val r = maxR * scale * (1f + energy * 0.12f * (layers.size - idx))
        val path = Path()
        for (v in 0 until 6) {
            val a = Math.PI.toFloat() / 3f * v + Math.PI.toFloat() / 6f
            val p = Offset(center.x + r * cos(a), center.y + r * sin(a))
            if (v == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        path.close()
        drawPath(
            path, color = accent.copy(alpha = (0.5f - idx * 0.1f) * (0.4f + energy)),
            style = Stroke((2.5f - idx * 0.4f).dp.toPx())
        )
    }
}

private fun DrawScope.skylineEffect(bars: List<Float>, accent: Color, f: Float) {
    val n = bars.size
    val gap = 5.dp.toPx()
    val barW = (size.width - gap * (n - 1)) / n
    val floor = size.height - 14.dp.toPx()
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val h = (amp * (size.height - 40.dp.toPx())).coerceAtLeast(8.dp.toPx())
        val x = i * (barW + gap)
        drawRect(
            color = accent.copy(alpha = 0.28f),
            topLeft = Offset(x, floor - h),
            size = androidx.compose.ui.geometry.Size(barW, h)
        )
        // «پنجره‌های» روشن ساختمان — مطابق دامنه
        val windows = (amp * 6).toInt()
        for (wRow in 0 until windows) {
            if ((i + wRow) % 2 == 0) {
                val wy = floor - h + 8.dp.toPx() + wRow * 9.dp.toPx()
                if (wy < floor - 4.dp.toPx()) {
                    drawRect(
                        color = accent,
                        topLeft = Offset(x + barW * 0.25f, wy),
                        size = androidx.compose.ui.geometry.Size(barW * 0.5f, 2.5.dp.toPx())
                    )
                }
            }
        }
    }
    drawLine(color = accent.copy(alpha = 0.5f), start = Offset(0f, floor), end = Offset(size.width, floor), strokeWidth = 1.dp.toPx())
}

private fun DrawScope.ribbonEffect(bars: List<Float>, accent: Color, f: Float) {
    val n = bars.size
    val layers = listOf(
        Triple(accent, 0.9f, 0f),
        Triple(Color(0xFF8B5CF6), 0.55f, 0.9f),
        Triple(Color(0xFF22D3EE), 0.4f, 1.8f)
    )
    layers.forEach { (color, alpha, phase) ->
        val path = Path()
        for (i in 0..n) {
            val x = (i.toFloat() / n) * size.width
            val amp = bars[(i + phase.toInt() * 3) % n].coerceIn(0f, 1f) * f
            val y = size.height / 2f + sin(i * 0.6f + phase) * 8.dp.toPx() - amp * (size.height / 3.4f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = color.copy(alpha = alpha * (0.35f + 0.65f * f)), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }
}

private fun DrawScope.starburstEffect(bars: List<Float>, accent: Color, f: Float, timeMs: Long) {
    val center = center()
    val n = bars.size
    val spin = (timeMs / 90L) % 360L / 360f * 2f * Math.PI.toFloat()
    val maxR = baseRadius()
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val angle = spin + (i.toFloat() / n) * 2f * Math.PI.toFloat()
        val inner = maxR * 0.18f
        val outer = inner + amp * (maxR * 0.8f) + 2.dp.toPx()
        drawLine(
            brush = Brush.linearGradient(listOf(accent.copy(alpha = 0.25f), accent.copy(alpha = 0.2f + amp * 0.8f))),
            start = Offset(center.x + inner * cos(angle), center.y + inner * sin(angle)),
            end = Offset(center.x + outer * cos(angle), center.y + outer * sin(angle)),
            strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.ledGridEffect(bars: List<Float>, accent: Color, f: Float) {
    val cols = 16
    val rows = 5
    val cellW = size.width / cols
    val cellH = size.height / rows
    for (c in 0 until cols) {
        val amp = bars[(c * bars.size / cols) % bars.size].coerceIn(0f, 1f) * f
        val litRows = (amp * rows).toInt()
        for (r in 0 until rows) {
            val cx = c * cellW + cellW / 2f
            val cy = size.height - (r * cellH + cellH / 2f)
            val on = r < litRows
            drawCircle(
                color = if (on) accent else accent.copy(alpha = 0.12f),
                radius = (minOf(cellW, cellH) / 4f).coerceAtLeast(1.5f.dp.toPx()),
                center = Offset(cx, cy)
            )
        }
    }
}

private fun DrawScope.scopeEffect(bars: List<Float>, accent: Color, f: Float) {
    val n = bars.size * 2
    val path = Path()
    for (i in 0..n) {
        val x = (i.toFloat() / n) * size.width
        val s = bars[(i % bars.size)].coerceIn(0f, 1f) * f
        val y = size.height / 2f + sin(i * 0.55f) * s * (size.height / 2.6f)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawLine(
        color = accent.copy(alpha = 0.18f),
        start = Offset(0f, size.height / 2f), end = Offset(size.width, size.height / 2f),
        strokeWidth = 1.dp.toPx()
    )
    drawPath(path, color = accent, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.cascadeEffect(bars: List<Float>, accent: Color, f: Float) {
    val n = bars.size
    val gap = 4.dp.toPx()
    val colW = (size.width - gap * (n - 1)) / n
    for (i in 0 until n) {
        val amp = bars[i].coerceIn(0f, 1f) * f
        val x = i * (colW + gap)
        // ستون اصلی
        val h = (amp * (size.height / 2.6f)).coerceAtLeast(2.dp.toPx())
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.3f))),
            topLeft = Offset(x, size.height / 2f - h),
            size = androidx.compose.ui.geometry.Size(colW, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(colW / 2f)
        )
        // قطرهٔ آبشاری سقوط‌کننده مطابق دامنه
        val dropY = size.height / 2f + h + ((i * 53 + (System.nanoTime() / 30_000_000L).toInt()) % 120).dp.toPx() * amp
        if (dropY < size.height - 4.dp.toPx()) {
            drawCircle(
                color = accent.copy(alpha = 0.4f * (1f - amp) + 0.2f),
                radius = 2.5.dp.toPx(),
                center = Offset(x + colW / 2f, dropY.coerceAtMost(size.height - 4.dp.toPx()))
            )
        }
    }
}
