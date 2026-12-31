package com.yoghurt.player.data.repository

import android.content.Context
import android.provider.MediaStore.Audio.Media
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.repository.MusicRepository
import com.yoghurt.player.domain.usecase.clean
import com.yoghurt.player.domain.usecase.dedupe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStoreMusicRepository(private val context: Context) : MusicRepository {
    override suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        val columns = arrayOf(Media._ID, Media.TITLE, Media.ARTIST, Media.ALBUM, Media.ALBUM_ID,
            Media.DURATION, Media.DATE_ADDED, Media.SIZE, Media.DISPLAY_NAME,
            @Suppress("DEPRECATION") Media.DATA)
        val cursor = context.contentResolver.query(
            Media.EXTERNAL_CONTENT_URI, columns, "${Media.IS_MUSIC} != 0", null, null
        ) ?: error("MediaStore did not answer")
        cursor.use { c ->
            val songs = mutableListOf<Song>()
            while (c.moveToNext()) {
                val file = c.getString(8).orEmpty()
                songs += Song(
                    id = c.getLong(0),
                    title = clean(c.getString(1), file.ifBlank { "Unknown title" }),
                    artist = clean(c.getString(2), "Unknown artist"),
                    album = clean(c.getString(3), "Unknown album"),
                    albumId = c.getLong(4), durationMs = c.getLong(5),
                    dateAdded = c.getLong(6), sizeBytes = c.getLong(7), fileName = file,
                    folder = c.getString(9)?.substringBeforeLast('/').orEmpty()
                )
            }
            dedupe(songs)
        }
    }
}
