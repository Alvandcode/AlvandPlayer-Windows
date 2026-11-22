package com.alvand.player.data

/** حالت تم: ۰=سیستم، ۱=روشن، ۲=تیره */
object ThemeMode {
    const val SYSTEM = 0
    const val LIGHT = 1
    const val DARK = 2
}

/** پوستهٔ یوآی: ۰=شیشه‌ای (پیش‌فرض)، ۱=تخت/مات، ۲=کاغذی/استودیویی */
object UiSkinMode {
    const val GLASS = 0      // شیشه‌مایع
    const val FLAT = 1       // تخت مات
    const val NEUMORPH = 2   // نئومورفیک
    const val COUNT = 3
}

/** تم رنگی: ۰=مینیمال، ۱=سلطنتی، ۲=غروب، ۳=اقیانوس، ۴..۱۱=سبک‌های ترند */
object AccentThemeMode {
    const val MONO = 0
    const val ROYAL = 1
    const val SUNSET = 2
    const val OCEAN = 3
    const val CYBER = 4      // Cyberpunk Neon — نئون سرخابی/فیروزه‌ای روی تیره
    const val TOKYO = 5      // Tokyo Night — بنفش/نیلی شبانهٔ توکیو
    const val AURORA = 6     // Aurora — سبز-فیروزه‌ای شفق قطبی
    const val NORD = 7       // Nord — یخیِ سردِ پالت Nord
    const val ROSE = 8       // Rose Gold — طلایی-صورتی گرم
    const val MATCHA = 9     // Matcha — سبز چای ملایم
    const val EMBER = 10     // Ember — آتشِ سرخ-نارنجی تیره
    const val MIDNIGHT = 11  // Midnight Neon — آبی الکتریکی نیمه‌شب
    const val COUNT = 12
}
