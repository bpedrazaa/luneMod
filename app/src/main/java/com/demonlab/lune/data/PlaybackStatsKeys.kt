package com.demonlab.lune.data

import java.util.Locale

/**
 * Primary keys for the counter rows. Album keys use the same album artist plus
 * title pair as `Album.keyFor`, under their own prefix, so the Stats screen can
 * join them without looking at the UI model.
 */
object PlaybackStatsKeys {

    fun song(songId: Long): String = "SONG_$songId"

    fun album(albumArtist: String, album: String): String =
        "ALBUM_" + albumArtist.trim().lowercase(Locale.ROOT) + "\u001F" + album.trim().lowercase(Locale.ROOT)
}
