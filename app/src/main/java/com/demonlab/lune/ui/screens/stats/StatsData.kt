package com.demonlab.lune.ui.screens.stats

import com.demonlab.lune.data.PlaybackStats
import com.demonlab.lune.data.PlaybackStatsKeys
import com.demonlab.lune.data.Playlist
import com.demonlab.lune.tools.Song
import com.demonlab.lune.ui.data.Album

/** An album with its visits and the listening time of its tracks added up. */
data class AlbumStat(
    val album: Album,
    val plays: Long,
    val timeMs: Long,
    val addedAt: Long
)

data class SongStat(
    val song: Song,
    val plays: Long,
    val timeMs: Long
)

data class ArtistStat(
    val name: String,
    val plays: Long,
    val timeMs: Long,
    val coverUrl: String?,
    val songs: List<Song>
)

data class PlaylistStat(
    val playlist: Playlist,
    val plays: Long,
    val timeMs: Long,
    val coverUrl: String?,
    val songCount: Int
)

data class StatsSnapshot(
    val latestAlbums: List<AlbumStat> = emptyList(),
    val topAlbums: List<AlbumStat> = emptyList(),
    val topSongs: List<SongStat> = emptyList(),
    val topArtists: List<ArtistStat> = emptyList(),
    val topPlaylists: List<PlaylistStat> = emptyList(),
    val totalPlays: Long = 0,
    val totalTimeMs: Long = 0
) {
    val hasPlays: Boolean get() = totalPlays > 0
}

/**
 * Joins the playback counters with the library. Album plays are visits, one per
 * album change, while song and artist plays are track starts. Rows whose entity
 * is gone are skipped, and the totals keep counting them because the listening
 * still happened.
 */
fun buildStats(
    songs: List<Song>,
    songStats: List<PlaybackStats>,
    albumStats: List<PlaybackStats>,
    playlistStats: List<PlaybackStats>,
    playlists: List<Playlist>,
    playlistSongIds: Map<Long, List<Long>>,
    latestLimit: Int = Int.MAX_VALUE,
    topLimit: Int = 100
): StatsSnapshot {
    val songsById = songs.associateBy { it.id }

    var totalPlays = 0L
    var totalTime = 0L
    val songStatById = HashMap<Long, PlaybackStats>(songStats.size)
    for (stat in songStats) {
        totalPlays += stat.playCount
        totalTime += stat.totalTimeMs
        val id = stat.id.removePrefix("SONG_").toLongOrNull() ?: continue
        songStatById[id] = stat
    }

    val albumVisits = HashMap<String, Long>(albumStats.size)
    for (stat in albumStats) {
        albumVisits[stat.id] = stat.playCount
    }

    val albums = songs
        .filter { isNamed(it.album) }
        .groupBy { PlaybackStatsKeys.album(it.displayAlbumArtist, it.album) }
        .map { (key, albumSongs) ->
            var time = 0L
            for (song in albumSongs) {
                time += songStatById[song.id]?.totalTimeMs ?: 0L
            }
            val first = albumSongs.first()
            AlbumStat(
                album = Album(
                    id = Album.idFor(first.displayAlbumArtist, first.album),
                    name = first.album.trim(),
                    artist = first.displayAlbumArtist,
                    albumArtUri = albumSongs.firstOrNull { it.albumArtUri != null }?.albumArtUri,
                    coverUrl = albumSongs.firstOrNull { !it.coverUrl.isNullOrEmpty() }?.coverUrl,
                    songs = albumSongs.sortedBy { it.trackNumber }
                ),
                plays = albumVisits[key] ?: 0L,
                timeMs = time,
                // Newest file change in the album, with the MediaStore stamp as
                // the fallback for rows whose file could not be stat'ed.
                addedAt = albumSongs.maxOf { it.lastModified }.takeIf { it > 0L }
                    ?: (albumSongs.maxOf { it.dateAdded } * 1000L)
            )
        }

    val latestAlbums = albums
        .sortedByDescending { it.addedAt }
        .take(latestLimit)

    val topAlbums = albums
        .filter { it.plays > 0 }
        .sortedWith(playsAndTime { it.plays to it.timeMs })
        .take(topLimit)

    val topSongs = songStats
        .mapNotNull { stat ->
            val song = songsById[stat.id.removePrefix("SONG_").toLongOrNull() ?: return@mapNotNull null]
                ?: return@mapNotNull null
            SongStat(song, stat.playCount, stat.totalTimeMs)
        }
        .filter { it.plays > 0 }
        .sortedWith(playsAndTime { it.plays to it.timeMs })
        .take(topLimit)

    val songsByAlbumArtist = songs
        .filter { isNamed(it.displayAlbumArtist) }
        .groupBy { it.displayAlbumArtist.trim() }
    val topArtists = songsByAlbumArtist
        .map { (name, artistSongs) ->
            var plays = 0L
            var time = 0L
            for (song in artistSongs) {
                val stat = songStatById[song.id] ?: continue
                plays += stat.playCount
                time += stat.totalTimeMs
            }
            ArtistStat(
                name = name,
                plays = plays,
                timeMs = time,
                coverUrl = artistSongs.firstOrNull { !it.coverUrl.isNullOrEmpty() }?.coverUrl
                    ?: artistSongs.firstOrNull { it.albumArtUri != null }?.albumArtUri?.toString(),
                songs = artistSongs
            )
        }
        .filter { it.plays > 0 }
        .sortedWith(playsAndTime { it.plays to it.timeMs })
        .take(topLimit)

    val playlistsById = playlists.associateBy { it.id }
    val topPlaylists = playlistStats
        .mapNotNull { stat ->
            val id = stat.id.removePrefix("PLAYLIST_").toLongOrNull() ?: return@mapNotNull null
            val playlist = playlistsById[id] ?: return@mapNotNull null
            val ids = playlistSongIds[id].orEmpty()
            val firstSong = ids.firstNotNullOfOrNull { songsById[it] }
            PlaylistStat(
                playlist = playlist,
                plays = stat.playCount,
                timeMs = stat.totalTimeMs,
                coverUrl = firstSong?.coverUrl ?: firstSong?.albumArtUri?.toString(),
                songCount = ids.size
            )
        }
        .filter { it.timeMs > 0 || it.plays > 0 }
        .sortedByDescending { it.timeMs }
        .take(topLimit)

    return StatsSnapshot(
        latestAlbums = latestAlbums,
        topAlbums = topAlbums,
        topSongs = topSongs,
        topArtists = topArtists,
        topPlaylists = topPlaylists,
        totalPlays = totalPlays,
        totalTimeMs = totalTime
    )
}

private fun isNamed(name: String): Boolean =
    name.isNotBlank() && !name.equals("<unknown>", ignoreCase = true) && !name.equals("unknown", ignoreCase = true)

private fun <T> playsAndTime(pair: (T) -> Pair<Long, Long>): Comparator<T> =
    Comparator { a, b ->
        val (playsA, timeA) = pair(a)
        val (playsB, timeB) = pair(b)
        when {
            playsA != playsB -> playsB.compareTo(playsA)
            else -> timeB.compareTo(timeA)
        }
    }
