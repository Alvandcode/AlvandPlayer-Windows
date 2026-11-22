package com.alvand.player.player

import javazoom.jl.decoder.Bitstream
import javazoom.jl.decoder.Decoder
import javazoom.jl.decoder.DecoderException
import javazoom.jl.decoder.Header
import javazoom.jl.decoder.SampleBuffer
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import javax.net.ssl.SSLSocketFactory

/**
 * رمزگشای **استریم زندهٔ رادیوی اینترنتی** (MP3 روی HTTP/HTTPS).
 *
 * چرا اتصال خام و نه `HttpURLConnection`؟ خیلی از سرورهای Icecast پاسخ را با
 * خط وضعیت «ICY 200 OK» می‌فرستند و کلاس جاوا این خط را نمی‌شناسد و IOException
 * «Invalid Http response» می‌دهد. با سوکت خام و خواندن دستی هدرها، هم HTTP و
 * هم ICY پذیرفته می‌شود — همان کاری که VLC و همهٔ پلیرهای رادیویی می‌کنند.
 *
 * قرارداد با موتور:
 *  - [isLive] = true ⇒ نوار پیشرفت/seek در UI خاموش می‌شود (hasKnownDuration=false)
 *  - [totalDurationMs] = 0
 *  - [readBlock] تا رسیدن دادهٔ شبکه چند میلی‌ثانیه منتظر می‌ماند؛ قطع شبکهٔ
 *    پیوسته پس از چند تلاش null برمی‌گرداند تا موتور مسیر عادی پایان را برود.
 */
