package com.alvand.player.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.alvand.player.data.UiSkinMode

/**
 * پوسته (اسکین) یوآی — برخلاف «تم رنگی» که فقط رنگ accent را عوض می‌کند،
 * پوسته شخصیت سطح‌ها را عوض می‌کند: شیشه‌مایع، نئومورفیک، یا تخت مات.
 *
 * پیاده‌سازی: هر پوسته یک تبدیل روی [AlvandPalette] است، پس بدون تغییر هیچ
 * کامپوننتی کل ظاهر برنامه عوض می‌شود.
 */

/** دادهٔ پوسته برای نمایش در تنظیمات */
data class UiSkin(
    val id: Int,
    val light: Color,
    val dark: Color
) {
    fun swatch(isDark: Boolean): Color = if (isDark) dark else light
}

/** فهرست پوسته‌ها — ترتیب با [UiSkinMode] یکی است */
val UiSkins: List<UiSkin> = listOf(
    // شیشه‌مایع — ترنسلوسنتِ براق با هایلایت مایع (سبک Apple، مطابق عکس مرجع:
    // سطح‌های خیلی شفاف که رنگ پس‌زمینه/والپیپر از پشتشان می‌گذرد)
    UiSkin(UiSkinMode.GLASS, light = Color(0x73FFFFFF), dark = Color(0x2EFFFFFF)),
    // تخت — مات کامل، بدون شفافیت و برق
    UiSkin(UiSkinMode.FLAT, light = Color(0xFFFFFFFF), dark = Color(0xFF1C1C24)),
    // نئومورفیک — سطح همرنگ پس‌زمینه با لبهٔ نرم (Soft UI)
    UiSkin(UiSkinMode.NEUMORPH, light = Color(0xFFE4E9F2), dark = Color(0xFF262A33))
)

fun uiSkinAt(id: Int): UiSkin = UiSkins.firstOrNull { it.id == id } ?: UiSkins[0]

/**
 * پس‌زمینهٔ گرادیان زندهٔ پوستهٔ شیشه‌مایع — مثل عکس مرجع، شیشه‌ها رنگ محیط را
 * می‌گیرند. گرادیان از رنگ accent ساخته می‌شود تا با تم هماهنگ بماند:
 * ایست گرم (نارنجی/کرم) + روشن + ایست سرد (سبز-فیروزه‌ای).
 */
fun liquidGlassBackdrop(accent: Color, isDark: Boolean): Brush {
    return if (isDark) Brush.linearGradient(
        listOf(
            lerp(accent, Color(0xFF101018), 0.60f),
            lerp(accent, Color(0xFF141C28), 0.45f),
            Color(0xFF0D0D14)
        )
    ) else Brush.linearGradient(
        listOf(
            lerp(accent, Color(0xFFFFD9A0), 0.50f),  // گرم
            lerp(accent, Color.White, 0.55f),        // کرم روشن
            lerp(accent, Color(0xFF7FD8CE), 0.45f)   // سرد
        )
    )
}

/**
 * پالت را به پوستهٔ داده‌شده تبدیل می‌کند.
 * ترتیب اعمال در تم: skinned() اول، tintedWith() بعد — تا رنگ accent هم روی
 * سطح‌های پوسته بنشیند.
 */
fun AlvandPalette.skinned(skinId: Int): AlvandPalette = when (skinId) {
    // شیشه‌مایع: شیشهٔ خیلی شفاف و براق، لبهٔ روشن و برق مایع قوی؛ scrim کمی
    // قوی‌تر تا متن روی والپیپر شلوغ خوانا بماند (مثل عکس مرجع)
    UiSkinMode.GLASS -> copy(
        glass = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.45f),
        glassBorder = if (isDark) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.92f),
        sheen = if (isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.75f),
        scrim = scrim.copy(alpha = (scrim.alpha + 0.06f).coerceAtMost(0.75f))
    )
    // تخت/مات: شیشهٔ شفاف و برق لبه حذف، همهٔ سطح‌ها مات کامل
    UiSkinMode.FLAT -> copy(
        glass = if (isDark) Color(0xFF1C1C24) else Color.White,
        glassBorder = if (isDark) Color(0xFF32323E) else Color(0xFFE2E2E8),
        sheen = Color.Transparent,
        sheet = if (isDark) Color(0xFF1C1C24) else Color.White,
        scrim = scrim.copy(alpha = scrim.alpha * 0.8f)
    )
    // نئومورفیک: سطح همرنگ پس‌زمینه با لبهٔ روشن و سایهٔ نرم — مطابق عکس مرجع:
    // پس‌زمینهٔ لاوندری-خاکستری، کارت‌ها کمی روشن‌تر، کنتراست خیلی کم
    UiSkinMode.NEUMORPH -> if (isDark) copy(
        bg = Color(0xFF22252F),
        ink = Color(0xFFE6EAF2),
        sub = Color(0xFF9AA3B2),
        line = Color(0xFF3F4553),
        track = Color(0xFF333845),
        card = Color(0xFF262933),
        sheet = Color(0xFF262933),
        glass = Color(0xFF262933),
        glassBorder = Color(0xFF424A5A),
        sheen = Color.White.copy(alpha = 0.07f),
        scrim = Color.Black.copy(alpha = 0.65f)
    ) else copy(
        bg = Color(0xFFE3E6F2),
        ink = Color(0xFF3A4156),
        sub = Color(0xFF8A90A6),
        line = Color(0xFFD5D9E6),
        track = Color(0xFFC9CEE0),
        card = Color(0xFFE7EAF4),
        sheet = Color(0xFFE7EAF4),
        glass = Color(0xFFE7EAF4),
        glassBorder = Color(0xFFFFFFFF),
        sheen = Color.White.copy(alpha = 0.50f),
        scrim = Color.Black.copy(alpha = 0.45f)
    )
    else -> this
}
