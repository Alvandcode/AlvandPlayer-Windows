package com.alvand.player.theme

import androidx.compose.ui.graphics.Color
import com.alvand.player.data.UiSkinMode

/**
 * پوسته (اسکین) یوآی — برخلاف «تم رنگی» که فقط رنگ accent را عوض می‌کند،
 * پوسته شخصیت سطح‌ها را عوض می‌کند: شیشه‌ای، تخت مات، یا کاغذی گرم.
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
    // شیشه‌ای — پیش‌فرض: سطوح نیمه‌شفاف و برق لبه
    UiSkin(UiSkinMode.GLASS, light = Color(0xB8FFFFFF), dark = Color(0x33FFFFFF)),
    // تخت — مات کامل، بدون شفافیت و برق
    UiSkin(UiSkinMode.FLAT, light = Color(0xFFFFFFFF), dark = Color(0xFF1C1C24)),
    // کاغذی/استودیویی — گرمِ کرم (روشن) یا قهوه‌ای گرم (تیره)
    UiSkin(UiSkinMode.PAPER, light = Color(0xFFFBF5EA), dark = Color(0xFF201812))
)

fun uiSkinAt(id: Int): UiSkin = UiSkins.firstOrNull { it.id == id } ?: UiSkins[0]

/**
 * پالت را به پوستهٔ داده‌شده تبدیل می‌کند. برای پوستهٔ شیشه‌ای بدون تغییر.
 * ترتیب اعمال در تم: skinned() اول، tintedWith() بعد — تا رنگ accent هم روی
 * سطح‌های پوسته بنشیند.
 */
fun AlvandPalette.skinned(skinId: Int): AlvandPalette = when (skinId) {
    // تخت/مات: شیشهٔ شفاف و برق لبه حذف، همهٔ سطح‌ها مات کامل
    UiSkinMode.FLAT -> copy(
        glass = if (isDark) Color(0xFF1C1C24) else Color.White,
        glassBorder = if (isDark) Color(0xFF32323E) else Color(0xFFE2E2E8),
        sheen = Color.Transparent,
        sheet = if (isDark) Color(0xFF1C1C24) else Color.White,
        scrim = scrim.copy(alpha = scrim.alpha * 0.8f)
    )
    // کاغذی/استودیویی: پالت گرم — کرم کاغذی در روشن، قهوه‌ای گرم در تیره
    UiSkinMode.PAPER -> if (isDark) copy(
        bg = Color(0xFF14100B),
        ink = Color(0xFFEFE6D6),
        sub = Color(0xFFB8A88E),
        line = Color(0x40E8C99A),
        track = Color(0x4DE8C99A),
        card = Color(0xFF201812),
        sheet = Color(0xF5201812),
        glass = Color(0x2EE8C99A),
        glassBorder = Color(0x47E8C99A),
        sheen = Color(0x2AE8C99A),
        scrim = Color.Black.copy(alpha = 0.65f)
    ) else copy(
        bg = Color(0xFFEFE6D8),
        ink = Color(0xFF2B2417),
        sub = Color(0xFF6B5D4A),
        line = Color(0xFFDCCEB8),
        track = Color(0xFFCBBB9F),
        card = Color(0xFFFBF5EA),
        sheet = Color(0xFFF9F2E5),
        glass = Color(0xF2F9F2E5),
        glassBorder = Color(0xFFE3D6C0),
        sheen = Color(0x55FFFFFF),
        scrim = Color.Black.copy(alpha = 0.32f)
    )
    // شیشه‌ای — همان پالت پایه
    else -> this
}
