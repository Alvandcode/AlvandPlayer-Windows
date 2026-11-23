package com.alvand.player.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.alvand.player.data.UiSkinMode
import com.alvand.player.ui.theme.LocalAP
import com.alvand.player.ui.theme.LocalSkin

/**
 * چیپ انتخاب — قرصی‌شکل با شخصیت پوسته:
 *
 * • شیشه‌مایع: قرص نیمه‌شفاف با لبهٔ روشن (سبک Apple، عکس مرجع ۱)
 * • نئومورفیک: قرص همرنگ پس‌زمینهٔ بیرون‌زدهٔ نرم با سایهٔ جفتی؛ حالت انتخاب
 *   فرورفته و تیره است (عکس مرجع ۲)
 * • تخت: مات با خط ظریف
 */
@Composable
fun SelectChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    onClick: () -> Unit
) {
    val pal = LocalAP.current
    val skin = LocalSkin.current
    val shape = RoundedCornerShape(50)

    val pad = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)

    val rowModifier = when (skin) {
        UiSkinMode.NEUMORPH -> if (selected) {
            // فرورفته و تیره — مثل پیل فعال در عکس مرجع
            modifier
                .clip(shape)
                .clickable(onClick = onClick)
                .background(pal.ink, shape)
                .then(pad)
        } else {
            // بیرون‌زدهٔ نرم — همرنگ پس‌زمینه با سایهٔ جفتی
            modifier
                .clip(shape)
                .clickable(onClick = onClick)
                .background(pal.bg, shape)
                .neumorphBackdrop(shape, pal.isDark, strength = 0.75f, cornerRadius = 50.dp)
                .then(pad)
        }
        UiSkinMode.FLAT -> modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .background(if (selected) pal.ink else pal.glass, shape)
            .border(1.dp, if (selected) pal.ink else pal.line, shape)
            .then(pad)
        else -> modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .background(if (selected) pal.ink else pal.glass, shape)
            .border(1.dp, if (selected) pal.ink else pal.glassBorder, shape)
            .then(pad)
    }

    Row(
        rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (dotColor != null) {
            androidx.compose.foundation.layout.Box(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) pal.bg else pal.ink
        )
    }
}
