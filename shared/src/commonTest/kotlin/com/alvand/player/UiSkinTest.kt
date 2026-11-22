package com.alvand.player.theme

import com.alvand.player.data.UiSkinMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class UiSkinTest {

    @Test
    fun `skin list matches mode count`() {
        assertEquals(UiSkinMode.COUNT, UiSkins.size)
        assertEquals(listOf(0, 1, 2), UiSkins.map { it.id })
    }

    @Test
    fun `glass skin leaves palettes untouched`() {
        assertSame(LightPalette, LightPalette.skinned(UiSkinMode.GLASS))
        assertSame(DarkPalette, DarkPalette.skinned(UiSkinMode.GLASS))
        assertSame(LightPalette, LightPalette.skinned(99)) // فالبک → شیشه‌ای
    }

    @Test
    fun `flat skin removes translucency and sheen`() {
        val flat = LightPalette.skinned(UiSkinMode.FLAT)
        assertEquals(1f, flat.glass.alpha, "flat glass must be opaque")
        assertEquals(0f, flat.sheen.alpha, "flat sheen must vanish")
        val flatDark = DarkPalette.skinned(UiSkinMode.FLAT)
        assertEquals(1f, flatDark.glass.alpha)
        assertEquals(1f, flatDark.sheet.alpha)
    }

    @Test
    fun `paper skin is warm in both schemes and differs from base`() {
        val paperLight = LightPalette.skinned(UiSkinMode.PAPER)
        val paperDark = DarkPalette.skinned(UiSkinMode.PAPER)
        // گرم بودن: قرمز بیشتر از آبی در پس‌زمینه
        assertTrue(paperLight.bg.red > paperLight.bg.blue, "paper light bg must be warm")
        assertTrue(paperDark.bg.red > paperDark.bg.blue, "paper dark bg must be warm")
        assertNotEquals(LightPalette.bg, paperLight.bg)
        assertNotEquals(DarkPalette.bg, paperDark.bg)
    }

    @Test
    fun `skinned then tinted keeps accent influence`() {
        val royal = accentThemeAt(1)
        val pal = DarkPalette.skinned(UiSkinMode.PAPER).tintedWith(royal, isDark = true)
        // tint روی card اثر می‌گذارد حتی بعد از پوسته
        assertNotEquals(DarkPalette.skinned(UiSkinMode.PAPER).card, pal.card)
    }
}
