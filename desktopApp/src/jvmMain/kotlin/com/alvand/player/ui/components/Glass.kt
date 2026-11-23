package com.alvand.player.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alvand.player.data.UiSkinMode
import com.alvand.player.ui.theme.LocalAP
import com.alvand.player.ui.theme.LocalSkin

/**
 * سایهٔ جفتی نرم نئومورفیزم — هایلایت روشن بالا-چپ (نور) + سایهٔ تیرهٔ
 * پایین-راست (عمق). این همان «بیرون‌زدگی نرم» اسکین‌های Soft UI است.
 *
 * پیاده‌سازی: حلقه‌های هم‌مرکز با آلفای نزولی دور شکل کشیده می‌شوند (بلور
 * فیکِ ارزان و قطعی). حلقه‌های تیره به پایین-راست و حلقه‌های روشن به
 * بالا-چپ آفست دارند؛ سطحِ ماتِ خود کارت وسطشان را می‌پوشاند.
 */
fun Modifier.neumorphBackdrop(
    shape: Shape,
    isDark: Boolean,
    strength: Float = 1f,
    cornerRadius: Dp = 24.dp
): Modifier {
    val dark = if (isDark) Color(0xFF171922) else Color(0xFF98A0BD)
    val light = if (isDark) Color(0xFF3B4250) else Color.White
    return this.then(
        Modifier.drawBehind {
            // شعاع مؤثر: با نصف ضلع کوتاه clamp می‌شود — برای قرص‌ها (۵۰dp) خودکار
            // به نصف ارتفاع می‌رسد و برای کارت‌های ۲۴dp همان ۲۴dp می‌ماند
            val radius = minOf(cornerRadius.toPx(), size.height / 2f, size.width / 2f)
            val steps = 10
            val spread = 2.0.dp.toPx() * strength
            for (i in steps downTo 1) {
                val g = i * spread
                val a = 0.12f * strength * (1f - (i - 1f) / steps)
                // هایلایت روشن — آفست بالا-چپ
                drawRoundRect(
                    color = light.copy(alpha = a),
                    topLeft = Offset(-g * 1.75f, -g * 1.75f),
                    size = Size(size.width + g * 2f, size.height + g * 2f),
                    cornerRadius = CornerRadius(radius + g)
                )
                // سایهٔ تیره — آفست پایین-راست
                drawRoundRect(
                    color = dark.copy(alpha = a),
                    topLeft = Offset(-g * 0.25f, -g * 0.25f),
                    size = Size(size.width + g * 2f, size.height + g * 2f),
                    cornerRadius = CornerRadius(radius + g)
                )
            }
        }
    )
}

/**
 * سطح اصلی کارت‌ها — با شخصیتِ پوسته:
 *
 * • **شیشه‌مایع**: سطح نیمه‌شفاف + برق لبه + هایلایت بالا + سایهٔ ملایم؛ رنگ
 *   والپیپر/گرادیانِ پشت از پشتِ شیشه می‌گذرد (سبک Apple، عکس مرجع ۱).
 * • **نئومورفیک**: سطحِ همرنگ پس‌زمینه + سایهٔ جفتی نرم، بدون خط لبه؛ همان
 *   دکمه‌ها و کارت‌های بیرون‌زدهٔ عکس مرجع ۲.
 * • **تخت**: مات کامل با خط ظریف، بدون سایه.
 *
 * پورت از `GlassDesign.kt` نسخهٔ اندروید v1.6.9 + پوسته‌های windows-only.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val pal = LocalAP.current
    val skin = LocalSkin.current
    val clickable = if (onClick != null) Modifier.clickable { onClick() } else Modifier

    if (skin == UiSkinMode.NEUMORPH) {
        // نئومورفیزم: همرنگ پس‌زمینه، سایهٔ جفتی نرم، بدون برق و بدون لبه
        Box(modifier.neumorphBackdrop(shape, pal.isDark)) {
            Surface(
                modifier = clickable,
                shape = shape,
                color = pal.bg
            ) {
                Box { content() }
            }
        }
        return
    }

    val (border, elevation) = when (skin) {
        UiSkinMode.FLAT -> BorderStroke(1.dp, pal.glassBorder) to 0.dp
        else -> BorderStroke(1.dp, pal.glassBorder) to 10.dp
    }
    Surface(
        modifier = modifier.then(clickable),
        shape = shape,
        color = pal.glass,
        border = border,
        shadowElevation = elevation
    ) {
        Box {
            // برق شیشه از بالا — فقط در پوستهٔ شیشه‌مایع
            if (skin == UiSkinMode.GLASS) {
                Box(
                    Modifier.matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(pal.sheen, Color.Transparent.copy(alpha = 0f)),
                                startY = 0f,
                                endY = 320f
                            )
                        )
                )
            }
            content()
        }
    }
}
