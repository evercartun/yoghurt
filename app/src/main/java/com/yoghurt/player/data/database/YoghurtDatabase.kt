package com.yoghurt.player.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity data class PlaylistRow(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)
@Entity(
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [ForeignKey(entity = PlaylistRow::class, parentColumns = ["id"],
        childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE)]
)
data class EntryRow(val playlistId: Long, val songId: Long, val addedAt: Long)
@Entity data class FavouriteRow(@PrimaryKey val songId: Long)
@Entity data class StatRow(@PrimaryKey val songId: Long, val count: Int, val lastPlayed: Long)

@Dao
interface UserDao {
    @Query("SELECT * FROM PlaylistRow ORDER BY name") fun playlists(): Flow<List<PlaylistRow>>
    @Query("SELECT * FROM EntryRow ORDER BY addedAt") fun entries(): Flow<List<EntryRow>>
    @Query("SELECT * FROM FavouriteRow") fun favourites(): Flow<List<FavouriteRow>>
    @Query("SELECT * FROM StatRow") fun stats(): Flow<List<StatRow>>
    @Insert suspend fun create(row: PlaylistRow): Long
    @Query("UPDATE PlaylistRow SET name = :name WHERE id = :id") suspend fun rename(id: Long, name: String)
    @Query("DELETE FROM PlaylistRow WHERE id = :id") suspend fun delete(id: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(row: EntryRow)
    @Query("DELETE FROM EntryRow WHERE playlistId = :id AND songId = :songId") suspend fun remove(id: Long, songId: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun like(row: FavouriteRow)
    @Delete suspend fun unlike(row: FavouriteRow)
    @Query("SELECT * FROM StatRow WHERE songId = :id") suspend fun stat(id: Long): StatRow?
    @Upsert suspend fun save(row: StatRow)
}

@Database(entities = [PlaylistRow::class, EntryRow::class, FavouriteRow::class, StatRow::class],
    version = 1, exportSchema = false)
abstract class YoghurtDatabase : RoomDatabase() { abstract fun dao(): UserDao }
