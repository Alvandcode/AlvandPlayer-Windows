package com.alvand.player.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alvand.player.i18n.LocalStrings
import com.alvand.player.library.LibraryFilter
import com.alvand.player.model.Song
import com.alvand.player.ui.components.ArtworkThumb
import com.alvand.player.ui.components.typingFocus
import com.alvand.player.ui.components.rememberArtwork
import com.alvand.player.ui.icons.Radio
import com.alvand.player.ui.theme.LocalAP

/**
 * صفحهٔ رادیو — موبه‌مو از روی طرح: تیتر، پیام صادقانه دربارهٔ نبودِ استریم، و
 * «ایستگاه‌هایی» که **واقعی** هستند: هر خوانندهٔ کتابخانهٔ خودِ کاربر یک ایستگاه
 * است (با کلیک، همهٔ آهنگ‌های او پخش می‌شود).
 *
 * چرا این‌طور؟ رادیوی اینترنتی به سرویس آنلاین نیاز دارد و برنامه عمداً هیچ سرویس
 * ابری ندارد؛ پس به‌جای ساختن ایستگاه‌های ساختگی، همان چیزی را نشان می‌دهیم که
 * واقعاً کار می‌کند.
 */
@Composable
fun RadioPage(
    songs: List<Song>,
    onPlaySongs: (List<Song>) -> Unit,
    onPlayStation: (OnlineStation) -> Unit = {},
    currentIsRemote: Boolean = false,
    currentStationUrl: String? = null,
    customStations: List<Pair<String, String>> = emptyList(),
    onAddStation: (String, String) -> Unit = { _, _ -> },
    onRemoveStation: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val pal = LocalAP.current
    var showAddStation by remember { mutableStateOf(false) }
    var addName by remember { mutableStateOf(TextFieldValue("")) }
    var addUrl by remember { mutableStateOf(TextFieldValue("")) }
    val artists = remember(songs) {
        LibraryFilter.groupByArtist(songs).sortedByDescending { it.songs.size }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            s.navRadio,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = pal.ink
        )

        // ---- ایستگاه‌های آنلاین ----
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                s.onlineStations,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = pal.ink,
                modifier = Modifier.weight(1f)
            )
            // افزودن ایستگاه دلخواه — کاربر آدرس هر رادیویی (مثلاً فارسی) را اضافه می‌کند
            IconButton(onClick = { showAddStation = true }) {
                Icon(Icons.Default.Add, contentDescription = s.addStation, tint = pal.sub)
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            customStations.forEach { (name, url) ->
                val isCurrent = currentIsRemote && currentStationUrl == url
                CustomStationCard(
                    name = name,
                    url = url,
                    isCurrent = isCurrent,
                    onRemove = { onRemoveStation(url) },
                    onClick = {
                        onPlayStation(
                            OnlineStation(
                                name = name, nameFa = name,
                                genre = "Custom", genreFa = "دلخواه",
                                url = url, color = 0xFF6E4A8C
                            )
                        )
                    }
                )
            }
            OnlineStations.all.forEach { station ->
                val isCurrent = currentIsRemote && currentStationUrl == station.url
                OnlineStationCard(
                    station = station,
                    isPersian = s.language == "fa",
                    isCurrent = isCurrent,
                    onClick = { onPlayStation(station) }
                )
            }
        }

        RadioNotice(text = s.radioEmpty)

        if (artists.isNotEmpty()) {
            Text(
                s.cardRadioSub,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = pal.ink
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(artists, key = { it.name }) { group ->
                    StationCard(
                        artist = group.name,
                        count = group.songs.size,
                        artworkUri = group.songs.firstOrNull()?.uri,
                        onClick = { onPlaySongs(group.songs) }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    // دیالوگ افزودن ایستگاه دلخواه
    if (showAddStation) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showAddStation = false }
        ) {
            Column(Modifier.background(pal.track).padding(20.dp).width(360.dp)) {
                Text(s.addStation, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = pal.ink)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = addName,
                    onValueChange = { addName = it },
                    label = { Text(s.stationName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().typingFocus()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = addUrl,
                    onValueChange = { addUrl = it },
                    label = { Text(s.stationUrl) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().typingFocus()
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.align(Alignment.End)) {
                    TextButton(onClick = { showAddStation = false }) { Text(s.cancel) }
                    TextButton(
                        onClick = {
                            val n = addName.text.trim()
                            val u = addUrl.text.trim()
                            if (n.isNotEmpty() && (u.startsWith("http://") || u.startsWith("https://"))) {
                                onAddStation(n, u)
                                addName = TextFieldValue("")
                                addUrl = TextFieldValue("")
                                showAddStation = false
                            }
                        }
                    ) { Text(s.add) }
                }
            }
        }
    }
}

@Composable
private fun RadioNotice(text: String) {
    val pal = LocalAP.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(pal.glass)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFFBE123C)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Radio,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text,
            fontSize = 13.sp,
            color = pal.sub,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StationCard(
    artist: String,
    count: Int,
    artworkUri: String?,
    onClick: () -> Unit
) {
    val pal = LocalAP.current
    val gradient = gradientFor(artist)
    Column(
        Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            val artwork by rememberArtwork(artworkUri)
            if (artwork != null) {
                Image(
                    bitmap = artwork!!,
                    contentDescription = artist,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                )
            }
            Text(
                artist,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(10.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "$count آهنگ",
            fontSize = 11.sp,
            color = pal.sub
        )
    }
}

/**
 * کارت ایستگاه آنلاین — رنگ اختصاصی هر ایستگاه، نشانگر «زنده»، و حالت انتخاب‌شده.
 * کلیک ⇒ پخش مستقیم استریم MP3 با موتور پخش (HttpStreamDecoder).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineStationCard(
    station: OnlineStation,
    isPersian: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val pal = LocalAP.current
    val s = LocalStrings.current
    val accentColor = Color(station.color)
    Column(
        Modifier
            .width(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCurrent) accentColor.copy(alpha = 0.22f) else pal.glass)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(accentColor, accentColor.copy(alpha = 0.55f)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Radio,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
            // نشان «زنده» گوشهٔ بالا
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isCurrent) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.7f))
                )
                Text(
                    s.radioLive,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (isPersian) station.nameFa else station.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = pal.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            if (isPersian) station.genreFa else station.genre,
            fontSize = 11.sp,
            color = pal.sub,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isCurrent) {
            Spacer(Modifier.height(4.dp))
            Text(
                s.radioPlayingNow,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor
            )
        }
    }
}

/** کارت ایستگاه دلخواه — با دکمهٔ حذف گوشهٔ بالا */
@Composable
private fun CustomStationCard(
    name: String,
    url: String,
    isCurrent: Boolean,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    val pal = LocalAP.current
    val s = LocalStrings.current
    val accentColor = Color(0xFF6E4A8C)
    Column(
        Modifier
            .width(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCurrent) accentColor.copy(alpha = 0.22f) else pal.glass)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(accentColor, accentColor.copy(alpha = 0.55f))))
        ) {
            Icon(
                Icons.Filled.Radio,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(28.dp)
            )
            // حذف ایستگاه
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(onClick = onRemove)
                    .padding(3.dp)
            ) {
                Text("✕", fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(2.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            name,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = pal.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            url.removePrefix("https://").removePrefix("http://").take(28),
            fontSize = 10.sp,
            color = pal.sub,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isCurrent) {
            Spacer(Modifier.height(4.dp))
            Text(
                s.radioPlayingNow,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor
            )
        }
    }
}