class HttpStreamDecoder private constructor(
    private val stream: InputStream,
    private val socketToClose: Socket?
) : AudioDecoder {

    private var decoder = Decoder()
    private lateinit var bitstream: Bitstream
    private val samples: SampleBuffer
    private var pendingHeader: Header? = null
    private val detected: AudioFormat
    private var samplesPerFrame = 1L
    private var backlog = ShortArray(0)
    private var backlogPos = 0
    private var failures = 0
    private var closed = false

    init {
        val fresh = Bitstream(BufferedInputStream(stream, INPUT_BUFFER))
        bitstream = fresh
        val header = runCatching { fresh.readFrame() }.getOrNull()
            ?: throw IllegalArgumentException("not a live MP3 stream")
        samples = SampleBuffer(header.frequency(), if (header.mode() == Header.SINGLE_CHANNEL) 1 else 2)
        decoder.setOutputBuffer(samples)
        val channels = if (header.mode() == Header.SINGLE_CHANNEL) 1 else 2
        detected = AudioFormat(header.frequency(), channels, 16)
        samplesPerFrame = ((header.ms_per_frame() * header.frequency() / 1000.0).toInt()).coerceAtLeast(1).toLong()
        pendingHeader = header
    }

    override val format: AudioFormat get() = detected

    override val totalDurationMs: Long get() = 0L

    override fun isLive(): Boolean = true

    override fun seekTo(frame: Long) {
        // استریم زنده seek ندارد — عمداً no-op
    }

    override fun readBlock(maxFrames: Int): PcmBuffer? {
        if (closed) return null
        val want = maxFrames * detected.channels
        var guard = 0
        while (available() < want && guard++ < MAX_FRAMES_PER_BLOCK) {
            if (!decodeOneFrame()) {
                // شبکه گاهی کند است: قبل از اعلام پایان، کمی صبر و تلاش دوباره
                if (failures < RECONNECT_TRIES) {
                    Thread.sleep(40)
                    continue
                }
                return null
            }
        }
        val take = minOf(available(), want)
        if (take <= 0) return null

        val out = ByteArray(take * 2)
        var o = 0
        var i = backlogPos
        val end = backlogPos + take
        while (i < end) {
            val v = backlog[i].toInt()
            out[o++] = (v and 0xFF).toByte()
            out[o++] = ((v shr 8) and 0xFF).toByte()
            i++
        }
        backlogPos = i
        if (backlogPos >= backlog.size) {
            backlog = ShortArray(0)
            backlogPos = 0
        }
        return PcmBuffer(detected, out)
    }

    override fun close() {
        closed = true
        runCatching { bitstream.close() }
        runCatching { socketToClose?.close() }
        runCatching { stream.close() }
        resetBacklog()
    }

    // ---------------- internals (همان الگوی Mp3Decoder) ----------------

    private fun available(): Int = backlog.size - backlogPos

    private fun decodeOneFrame(): Boolean {
        val header = pendingHeader ?: runCatching { bitstream.readFrame() }.getOrNull() ?: return false
        pendingHeader = null
        return try {
            samples.clear_buffer()
            decoder.decodeFrame(header, bitstream)
            runCatching { bitstream.closeFrame() }
            val n = samples.bufferLength
            if (n > 0) {
                append(samples.buffer, n)
                failures = 0
            }
            true
        } catch (e: DecoderException) {
            runCatching { bitstream.closeFrame() }
            onFailure(e)
        } catch (e: RuntimeException) {
            runCatching { bitstream.closeFrame() }
            onFailure(e)
        }
    }

    private fun onFailure(e: Exception): Boolean {
        if (++failures > MAX_DECODE_FAILURES) throw e
        return true
    }

    private fun resetBacklog() {
        backlog = ShortArray(0)
        backlogPos = 0
        runCatching { samples.clear_buffer() }
    }

    private fun append(src: ShortArray, n: Int) {
        val have = available()
        val merged = ShortArray(have + n)
        System.arraycopy(backlog, backlogPos, merged, 0, have)
        System.arraycopy(src, 0, merged, have, n)
        backlog = merged
        backlogPos = 0
    }

    companion object {

        /** ساخت رمزگشای استریم؛ null یعنی این URL پخش‌پذیر نیست (فرمت/دسترسی) */
        fun tryCreate(uri: String, mimeHint: String?): HttpStreamDecoder? {
            if (!uri.startsWith("http://", true) && !uri.startsWith("https://", true)) return null
            // فقط استریم MP3 — AAC/HLS (m3u8) هنوز رمزگشا ندارد
            val lower = uri.lowercase()
            val mimeLower = mimeHint?.lowercase().orEmpty()
            val mp3ish = lower.endsWith(".mp3") || "mp3" in lower || mimeLower.contains("mpeg") ||
                mimeLower.contains("mp3") || mimeHint == null
            if (!mp3ish) return null
            return runCatching { openStream(uri) }.getOrNull()?.let { (input, socket) ->
                runCatching { HttpStreamDecoder(input, socket) }.getOrNull() ?: run {
                    runCatching { input.close() }
                    runCatching { socket?.close() }
                    null
                }
            }
        }

        /**
         * GET خام روی سوکت: هم `HTTP/1.x 200` و هم `ICY 200 OK` را می‌پذیرد و
         * هدرها را می‌خواند تا خط خالی؛ سپس InputStream بدنه برمی‌گردد.
         * ریدایرکت (302) تا دو مرحله دنبال می‌شود.
         */
        private fun openStream(uri: String, redirects: Int = 0): Pair<InputStream, Socket?> {
            if (redirects > 2) throw java.io.IOException("too many redirects")
            val url = URL(uri)
            val ssl = url.protocol.equals("https", true)
            val port = if (url.port > 0) url.port else if (ssl) 443 else 80
            val socket = if (ssl) {
                SSLSocketFactory.getDefault().createSocket()
            } else {
                Socket()
            }
            socket.tcpNoDelay = true
            socket.connect(InetSocketAddress(url.host, port), 8_000)
            socket.soTimeout = 10_000

            val path = "${url.path.orEmpty()}${url.query?.let { "?$it" }.orEmpty()}"
            // ⚠️ نکتهٔ حیاتی: writer را **نباید** close کرد — بستن OutputStream
            // سوکت را هم می‌بندد و پاسخ هرگز خوانده نمی‌شود. فقط flush می‌کنیم.
            val writer = OutputStreamWriter(socket.getOutputStream(), Charsets.ISO_8859_1)
            writer.write("GET $path HTTP/1.0\r\n")
            writer.write("Host: ${url.host}\r\n")
            writer.write("User-Agent: AlvandPlayer/1.2.4\r\n")
            writer.write("Accept: */*\r\n")
            writer.write("Icy-MetaData: 0\r\n")
            writer.write("Connection: close\r\n\r\n")
            writer.flush()

            val reader = socket.getInputStream().buffered().let { buf ->
                // خواندن هدرها خط‌به‌خط تا خط خالی
                var status = ""
                var location: String? = null
                while (true) {
                    val line = readLine(buf) ?: break
                    if (status.isEmpty() && line.startsWith("HTTP")) status = line
                    if (status.isEmpty() && line.startsWith("ICY")) status = line
                    if (line.startsWith("Location:", true)) location = line.substringAfter(':').trim()
                    if (line.isBlank()) break
                }
                if (status.startsWith("30") && location != null) {
                    socket.close()
                    return openStream(location, redirects + 1)
                }
                buf
            }
            return reader to socket
        }

        /** خواندن یک خط HTTP تا CR LF (بدون محدودسازی ورودی اصلی) */
        private fun readLine(input: InputStream): String? {
            val sb = StringBuilder()
            while (true) {
                val c = input.read()
                if (c < 0) return if (sb.isEmpty()) null else sb.toString()
                if (c == '\n'.code) break
                if (c != '\r'.code) sb.append(c.toChar())
            }
            return sb.toString()
        }

        private const val INPUT_BUFFER = 1 shl 16
        private const val MAX_FRAMES_PER_BLOCK = 64
        private const val MAX_DECODE_FAILURES = 24
        private const val RECONNECT_TRIES = 12
    }
}
