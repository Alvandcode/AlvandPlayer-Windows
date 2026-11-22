package com.alvand.player.theme

import androidx.compose.ui.graphics.Color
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
    // شیشه‌مایع — ترنسلوسنتِ براق با هایلایت مایع (سبک Apple)
    UiSkin(UiSkinMode.GLASS, light = Color(0x8CFFFFFF), dark = Color(0x24FFFFFF)),
    // تخت — مات کامل، بدون شفافیت و برق
    UiSkin(UiSkinMode.FLAT, light = Color(0xFFFFFFFF), dark = Color(0xFF1C1C24)),
    // نئومورفیک — سطح همرنگ پس‌زمینه با لبهٔ نرم (Soft UI)
    UiSkin(UiSkinMode.NEUMORPH, light = Color(0xFFE4E9F2), dark = Color(0xFF262A33))
)

fun uiSkinAt(id: Int): UiSkin = UiSkins.firstOrNull { it.id == id } ?: UiSkins[0]

/**
 * پالت را به پوستهٔ داده‌شده تبدیل می‌کند.
 * ترتیب اعمال در تم: skinned() اول، tintedWith() بعد — تا رنگ accent هم روی
 * سطح‌های پوسته بنشیند.
 */
fun AlvandPalette.skinned(skinId: Int): AlvandPalette = when (skinId) {
    // شیشه‌مایع: شیشهٔ شفاف‌تر و براق‌تر، لبهٔ روشن و برق مایع پررنگ‌تر از پیش‌فرض
    UiSkinMode.GLASS -> copy(
        glass = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.55f),
        glassBorder = if (isDark) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.92f),
        sheen = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.70f)
    )
    // تخت/مات: شیشهٔ شفاف و برق لبه حذف، همهٔ سطح‌ها مات کامل
    UiSkinMode.FLAT -> copy(
        glass = if (isDark) Color(0xFF1C1C24) else Color.White,
        glassBorder = if (isDark) Color(0xFF32323E) else Color(0xFFE2E2E8),
        sheen = Color.Transparent,
        sheet = if (isDark) Color(0xFF1C1C24) else Color.White,
        scrim = scrim.copy(alpha = scrim.alpha * 0.8f)
    )
    // نئومورفیک: سطح همرنگ پس‌زمینه با لبهٔ روشن — بیرون‌زدگی نرم (Soft UI)
    UiSkinMode.NEUMORPH -> if (isDark) copy(
        bg = Color(0xFF262A33),
        ink = Color(0xFFE6EAF2),
        sub = Color(0xFF9AA3B2),
        line = Color(0xFF3A404D),
        track = Color(0xFF3A404D),
        card = Color(0xFF262A33),
        sheet = Color(0xFF262A33),
        glass = Color(0xFF262A33),
        glassBorder = Color(0xFF3F4654),
        sheen = Color.White.copy(alpha = 0.08f),
        scrim = Color.Black.copy(alpha = 0.65f)
    ) else copy(
        bg = Color(0xFFE4E9F2),
        ink = Color(0xFF2D3644),
        sub = Color(0xFF6A7482),
        line = Color(0xFFC8CDD8),
        track = Color(0xFFC8CDD8),
        card = Color(0xFFE4E9F2),
        sheet = Color(0xFFE4E9F2),
        glass = Color(0xFFE4E9F2),
        glassBorder = Color(0xFFFFFFFF),
        sheen = Color.White.copy(alpha = 0.55f),
        scrim = Color.Black.copy(alpha = 0.42f)
    )
    else -> this
}
