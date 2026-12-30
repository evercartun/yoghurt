package com.yoghurt.player.presentation.components

import android.content.ContentUris
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yoghurt.player.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun Artwork(song: Song, side: Dp = 48.dp) {
    val resolver = LocalContext.current.contentResolver
    val image by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, song.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (Build.VERSION.SDK_INT >= 29) {
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, song.id)
                    resolver.loadThumbnail(uri, Size(512, 512), null).asImageBitmap()
                } else {
                    val uri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), song.albumId)
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                }
            }.getOrNull() // no artwork is normal
        }
    }
    val size = Modifier.size(side)
    image?.let { Image(it, null, size) } ?: Text("♪", size)
}

fun time(ms: Long) = "%d:%02d".format(ms / 60000, ms / 1000 % 60)

val LocalSongMenu = staticCompositionLocalOf<(Song) -> Unit> { {} }

@Composable
fun SongList(songs: List<Song>, onPlay: (List<Song>, Int) -> Unit) {
    val openMenu = LocalSongMenu.current
    LazyColumn {
        itemsIndexed(songs, key = { _, s -> s.id }) { i, song ->
            ListItem(
                modifier = Modifier.clickable { onPlay(songs, i) },
                leadingContent = { Artwork(song) },
                headlineContent = { Text(song.title, maxLines = 1) },
                supportingContent = { Text(song.artist, maxLines = 1) },
                trailingContent = { TextButton({ openMenu(song) }) { Text("⋮") } }
            )
        }
    }
}
