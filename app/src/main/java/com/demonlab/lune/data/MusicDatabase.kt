package com.demonlab.lune.data

import androidx.room3.*

@Entity(tableName = "song_overrides")
data class SongOverride(
    @PrimaryKey val songId: Long, // Using MediaStore ID as primary key
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val genre: String? = null,
    val coverUri: String? = null,
    val isFavorite: Boolean = false
)

/**
 * An album the user liked, independent of its tracks. The identity is the
 * album artist plus the title, the same pair [Album.keyFor] uses.
 */
@Entity(tableName = "favorite_albums", primaryKeys = ["albumArtist", "albumTitle"])
data class FavoriteAlbum(
    val albumArtist: String,
    val albumTitle: String,
    val addedAt: Long = System.currentTimeMillis()
)

/** An album artist the user liked, keyed by the name the library shows. */
@Entity(tableName = "favorite_album_artists")
data class FavoriteAlbumArtist(
    @PrimaryKey val name: String,
    val addedAt: Long = System.currentTimeMillis()
)

/**
 * Tags the file reader supplies for the library, keyed by path and invalidated
 * by size + last-modified. Album artist falls back to the platform scanner when
 * this has nothing, so Opus files are not left without one.
 */
@Entity(tableName = "file_tag_cache")
data class FileTagCache(
    @PrimaryKey val path: String,
    val fileSize: Long,
    val lastModified: Long,
    val albumArtist: String? = null,
    val bitrate: Int? = null,
    val sampleRate: Int? = null,
    val bitDepth: Int? = null,
    val tagTitle: String? = null,
    val tagArtist: String? = null,
    val tagAlbum: String? = null,
    val tagGenre: String? = null,
    val tagTrack: Int? = null,
    /** Total tracks the tag claims for the album, null when the tag has none. */
    val totalTracks: Int? = null,
    val year: Int? = null,
    /** Reader version the row was read with; a different value means read it again. */
    @ColumnInfo(defaultValue = "0") val epoch: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface FileTagDao {
    @Query("SELECT * FROM file_tag_cache")
    suspend fun getAll(): List<FileTagCache>

    @Query("SELECT * FROM file_tag_cache WHERE path = :path")
    suspend fun get(path: String): FileTagCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: FileTagCache)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<FileTagCache>)

    @Query("DELETE FROM file_tag_cache WHERE path = :path")
    suspend fun delete(path: String)

    @Query("DELETE FROM file_tag_cache WHERE path IN (:paths)")
    suspend fun deleteAll(paths: List<String>)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_albums")
    suspend fun getAlbums(): List<FavoriteAlbum>

    @Query("SELECT * FROM favorite_album_artists")
    suspend fun getAlbumArtists(): List<FavoriteAlbumArtist>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addAlbum(album: FavoriteAlbum)

    @Delete
    suspend fun removeAlbum(album: FavoriteAlbum)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addAlbumArtist(artist: FavoriteAlbumArtist)

    @Delete
    suspend fun removeAlbumArtist(artist: FavoriteAlbumArtist)
}

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val customCovers: String? = null
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = Playlist::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlaylistSong(
    val playlistId: Long,
    val songId: Long,
    val addedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val position: Int = 0
)

@Dao
interface SongOverrideDao {
    @Query("SELECT * FROM song_overrides")
    suspend fun getAllOverrides(): List<SongOverride>

    @Query("SELECT * FROM song_overrides WHERE isFavorite = 1")
    suspend fun getFavorites(): List<SongOverride>

    @Query("SELECT * FROM song_overrides WHERE songId = :songId")
    suspend fun getOverrideForSong(songId: Long): SongOverride?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOverride(override: SongOverride)

    @Delete
    suspend fun deleteOverride(override: SongOverride)
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    suspend fun getAllPlaylists(): List<Playlist>

    @Query("SELECT * FROM playlist_songs")
    suspend fun getAllPlaylistMappings(): List<PlaylistSong>

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun getPlaylistById(playlistId: Long): Playlist?

    @Query("SELECT * FROM playlists WHERE name = :name LIMIT 1")
    suspend fun getPlaylistByName(name: String): Playlist?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: Playlist): Long

    @Update
    suspend fun updatePlaylist(playlist: Playlist)

    @Delete
    suspend fun deletePlaylist(playlist: Playlist)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(playlistSong: PlaylistSong)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongsToPlaylist(playlistSongs: List<PlaylistSong>)
    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId IN (:songIds)")
    suspend fun removeSongsFromPlaylist(playlistId: Long, songIds: List<Long>)

    @Query("SELECT songId FROM playlist_songs WHERE playlistId = :playlistId ORDER BY position ASC, addedAt ASC")
    suspend fun getSongIdsForPlaylist(playlistId: Long): List<Long>

    @Query("SELECT * FROM playlist_songs WHERE playlistId = :playlistId ORDER BY position ASC, addedAt ASC")
    suspend fun getPlaylistSongs(playlistId: Long): List<PlaylistSong>

    @Update
    suspend fun updatePlaylistSongs(playlistSongs: List<PlaylistSong>)

    @Query("SELECT MAX(position) FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun getMaxPosition(playlistId: Long): Int?

    @Query("SELECT COUNT(*) FROM playlist_songs WHERE songId = :songId")
    suspend fun getPlaylistCountForSong(songId: Long): Int
}

@Entity(tableName = "playback_stats")
data class PlaybackStats(
    @PrimaryKey val id: String, // e.g., "SONG_123", "ALBUM_<key>", "ARTIST_Queen"
    val type: String, // "SONG", "GENRE", "ARTIST", "PLAYLIST"; "ALBUM" counts visits, not time
    val playCount: Long = 0,
    val totalTimeMs: Long = 0,
    val lastPlayed: Long = System.currentTimeMillis()
)

@Dao
interface PlaybackStatsDao {
    @Query("SELECT * FROM playback_stats WHERE id = :id")
    suspend fun getStatsById(id: String): PlaybackStats?

    @Query("SELECT * FROM playback_stats WHERE type = :type ORDER BY playCount DESC, totalTimeMs DESC LIMIT :limit")
    fun getTopByCountFlow(type: String, limit: Int): kotlinx.coroutines.flow.Flow<List<PlaybackStats>>

    @Query("SELECT * FROM playback_stats WHERE type = :type")
    fun getAllFlow(type: String): kotlinx.coroutines.flow.Flow<List<PlaybackStats>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: PlaybackStats)
}

@Database(
    entities = [SongOverride::class, Playlist::class, PlaylistSong::class, PlaybackStats::class, FileTagCache::class, FavoriteAlbum::class, FavoriteAlbumArtist::class],
    version = 13,
    autoMigrations = [
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10),
        AutoMigration(from = 10, to = 11),
        AutoMigration(from = 11, to = 12),
        AutoMigration(from = 12, to = 13)
    ],
    exportSchema = true
)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun songOverrideDao(): SongOverrideDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playbackStatsDao(): PlaybackStatsDao
    abstract fun fileTagDao(): FileTagDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: MusicDatabase? = null

        fun getDatabase(context: android.content.Context): MusicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MusicDatabase::class.java,
                    "music_database"
                )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
