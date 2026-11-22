package com.alvand.player.player

import kotlin.test.Test
import kotlin.test.assertEquals

import kotlin.test.assertTrue

/**
 * آزمون رمزگشای استریم زنده — بدون شبکه: فقط قراردادهای عمومیِ کلاس.
 * تست اتصال واقعی در `HttpStreamDecoderLiveTest` (سرویس اینترنت لازم دارد) است.
 */
class HttpStreamDecoderTest {

    @Test
    fun `non http urls are rejected`() {
        assertEquals(null, HttpStreamDecoder.tryCreate("C:\\Music\\a.mp3", null))
        assertEquals(null, HttpStreamDecoder.tryCreate("file:///x.mp3", null))
    }

    @Test
    fun `aac and hls urls are rejected without codec`() {
        // m3u8 و AAC هنوز رمزگشا ندارند — باید null برود تا موتور پیام صادقانه بدهد
        assertEquals(null, HttpStreamDecoder.tryCreate("https://x.com/live.m3u8", "application/vnd.apple.mpegurl"))
        assertEquals(null, HttpStreamDecoder.tryCreate("https://x.com/live.aac", "audio/aac"))
    }

    @Test
    fun `unreachable host fails gracefully to null - no exception escapes`() {
        // دامنهٔ بی‌معنی: باید null برگردد، هرگز Exception بالا نیاید و آپ کش نکند
        val start = System.currentTimeMillis()
        val dec = runCatching { HttpStreamDecoder.tryCreate("https://x.invalid/stream-mp3", null) }
        assertTrue(dec.isSuccess, "no exception should escape tryCreate")
        assertEquals(null, dec.getOrNull(), "unreachable host must yield null")
        assertTrue(System.currentTimeMillis() - start < 20_000, "connection attempt must not hang forever")
    }
}
