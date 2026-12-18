package com.demonlab.lune.ai

import android.net.Uri
import com.demonlab.lune.tools.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RadioQueueRulesTest {

    private fun song(id: Long): Song =
        Song(
            id = id,
            albumId = id,
            title = "Song $id",
            artist = "Artist $id",
            album = "Album $id",
            duration = 180_000L,
            uri = Uri.parse("content://music/$id"),
            path = "/music/$id.mp3",
            folderName = "Music"
        )

    private fun firstUnused(
        current: Song,
        history: List<Song>,
        pool: List<Song>,
    ): Song? {
        val used = history.mapTo(HashSet()) { it.id }
        used.add(current.id)
        return pool.firstOrNull { it.id !in used }
    }

    @Test
    fun buildsTheRequestedSongsWithoutRepeats() {
        val songs = (1L..10L).map(::song)
        val generated =
            buildRadioExtension(
                lastQueued = songs[0],
                history = listOf(songs[1]),
                candidates = songs,
                count = 5,
                pick = ::firstUnused,
            )

        assertEquals(listOf(3L, 4L, 5L, 6L, 7L), generated.map { it.id })
        assertEquals(generated.size, generated.map { it.id }.distinct().size)
    }

    @Test
    fun stopsWhenThePickerRunsOut() {
        val songs = (1L..5L).map(::song)
        val generated =
            buildRadioExtension(
                lastQueued = songs[0],
                history = listOf(songs[1]),
                candidates = songs,
                count = 10,
                pick = ::firstUnused,
            )

        assertEquals(3, generated.size)
    }

    @Test
    fun keepsTheHistoryWindowBounded() {
        val songs = (1L..8L).map(::song)
        val sizes = mutableListOf<Int>()
        val generated =
            buildRadioExtension(
                lastQueued = songs[0],
                history = songs.take(6),
                candidates = songs,
                count = 4,
                historyLimit = 2,
                pick = { current, history, pool ->
                    sizes.add(history.size)
                    firstUnused(current, history, pool)
                },
            )

        assertTrue(sizes.all { it <= 2 })
        assertEquals(4, generated.size)
        assertEquals(generated.size, generated.map { it.id }.distinct().size)
    }

    @Test
    fun returnsNothingForANonPositiveCount() {
        val songs = (1L..3L).map(::song)
        val generated =
            buildRadioExtension(
                lastQueued = songs[0],
                history = emptyList(),
                candidates = songs,
                count = 0,
                pick = ::firstUnused,
            )

        assertTrue(generated.isEmpty())
    }
}
