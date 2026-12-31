package com.yoghurt.player.presentation.components

import android.content.ContentUris
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yoghurt.player.R
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.presentation.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cover art that fills [modifier]; shows a green placeholder when a file has none. */
@Composable
fun Cover(song: Song, modifier: Modifier, corner: Dp = 9.dp) {
    val resolver = LocalContext.current.contentResolver
    val image by produceState<ImageBitmap?>(null, song.id, song.albumId) {
        value = null
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (Build.VERSION.SDK_INT >= 29) {
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, song.id)
                    resolver.loadThumbnail(uri, Size(720, 720), null).asImageBitmap()
                } else {
                    val uri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), song.albumId)
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                }
            }.getOrNull() // no artwork is normal
        }
    }
    Box(modifier.clip(RoundedCornerShape(corner)).background(FeaturedGreen), Alignment.Center) {
        val loaded = image
        if (loaded != null) Image(loaded, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else YoIcon(R.drawable.ic_music, null, Peach, 20.dp)
    }
}

@Composable
fun Artwork(song: Song, side: Dp = 43.dp, corner: Dp = 9.dp) = Cover(song, Modifier.size(side), corner)

fun time(ms: Long) = "%d:%02d".format(ms / 60000, ms / 1000 % 60)

val LocalSongMenu = staticCompositionLocalOf<(Song) -> Unit> { {} }

@Composable
fun TrackRow(song: Song, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val openMenu = LocalSongMenu.current
    Column {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 57.dp).padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Artwork(song)
            Spacer(Modifier.width(12.dp))
            TitleDetail(song.title, song.artist, Modifier.weight(1f))
            if (trailing != null) trailing() else IconButton({ openMenu(song) }) {
                YoIcon(R.drawable.ic_ellipsis_vertical, "Options for ${song.title}", LocalPalette.current.muted, 19.dp)
            }
        }
        HairLine()
    }
}

@Composable
fun SongList(songs: List<Song>, onPlay: (List<Song>, Int) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier) {
        itemsIndexed(songs, key = { _, s -> s.id }) { i, song -> TrackRow(song, { onPlay(songs, i) }) }
    }
}
