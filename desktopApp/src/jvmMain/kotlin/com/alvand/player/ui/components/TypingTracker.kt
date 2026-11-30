package com.alvand.player.ui.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged

/**
 * ردیابی سراسری «آیا الان فوکوس روی یک فیلد متنی است؟».
 *
 * قیف سراسری شورت‌کات کیبورد (`onPreviewKeyEvent` در Main.kt) قبل از مصرفِ
 * کلیدهای جهت‌دار توسط خود فیلد اجرا می‌شود؛ بدون این پرچم، کلید چپ/راست
 * وسط تایپ شدن به «آهنگ قبلی/بعدی» تبدیل می‌شد و کرت در فیلد جابجا نمی‌شد.
 */
object TypingTracker {

    /** وقتی هر فیلد متنی فوکوس بگیرد true، وقتی فوکوس را از دست بدهد false */
    val isTyping = mutableStateOf(false)
}

/**
 * به یک فیلد متنی وصل کنید تا وضعیت تایپ را به‌روز نگه دارد —
 * روی `modifier` خود TextField (نه والدش) تا دقیقاً فوکوسِ خود فیلد باشد.
 */
fun Modifier.typingFocus(): Modifier = onFocusChanged {
    TypingTracker.isTyping.value = it.isFocused
}
