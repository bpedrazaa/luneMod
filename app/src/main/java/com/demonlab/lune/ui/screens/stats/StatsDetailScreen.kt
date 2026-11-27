package com.demonlab.lune.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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

/** One ranking on its own screen, opened from the Stats tab preview. */
@Composable
fun StatsDetailScreen(
    section: StatsSection,
    viewModel: MusicViewModel,
    allSongs: List<Song>,
    bottomPadding: Dp,
    onBack: () -> Unit,
    onSongClick: (Song, List<Song>, Long, String) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onAlbumArtistClick: (String) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
) {
    val songStats = viewModel.allSongStats
    val albumStats = viewModel.allAlbumStats
    val playlistStats = viewModel.allPlaylistStats
    val playlists = viewModel.playlists
    val mappings = viewModel.playlistMappings
    val songIdsByPlaylist = remember(mappings) { playlistSongIds(mappings) }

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
    }

    val titleColor = MaterialTheme.colorScheme.onSurface
    val subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val rowBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val unknownDate = stringResource(R.string.mod_stats_unknown_date)
    val title = when (section) {
        StatsSection.ALBUMS -> stringResource(R.string.mod_stats_albums)
        StatsSection.SONGS -> stringResource(R.string.mod_stats_songs)
        StatsSection.ARTISTS -> stringResource(R.string.mod_stats_artists)
        StatsSection.PLAYLISTS -> stringResource(R.string.mod_stats_playlists)
        StatsSection.LATEST -> stringResource(R.string.mod_stats_latest)
    }
    val songList = snapshot.topSongs.map { it.song }
    val latestGroups = remember(snapshot.latestAlbums, unknownDate) {
        val formatter = SimpleDateFormat("LLLL yyyy", Locale.getDefault())
        val grouped = LinkedHashMap<String, MutableList<AlbumStat>>()
        for (stat in snapshot.latestAlbums) {
            val label = if (stat.addedAt > 0L) formatter.format(Date(stat.addedAt)) else unknownDate
            grouped.getOrPut(label) { mutableListOf() }.add(stat)
        }
        grouped
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.mod_stats_back),
                    tint = titleColor
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding + 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            when (section) {
                StatsSection.ALBUMS -> {
                    items(snapshot.topAlbums, key = { "album_${it.album.id}" }) { stat ->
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

                StatsSection.SONGS -> {
                    items(snapshot.topSongs, key = { "song_${it.song.id}" }) { stat ->
                        StatRow(
                            coverUrl = stat.song.coverUrl ?: stat.song.albumArtUri?.toString(),
                            title = stat.song.title,
                            subtitle = stat.song.artist,
                            metric = playsLabel(stat.plays),
                            metricSub = timeLabel(stat.timeMs),
                            titleColor = titleColor,
                            subtitleColor = subtitleColor,
                            rowBg = rowBg,
                            onClick = { onSongClick(stat.song, songList, STATS_QUEUE_ID, STATS_CATEGORY) }
                        )
                    }
                }

                StatsSection.ARTISTS -> {
                    items(snapshot.topArtists, key = { "artist_${it.name}" }) { stat ->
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

                StatsSection.PLAYLISTS -> {
                    items(snapshot.topPlaylists, key = { "playlist_${it.playlist.id}" }) { stat ->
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

                StatsSection.LATEST -> {
                    latestGroups.forEach { (label, albums) ->
                        item(key = "month_$label") {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = subtitleColor,
                                modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 2.dp)
                            )
                        }
                        items(albums, key = { "latest_${it.album.id}" }) { stat ->
                            StatRow(
                                coverUrl = stat.album.coverUrl ?: stat.album.albumArtUri?.toString(),
                                title = stat.album.name,
                                subtitle = stat.album.artist,
                                metric = null,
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
        }
    }
}
