package com.demonlab.lune.tools

import android.net.Uri

data class Song(
    val id: Long,
    val albumId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: Uri,
    val path: String,
    val dateAdded: Long = 0,
    val albumArtUri: Uri? = null,
    val genre: String? = null,
    val folderName: String,
    val isHiFi: Boolean = false,
    val coverUrl: String? = null,
    val isFavorite: Boolean = false,
    val lyrics: String? = null,
    val format: String = "",
    val bitrate: Int? = null,
    val trackNumber: Int = 0,
    val isHiRes: Boolean = false,
    val sampleRate: Int? = null,
    val bitDepth: Int? = null,
    val albumArtist: String = "",
    val year: Int? = null,
    /** Tracks the file tag claims for this album, 0 when the tag has no total. */
    val totalTracks: Int = 0,
    /** File modification time in milliseconds, 0 when the file could not be stat'ed. */
    val lastModified: Long = 0
) {
    /** Album artist when tagged, otherwise the track artist. */
    val displayAlbumArtist: String
        get() = albumArtist.ifBlank { artist }
}

data class SongArtwork(
    val id: Long,
    val coverUrl: String?,
    val uri: Uri
)

fun Song.toArtwork(): SongArtwork = SongArtwork(id, coverUrl, uri)

