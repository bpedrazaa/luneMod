package com.demonlab.lune.ui.screens.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.demonlab.lune.R
import com.demonlab.lune.data.PlaylistSong
import com.demonlab.lune.ui.components.SongCoverImage
import com.demonlab.lune.ui.utils.formatDurationCompact

/** The queue id and category the Stats rows start when a song is tapped. */
internal const val STATS_QUEUE_ID = -420L
internal const val STATS_CATEGORY = "STATS"

/** The order of the songs inside each playlist, for the cover and the count. */
internal fun playlistSongIds(mappings: List<PlaylistSong>): Map<Long, List<Long>> =
    mappings.groupBy { it.playlistId }.mapValues { entry ->
        entry.value.sortedBy { it.position }.map { it.songId }
    }

/** The five lists a Stats section can open on its own screen. */
enum class StatsSection {
    ALBUMS, SONGS, ARTISTS, PLAYLISTS, LATEST
}

@Composable
internal fun StatRow(
    coverUrl: String?,
    title: String,
    subtitle: String,
    metric: String?,
    metricSub: String?,
    titleColor: Color,
    subtitleColor: Color,
    rowBg: Color,
    circular: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = rowBg,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            SongCoverImage(
                coverUrl = coverUrl,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                shape = if (circular) CircleShape else RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (metric != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = metric,
                        style = MaterialTheme.typography.labelMedium,
                        color = subtitleColor,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                    if (metricSub != null) {
                        Text(
                            text = metricSub,
                            style = MaterialTheme.typography.labelSmall,
                            color = subtitleColor.copy(alpha = 0.7f),
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun playsLabel(plays: Long): String {
    val count = plays.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    return pluralStringResource(R.plurals.mod_stats_plays, count, count)
}

@Composable
internal fun albumPlaysLabel(plays: Long): String {
    val count = plays.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    return pluralStringResource(R.plurals.mod_stats_album_plays, count, count)
}

@Composable
internal fun songsLabel(count: Int): String {
    val quantity = count.coerceAtLeast(0)
    return pluralStringResource(R.plurals.mod_stats_song_count, quantity, quantity)
}

internal fun timeLabel(timeMs: Long): String? =
    if (timeMs > 0L) formatDurationCompact(timeMs) else null
