package com.alvand.player.ui.screens

/**
 * ایستگاه‌های رادیوی اینترنتی — همهٔ استریم‌ها **MP3 مستقیم** (HTTP/HTTPS) هستند
 * تا با رمزگشای خالص جاوا (JLayer) پخش شوند؛ بدون HLS و بدون کدک بومی.
 *
 * انتخاب‌ها به‌عنوان پلیرهای عمومیِ موسیقی شناخته‌شده‌اند (SomaFM، Radio Paradise،
 * SRG سوئیس، Classic FM، WWOZ) و رادیوهای خبری/سیاسی نیستند. با این حال،
 * دسترس‌پذیری نهایی به شبکه و سیاست فیلترینگِ لحظهٔ کاربر بستگی دارد؛ شکستِ
 * اتصال صادقانه در کارت «در حال پخش» نشان داده می‌شود.
 *
 * برای تست اتصال هر ایستگاه: `curl -sI <url>` باید `200/ICY` برگرداند.
 */
data class OnlineStation(
    val name: String,
    val nameFa: String,
    val genre: String,
    val genreFa: String,
    val url: String,
    val color: Long
)

object OnlineStations {

    val all: List<OnlineStation> = listOf(
        OnlineStation(
            "SomaFM Groove Salad", "سلام سلطنتی (Groove Salad)",
            "Downtempo / Chill", "دون‌تمپو / چیل‌اوت",
            "https://ice1.somafm.com/groovesalad-128-mp3", 0xFF2E7D62
        ),
        OnlineStation(
            "SomaFM Drone Zone", "زون مدیتیشن (Drone Zone)",
            "Ambient", "امبینت / فضاساز",
            "https://ice1.somafm.com/dronezone-128-mp3", 0xFF3A5E8C
        ),
        OnlineStation(
            "SomaFM Lush", "لوش (Lush)",
            "Vocal Chill", "چیل‌اوت با خواننده",
            "https://ice1.somafm.com/lush-128-mp3", 0xFF7A4A8C
        ),
        OnlineStation(
            "SomaFM Secret Agent", "مأمور مخفی (Secret Agent)",
            "Spy Jazz", "جاز مأموریت‌محور",
            "https://ice1.somafm.com/secretagent-128-mp3", 0xFF4A4A55
        ),
        OnlineStation(
            "SomaFM DEF CON Radio", "رادیو دیف‌کان (DEF CON)",
            "Electronic", "الکترونیک / هکری",
            "https://ice1.somafm.com/defcon-128-mp3", 0xFF1E6E5C
        ),
        OnlineStation(
            "SomaFM Beat Blender", "بلندر بیت (Beat Blender)",
            "Deep House", "دیپ هاوس",
            "https://ice1.somafm.com/beatblender-128-mp3", 0xFF8C4A3A
        ),
        OnlineStation(
            "SomaFM Fluid", "فلوید (Fluid)",
            "Instrumental Hip-Hop", "هیپ‌هاپ بی‌کلام",
            "https://ice1.somafm.com/fluid-128-mp3", 0xFF5A5A2E
        ),
        OnlineStation(
            "SomaFM Groove Salad Classic", "گریو سالاد کلاسیک",
            "Smooth Chill", "چیل کلاسیک",
            "https://ice1.somafm.com/gsclassic-128-mp3", 0xFF2E6E7D
        ),
        OnlineStation(
            "Radio Paradise Main Mix", "رادیو بهشت — میکس اصلی",
            "Eclectic Rock", "راک اکلتک",
            "https://stream.radioparadise.com/mp3-128", 0xFFB05A2E
        ),
        OnlineStation(
            "Radio Paradise Mellow Mix", "رادیو بهشت — ملایم",
            "Mellow Mix", "میکس ملایم",
            "https://stream.radioparadise.com/mellow-128", 0xFF8C8C4A
        ),
        OnlineStation(
            "Radio Paradise Rock Mix", "رادیو بهشت — راک",
            "Rock Mix", "میکس راک",
            "https://stream.radioparadise.com/rock-128", 0xFF8C2E2E
        ),
        OnlineStation(
            "Radio Swiss Jazz", "رادیو جاز سوئیس",
            "Jazz", "جاز کلاسیک",
            "https://stream.srg-ssr.ch/m/rsj/mp3_128", 0xFF2E5A8C
        ),
        OnlineStation(
            "Radio Swiss Classic", "رادیو کلاسیک سوئیس",
            "Classical", "موسیقی کلاسیک",
            "https://stream.srg-ssr.ch/m/rsc_de/mp3_128", 0xFF6E2E7D
        ),
        OnlineStation(
            "Radio Swiss Pop", "رادیو پاپ سوئیس",
            "Pop", "پاپ",
            "https://stream.srg-ssr.ch/m/rsp/mp3_128", 0xFF2E7D5A
        ),
        OnlineStation(
            "Classic FM", "کلاسیک FM بریتانیا",
            "Classical", "کلاسیک محبوب",
            "https://media-ice.musicradio.com/ClassicFMMP3", 0xFF8C5A2E
        ),
        OnlineStation(
            "WWOZ New Orleans", "رادیو نیواورلئان (WWOZ)",
            "Jazz & Blues", "جاز و بلوز",
            "https://wwoz-sc.streamguys1.com/wwoz-hi.mp3", 0xFF7D6E2E
        )
    )
}
