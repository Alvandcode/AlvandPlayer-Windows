package com.alvand.player.ui

import com.alvand.player.data.UiSkinMode
import com.alvand.player.model.Song
import org.junit.Test
import java.io.File
import kotlin.test.assertTrue

/** موقت: رندر سه پوسته برای مقایسهٔ چشمی با عکس‌های مرجع */
class SkinPreviewTest {
    @Test
    fun `render the three skins`() {
        val songs = listOf(
            Song(1, "Midnight Drive", "Stellar Bloom", "Neon Skies", "C:/music/1.wav", 252_000, genre = "Electronic"),
            Song(2, "Better Days", "The Horizon", "Sunrise", "C:/music/2.wav", 222_000, genre = "Pop"),
            Song(3, "Lost in Space", "Echoes", "Deep Field", "C:/music/3.wav", 255_000, genre = "Ambient")
        )
        val shots = listOf(
            "50-skin-glass" to UiSkinMode.GLASS,
            "51-skin-flat" to UiSkinMode.FLAT,
            "52-skin-neumorph" to UiSkinMode.NEUMORPH
        ).map { (name, skin) ->
            ScreenshotTool.shellPage(
                name,
                com.alvand.player.ui.shell.Screen.HOME,
                uiSkinId = skin,
                songs = songs
            )
        }
        shots.forEach { path ->
            assertTrue(File(path).length() > 2000, "screenshot looks empty: $path")
            println("SHOT $path")
        }
    }
}
