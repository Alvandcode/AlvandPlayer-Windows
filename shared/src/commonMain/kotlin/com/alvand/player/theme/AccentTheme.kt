package com.alvand.player.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.alvand.player.data.AccentThemeMode

/**
 * یک تم رنگی: رنگ accent در حالت روشن/تیره به‌علاوهٔ نسخهٔ عمیق‌تر برای گرادیان پس‌زمینه.
 */
@Immutable
data class AccentTheme(
    val id: Int,
    val light: Color,
    val dark: Color,
    val lightDeep: Color,
    val darkDeep: Color
) {
    fun accent(isDark: Boolean): Color = if (isDark) dark else light
    fun deep(isDark: Boolean): Color = if (isDark) darkDeep else lightDeep

    /** آیا تم رنگی است یا مینیمال سیاه‌وسفید؟ */
    val isColored: Boolean get() = id != AccentThemeMode.MONO
}

/** فهرست تم‌های رنگی — ترتیب با [AccentThemeMode] یکی است. */
val AccentThemes: List<AccentTheme> = listOf(
    // مینیمال سیاه‌وسفید (پیش‌فرض) — همان رفتار قبلی
    AccentTheme(
        id = AccentThemeMode.MONO,
        light = MonoInk,
        dark = AlvandLavender,
        lightDeep = MonoInk,
        darkDeep = ArtDark2
    ),
    // سلطنتی — بنفش الوند
    AccentTheme(
        id = AccentThemeMode.ROYAL,
        light = Color(0xFF6C4CF1),
        dark = Color(0xFFB9A7FF),
        lightDeep = Color(0xFF1B1040),
        darkDeep = Color(0xFF160C33)
    ),
    // غروب — نارنجی/صورتی گرم
    AccentTheme(
        id = AccentThemeMode.SUNSET,
        light = Color(0xFFE8590C),
        dark = Color(0xFFFFB088),
        lightDeep = Color(0xFF3A1206),
        darkDeep = Color(0xFF2E0E04)
    ),
    // اقیانوس — فیروزه‌ای/آبی خنک
    AccentTheme(
        id = AccentThemeMode.OCEAN,
        light = Color(0xFF0E7490),
        dark = Color(0xFF67E8F9),
        lightDeep = Color(0xFF04222C),
        darkDeep = Color(0xFF031B23)
    ),
    // ---- سبک‌های ترند (windows-only) ----
    // سایبرپانک — نئون سرخابی، پس‌زمینهٔ بنفش‌تیرهٔ برق‌دار
    AccentTheme(
        id = AccentThemeMode.CYBER,
        light = Color(0xFFD3188C),
        dark = Color(0xFFFF2E97),
        lightDeep = Color(0xFF2A0A2E),
        darkDeep = Color(0xFF18051E)
    ),
    // توکیو نایت — نیلی/بنفش شبانه (پالت محبوب توسعه‌دهنده‌ها)
    AccentTheme(
        id = AccentThemeMode.TOKYO,
        light = Color(0xFF565F89),
        dark = Color(0xFF7C87FF),
        lightDeep = Color(0xFF1A1B2E),
        darkDeep = Color(0xFF16161F)
    ),
    // شفق قطبی — سبز-فیروزه‌ای مرواریدی
    AccentTheme(
        id = AccentThemeMode.AURORA,
        light = Color(0xFF0E9F6E),
        dark = Color(0xFF5EEAD4),
        lightDeep = Color(0xFF04231D),
        darkDeep = Color(0xFF031A16)
    ),
    // نورد — یخی سرد و آرام
    AccentTheme(
        id = AccentThemeMode.NORD,
        light = Color(0xFF4C7FA1),
        dark = Color(0xFF88C0D0),
        lightDeep = Color(0xFF2E3440),
        darkDeep = Color(0xFF21262F)
    ),
    // رزگلد — طلایی-صورتی گرم و لوکس
    AccentTheme(
        id = AccentThemeMode.ROSE,
        light = Color(0xFFB76E79),
        dark = Color(0xFFF3B0C3),
        lightDeep = Color(0xFF3A1520),
        darkDeep = Color(0xFF2B0F18)
    ),
    // ماچا — سبز چای آرام‌بخش
    AccentTheme(
        id = AccentThemeMode.MATCHA,
        light = Color(0xFF5B8C51),
        dark = Color(0xFFA3D9A5),
        lightDeep = Color(0xFF1D2E18),
        darkDeep = Color(0xFF152216)
    ),
    // جمره/آتش — سرخ-نارنجی گداخته
    AccentTheme(
        id = AccentThemeMode.EMBER,
        light = Color(0xFFC2410C),
        dark = Color(0xFFF97316),
        lightDeep = Color(0xFF2E0D04),
        darkDeep = Color(0xFF1F0903)
    ),
    // نئون نیمه‌شب — آبی الکتریکی
    AccentTheme(
        id = AccentThemeMode.MIDNIGHT,
        light = Color(0xFF1D4ED8),
        dark = Color(0xFF60A5FA),
        lightDeep = Color(0xFF0B1226),
        darkDeep = Color(0xFF080D1C)
    )
)

fun accentThemeAt(id: Int): AccentTheme =
    AccentThemes.firstOrNull { it.id == id } ?: AccentThemes[0]

/**
 * پالت را با رنگ تم آراسته می‌کند تا حالت شیشه‌ای «رنگی» شود.
 * برای تم مینیمال بدون تغییر برمی‌گردد.
 */
fun AlvandPalette.tintedWith(accent: AccentTheme, isDark: Boolean): AlvandPalette {
    if (!accent.isColored) return this
    val a = accent.accent(isDark)
    return copy(
        bg = lerp(bg, a, 0.05f),
        card = lerp(card, a, 0.09f),
        sheet = lerp(sheet, a, 0.06f),
        glass = lerp(glass, a, 0.18f),
        glassBorder = lerp(glassBorder, a, 0.38f),
        sheen = lerp(sheen, a, 0.28f)
    )
}
