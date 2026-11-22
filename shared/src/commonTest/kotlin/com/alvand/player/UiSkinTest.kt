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
    fun `unknown skin id falls back to glass untouched`() {
        assertSame(LightPalette, LightPalette.skinned(99))
        assertSame(DarkPalette, DarkPalette.skinned(99))
    }

    @Test
    fun `liquid glass is more translucent and glossier than base`() {
        val glass = LightPalette.skinned(UiSkinMode.GLASS)
        assertTrue(glass.glass.alpha < LightPalette.glass.alpha, "liquid glass must be more transparent")
        assertTrue(glass.sheen.alpha > LightPalette.sheen.alpha, "liquid glass sheen must be stronger")
        val glassDark = DarkPalette.skinned(UiSkinMode.GLASS)
        assertTrue(glassDark.glass.alpha < DarkPalette.glass.alpha)
        assertTrue(glassDark.sheen.alpha > DarkPalette.sheen.alpha)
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
    fun `neumorph surfaces blend into background`() {
        val neu = LightPalette.skinned(UiSkinMode.NEUMORPH)
        assertEquals(1f, neu.glass.alpha, "neumorph glass must be opaque")
        assertEquals(neu.card, neu.glass, "neumorph card and glass must match")
        assertTrue(neu.card != neu.bg, "cards slightly lighter than bg like reference")
        assertEquals(1f, neu.glassBorder.alpha, "neumorph light edge must be opaque white")
        val neuDark = DarkPalette.skinned(UiSkinMode.NEUMORPH)
        assertEquals(1f, neuDark.glass.alpha)
        assertEquals(neuDark.card, neuDark.glass)
    }

    @Test
    fun `skinned then tinted keeps accent influence`() {
        val royal = accentThemeAt(1)
        val pal = DarkPalette.skinned(UiSkinMode.NEUMORPH).tintedWith(royal, isDark = true)
        // tint روی card اثر می‌گذارد حتی بعد از پوسته
        assertNotEquals(DarkPalette.skinned(UiSkinMode.NEUMORPH).card, pal.card)
    }
}
