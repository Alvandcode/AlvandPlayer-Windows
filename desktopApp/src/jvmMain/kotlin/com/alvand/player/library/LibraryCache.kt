package com.alvand.player.library

import com.alvand.player.model.Song
import com.alvand.player.system.AppPaths
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * کش کتابخانه روی دیسک — نتیجهٔ آخرین اسکن کامل.
 *
 * چرا؟ تا الان کتابخانه **هیچ‌جا ذخیره نمی‌شد** و در هر بار اجرا، کل ریشه‌ها
 * دوباره پیمایش و تگِ هزاران فایل خوانده می‌شد؛ نتیجه: شروعِ چندده‌ثانیه‌ای.
 * با این کش، کتابخانه در لحظهٔ اول برمی‌گردد و اسکن فقط برای تازه‌سازی
 * (یا اولین اجرا) انجام می‌شود. هر اسکن کامل، کش را بازنویسی می‌کند.
 *
 * قالب: هر آهنگ یک خط؛ فیلدها با `|` جدا و با `\` escape می‌شوند.
 */
object LibraryCache {

    private const val HEADER = "alvand-library-v1"

    fun file(): Path = AppPaths.appData.resolve("library-cache.txt")

    fun save(songs: List<Song>) {
        val target = file()
        runCatching {
            Files.createDirectories(target.parent)
            val tmp = target.resolveSibling(target.fileName.toString() + ".tmp")
            newBufferedWriter(tmp).use { w ->
                w.write(HEADER)
                w.write("\n")
                for (s in songs) {
                    w.write(
                        listOf(
                            s.id.toString(),
                            escape(s.title),
                            escape(s.artist),
                            escape(s.album),
                            escape(s.uri),
                            s.durationMs.toString(),
                            escape(s.genre),
                            s.mimeHint?.let(::escape).orEmpty(),
                            s.replayGainDb?.toString().orEmpty()
                        ).joinToString("|")
                    )
                    w.write("\n")
                }
            }
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    /** @return آهنگ‌های کش‌شده، یا null اگر کش نبود/خراب بود */
    fun load(): List<Song>? {
        val target = file()
        if (!Files.exists(target)) return null
        return runCatching {
            val lines = Files.readAllLines(target)
            if (lines.firstOrNull() != HEADER) return null
            lines.drop(1).filter { it.isNotBlank() }.mapNotNull { line ->
                val f = splitUnescaped(line)
                if (f.size != 9) return@mapNotNull null
                val id = f[0].toLongOrNull() ?: return@mapNotNull null
                val duration = f[5].toLongOrNull() ?: 0L
                Song(
                    id = id,
                    title = unescape(f[1]),
                    artist = unescape(f[2]),
                    album = unescape(f[3]),
                    uri = unescape(f[4]),
                    durationMs = duration,
                    isRemote = false,
                    mimeHint = f[7].takeIf { it.isNotBlank() }?.let(::unescape),
                    replayGainDb = f[8].toFloatOrNull(),
                    genre = unescape(f[6])
                )
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    // ---------------- escape ----------------

    private fun escape(s: String): String =
        s.replace("\\", "\\\\").replace("|", "\\|")

    private fun unescape(s: String): String {
        if ('\\' !in s) return s
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                sb.append(s[i + 1])
                i += 2
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString()
    }

    private fun splitUnescaped(line: String): List<String> {
        val out = ArrayList<String>(9)
        val sb = StringBuilder()
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\\' && i + 1 < line.length) {
                sb.append(c).append(line[i + 1])
                i += 2
            } else if (c == '|') {
                out.add(sb.toString())
                sb.setLength(0)
                i++
            } else {
                sb.append(c)
                i++
            }
        }
        out.add(sb.toString())
        return out
    }

    private fun newBufferedWriter(p: Path) =
        Files.newBufferedWriter(p, Charsets.UTF_8)
}
