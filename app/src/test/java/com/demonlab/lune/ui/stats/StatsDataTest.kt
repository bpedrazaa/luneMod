package com.demonlab.lune.ui.stats

import android.net.Uri
import com.demonlab.lune.data.PlaybackStats
import com.demonlab.lune.data.PlaybackStatsKeys
import com.demonlab.lune.data.Playlist
import com.demonlab.lune.tools.Song
import com.demonlab.lune.ui.screens.stats.buildStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Stats tab joins counters with the library. These tests pin the album
 * visits, the album artist grouping, the additions order and the dropped rows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StatsDataTest {

    private fun song(
        id: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String = artist,
        dateAdded: Long = 0L,
        lastModified: Long = 0L,
        track: Int = 0
    ) = Song(
        id = id,
        albumId = id,
        title = title,
        artist = artist,
        album = album,
        duration = 200_000L,
        uri = Uri.parse("content://media/external/audio/media/$id"),
        path = "/storage/emulated/0/Music/$artist/$album/$title.mp3",
        dateAdded = dateAdded,
        folderName = artist,
        albumArtist = albumArtist,
        trackNumber = track,
        lastModified = lastModified
    )

    private fun play(id: String, type: String, count: Long = 0L, time: Long = 0L) =
        PlaybackStats(id = id, type = type, playCount = count, totalTimeMs = time, lastPlayed = 0L)

    private fun albumPlay(albumArtist: String, album: String, count: Long) =
        play(PlaybackStatsKeys.album(albumArtist, album), "ALBUM", count = count)

    @Test
    fun albumPlaysAreVisitsNotTrackStarts() {
        val songs = listOf(
            song(1, "a1", "Artist A", "Album A", track = 1),
            song(2, "a2", "Artist A", "Album A", track = 2),
            song(3, "b1", "Artist B", "Album B", track = 1)
        )
        val songStats = listOf(
            play("SONG_1", "SONG", count = 3, time = 1_000),
            play("SONG_2", "SONG", count = 2, time = 1_000),
            play("SONG_3", "SONG", count = 10, time = 1_000)
        )
        val albumStats = listOf(
            albumPlay("Artist A", "Album A", count = 2),
            albumPlay("Artist B", "Album B", count = 1)
        )

        val snapshot = buildStats(songs, songStats, albumStats, emptyList(), emptyList(), emptyMap())

        assertEquals(listOf("Album A", "Album B"), snapshot.topAlbums.map { it.album.name })
        assertEquals(2L, snapshot.topAlbums.first { it.album.name == "Album A" }.plays)
        assertEquals(2_000L, snapshot.topAlbums.first { it.album.name == "Album A" }.timeMs)
        assertEquals(15L, snapshot.totalPlays)
    }

    @Test
    fun latestAdditionsFollowTheNewestTrackOfEachAlbum() {
        val songs = listOf(
            song(1, "a1", "Artist A", "Album A", dateAdded = 100),
            song(2, "a2", "Artist A", "Album A", dateAdded = 200),
            song(3, "b1", "Artist B", "Album B", dateAdded = 500)
        )

        val snapshot = buildStats(songs, emptyList(), emptyList(), emptyList(), emptyList(), emptyMap())

        assertEquals(listOf("Album B", "Album A"), snapshot.latestAlbums.map { it.album.name })
        assertEquals(200_000L, snapshot.latestAlbums.first { it.album.name == "Album A" }.addedAt)
    }

    @Test
    fun latestAdditionsFollowTheFileModificationTime() {
        val songs = listOf(
            song(1, "a1", "Artist A", "Album A", dateAdded = 500, lastModified = 100_000),
            song(2, "b1", "Artist B", "Album B", dateAdded = 100, lastModified = 900_000)
        )

        val snapshot = buildStats(songs, emptyList(), emptyList(), emptyList(), emptyList(), emptyMap())

        assertEquals(listOf("Album B", "Album A"), snapshot.latestAlbums.map { it.album.name })
        assertEquals(900_000L, snapshot.latestAlbums.first().addedAt)
    }

    @Test
    fun artistsGroupByAlbumArtistNotByTheRawTrackTag() {
        val songs = listOf(
            song(1, "a1", "Main, Guest", "Album A", albumArtist = "Main"),
            song(2, "a2", "Main", "Album A", albumArtist = "Main"),
            song(3, "b1", "Other", "Album B", albumArtist = "Other")
        )
        val songStats = listOf(
            play("SONG_1", "SONG", count = 2, time = 1_000),
            play("SONG_2", "SONG", count = 1, time = 1_000),
            play("SONG_3", "SONG", count = 5, time = 1_000)
        )

        val snapshot = buildStats(songs, songStats, emptyList(), emptyList(), emptyList(), emptyMap())

        assertEquals(listOf("Other", "Main"), snapshot.topArtists.map { it.name })
        assertEquals(3L, snapshot.topArtists.first { it.name == "Main" }.plays)
    }

    @Test
    fun countersForDeletedSongsCountInTheTotalsOnly() {
        val songs = listOf(song(1, "a1", "Artist A", "Album A"))
        val stats = listOf(play("SONG_999", "SONG", count = 4, time = 2_000))

        val snapshot = buildStats(songs, stats, emptyList(), emptyList(), emptyList(), emptyMap())

        assertTrue(snapshot.topSongs.isEmpty())
        assertTrue(snapshot.topAlbums.isEmpty())
        assertEquals(4L, snapshot.totalPlays)
        assertEquals(2_000L, snapshot.totalTimeMs)
    }

    @Test
    fun playlistRowsRankByListeningTime() {
        val playlists = listOf(Playlist(id = 7, name = "Mine"), Playlist(id = 8, name = "Other"))
        val stats = listOf(
            play("PLAYLIST_7", "PLAYLIST", time = 1_000),
            play("PLAYLIST_8", "PLAYLIST", time = 9_000)
        )
        val songs = listOf(song(1, "a1", "Artist A", "Album A"))

        val snapshot = buildStats(
            songs, emptyList(), emptyList(), stats, playlists,
            mapOf(7L to listOf(1L), 8L to emptyList())
        )

        assertEquals(listOf("Other", "Mine"), snapshot.topPlaylists.map { it.playlist.name })
        assertEquals(9_000L, snapshot.topPlaylists.first().timeMs)
    }
}
