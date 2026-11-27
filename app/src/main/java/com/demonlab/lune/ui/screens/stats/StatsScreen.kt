package com.demonlab.lune.ui.screens.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.demonlab.lune.R
import com.demonlab.lune.data.Playlist
import com.demonlab.lune.tools.Song
import com.demonlab.lune.ui.data.Album
import com.demonlab.lune.ui.utils.formatDurationCompact
import com.demonlab.lune.ui.viewmodels.MusicViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREVIEW_ROWS = 5

/**
 * The Stats tab is a preview of each ranking; the section titles open the full
 * list on their own screen. Every row has the same shape here.
 */
@Composable
fun StatsScreen(
    viewModel: MusicViewModel,
    allSongs: List<Song>,
    bottomPadding: Dp,
    hasBlurBackground: Boolean = false,
    onSongClick: (Song, List<Song>, Long, String) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onAlbumArtistClick: (String) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onSeeAll: (StatsSection) -> Unit,
) {
    val songStats = viewModel.allSongStats
    val albumStats = viewModel.allAlbumStats
    val playlistStats = viewModel.allPlaylistStats
    val playlists = viewModel.playlists
    val mappings = viewModel.playlistMappings
    val songIdsByPlaylist = remember(mappings) { playlistSongIds(mappings) }

    var loaded by remember { mutableStateOf(false) }
    val snapshot by produceState(
        StatsSnapshot(),
        allSongs, songStats, albumStats, playlistStats, playlists, songIdsByPlaylist
    ) {
        value = withContext(Dispatchers.Default) {
            buildStats(
                songs = allSongs,
                songStats = songStats,
                albumStats = albumStats,
                playlistStats = playlistStats,
                playlists = playlists,
                playlistSongIds = songIdsByPlaylist
            )
        }
        loaded = true
    }

    val titleColor = if (hasBlurBackground) Color.White else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (hasBlurBackground) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
    val rowBg = if (hasBlurBackground) Color.Black.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val monthFormatter = remember { SimpleDateFormat("LLLL yyyy", Locale.getDefault()) }
    val unknownDate = stringResource(R.string.mod_stats_unknown_date)
    val previewSongs = snapshot.topSongs.take(PREVIEW_ROWS).map { it.song }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding + 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "summary") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = rowBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp)) {
                    SummaryCell(
                        label = stringResource(R.string.mod_stats_plays_total),
                        value = snapshot.totalPlays.toString(),
                        titleColor = titleColor,
                        subtitleColor = subtitleColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCell(
                        label = stringResource(R.string.mod_stats_listening),
                        value = formatDurationCompact(snapshot.totalTimeMs),
                        titleColor = titleColor,
                        subtitleColor = subtitleColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (loaded && !snapshot.hasPlays) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.mod_stats_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }

        if (snapshot.topAlbums.isNotEmpty()) {
            item(key = "top_albums_header") {
                SectionHeaderRow(
                    title = stringResource(R.string.mod_stats_albums),
                    count = snapshot.topAlbums.size,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    onSeeAll = { onSeeAll(StatsSection.ALBUMS) }
                )
            }
            items(snapshot.topAlbums.take(PREVIEW_ROWS), key = { "top_album_${it.album.id}" }) { stat ->
                StatRow(
                    coverUrl = stat.album.coverUrl ?: stat.album.albumArtUri?.toString(),
                    title = stat.album.name,
                    subtitle = stat.album.artist,
                    metric = albumPlaysLabel(stat.plays),
                    metricSub = timeLabel(stat.timeMs),
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    rowBg = rowBg,
                    onClick = { onAlbumClick(stat.album) }
                )
            }
        }

        if (snapshot.topSongs.isNotEmpty()) {
            item(key = "top_songs_header") {
                SectionHeaderRow(
                    title = stringResource(R.string.mod_stats_songs),
                    count = snapshot.topSongs.size,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    onSeeAll = { onSeeAll(StatsSection.SONGS) }
                )
            }
            items(snapshot.topSongs.take(PREVIEW_ROWS), key = { "top_song_${it.song.id}" }) { stat ->
                StatRow(
                    coverUrl = stat.song.coverUrl ?: stat.song.albumArtUri?.toString(),
                    title = stat.song.title,
                    subtitle = stat.song.artist,
                    metric = playsLabel(stat.plays),
                    metricSub = timeLabel(stat.timeMs),
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    rowBg = rowBg,
                    onClick = { onSongClick(stat.song, previewSongs, STATS_QUEUE_ID, STATS_CATEGORY) }
                )
            }
        }

        if (snapshot.topArtists.isNotEmpty()) {
            item(key = "top_artists_header") {
                SectionHeaderRow(
                    title = stringResource(R.string.mod_stats_artists),
                    count = snapshot.topArtists.size,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    onSeeAll = { onSeeAll(StatsSection.ARTISTS) }
                )
            }
            items(snapshot.topArtists.take(PREVIEW_ROWS), key = { "top_artist_${it.name}" }) { stat ->
                StatRow(
                    coverUrl = stat.coverUrl,
                    title = stat.name,
                    subtitle = songsLabel(stat.songs.size),
                    metric = playsLabel(stat.plays),
                    metricSub = timeLabel(stat.timeMs),
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    rowBg = rowBg,
                    circular = true,
                    onClick = { onAlbumArtistClick(stat.name) }
                )
            }
        }

        if (snapshot.topPlaylists.isNotEmpty()) {
            item(key = "top_playlists_header") {
                SectionHeaderRow(
                    title = stringResource(R.string.mod_stats_playlists),
                    count = snapshot.topPlaylists.size,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    onSeeAll = { onSeeAll(StatsSection.PLAYLISTS) }
                )
            }
            items(snapshot.topPlaylists.take(PREVIEW_ROWS), key = { "top_playlist_${it.playlist.id}" }) { stat ->
                StatRow(
                    coverUrl = stat.coverUrl,
                    title = stat.playlist.name,
                    subtitle = songsLabel(stat.songCount),
                    metric = formatDurationCompact(stat.timeMs),
                    metricSub = null,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    rowBg = rowBg,
                    onClick = { onPlaylistClick(stat.playlist) }
                )
            }
        }

        if (snapshot.latestAlbums.isNotEmpty()) {
            item(key = "latest_header") {
                SectionHeaderRow(
                    title = stringResource(R.string.mod_stats_latest),
                    count = snapshot.latestAlbums.size,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    onSeeAll = { onSeeAll(StatsSection.LATEST) }
                )
            }
            items(snapshot.latestAlbums.take(PREVIEW_ROWS), key = { "latest_${it.album.id}" }) { stat ->
                val month = if (stat.addedAt > 0L) monthFormatter.format(Date(stat.addedAt)) else unknownDate
                StatRow(
                    coverUrl = stat.album.coverUrl ?: stat.album.albumArtUri?.toString(),
                    title = stat.album.name,
                    subtitle = stat.album.artist,
                    metric = month,
                    metricSub = null,
                    titleColor = titleColor,
                    subtitleColor = subtitleColor,
                    rowBg = rowBg,
                    onClick = { onAlbumClick(stat.album) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    count: Int,
    titleColor: Color,
    subtitleColor: Color,
    onSeeAll: () -> Unit
) {
    val canOpen = count > PREVIEW_ROWS
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canOpen, onClick = onSeeAll)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = titleColor,
            modifier = Modifier.weight(1f)
        )
        if (canOpen) {
            Text(
                text = stringResource(R.string.mod_stats_see_all),
                style = MaterialTheme.typography.labelMedium,
                color = subtitleColor
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = subtitleColor
            )
        }
    }
}

@Composable
private fun SummaryCell(
    label: String,
    value: String,
    titleColor: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = subtitleColor
        )
    }
}
