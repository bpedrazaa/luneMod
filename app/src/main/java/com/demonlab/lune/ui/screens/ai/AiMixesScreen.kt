package com.demonlab.lune.ui.screens.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.demonlab.lune.R
import com.demonlab.lune.ai.LuneAiEngine
import com.demonlab.lune.ai.model.AiMix
import com.demonlab.lune.ai.model.MixCategory
import com.demonlab.lune.tools.PlaybackManager
import com.demonlab.lune.tools.Song
import com.demonlab.lune.ui.components.SongCoverImage
import com.demonlab.lune.ui.components.rememberBlurSheetColors
import com.demonlab.lune.ui.utils.bounceClick
import com.demonlab.lune.ui.viewmodels.MusicViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val AiBannerShape = RoundedCornerShape(24.dp)
private val AiCollageTileShape = RoundedCornerShape(16.dp)

@Composable
fun AiMixesScreen(
    allSongs: List<Song>,
    playbackManager: PlaybackManager,
    viewModel: MusicViewModel,
    hasBlurBackground: Boolean,
    isDarkTheme: Boolean,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aiEngine = remember { LuneAiEngine.getInstance(context) }
    val mixes by aiEngine.aiMixes.collectAsState()
    val blurColors = rememberBlurSheetColors(playbackManager.currentSong)
    val scope = rememberCoroutineScope()

    LaunchedEffect(allSongs) {
        aiEngine.refreshMixes(allSongs)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 16.dp,
            bottom = bottomPadding + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Collage header banner
        item {
            AiCollageBanner(
                allSongs = allSongs,
                hasBlur = hasBlurBackground,
                isDark = isDarkTheme,
                blurColors = blurColors,
                onSmartShuffleClick = {
                    if (allSongs.isNotEmpty()) {
                        scope.launch {
                            val shuffled = withContext(Dispatchers.Default) {
                                aiEngine.generateSmartShuffle(allSongs, playbackManager.currentSong)
                            }
                            playbackManager.play(shuffled.first(), shuffled, category = "MIXES", playlistName = "Smart Shuffle")
                        }
                    }
                }
            )
        }

        // 2. Quick Action Feature Cards (Smart Shuffle & Radio Inteligente)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Discovery Mode Card
                AiActionCard(
                    title = stringResource(R.string.ai_discovery_title),
                    subtitle = stringResource(R.string.ai_discovery_desc),
                    icon = Icons.Default.Explore,
                    gradient = listOf(Color(0xFF0D9488), Color(0xFF10B981)),
                    modifier = Modifier.weight(1f),
                    hasBlur = hasBlurBackground,
                    onClick = {
                        if (allSongs.isNotEmpty()) {
                            scope.launch {
                                val discoveryQueue = withContext(Dispatchers.Default) {
                                    aiEngine.generateDiscoveryQueue(allSongs, playbackManager.currentSong)
                                }
                                if (discoveryQueue.isNotEmpty()) {
                                    playbackManager.play(discoveryQueue.first(), discoveryQueue, category = "MIXES", playlistName = discoveryQueue.first().title)
                                }
                            }
                        }
                    }
                )

                // Instant Flow Card
                AiActionCard(
                    title = stringResource(R.string.ai_smart_radio_title),
                    subtitle = stringResource(R.string.ai_smart_radio_desc),
                    icon = Icons.Default.AutoAwesome,
                    gradient = listOf(Color(0xFFEC4899), Color(0xFFF43F5E)),
                    modifier = Modifier.weight(1f),
                    hasBlur = hasBlurBackground,
                    onClick = {
                        scope.launch {
                            val seed = withContext(Dispatchers.Default) {
                                playbackManager.currentSong
                                    ?: allSongs.maxByOrNull { aiEngine.getSongAffinity(it.id) }
                                    ?: allSongs.firstOrNull()
                            }
                            if (seed != null) {
                                val smartQueue = withContext(Dispatchers.Default) {
                                    aiEngine.generateSmartShuffle(allSongs, seed)
                                }
                                playbackManager.play(seed, smartQueue, category = "MIXES", playlistName = seed.title)
                            }
                        }
                    }
                )
            }
        }

        // 3. Featured AI Mixes Showcase
        if (mixes.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.ai_custom_mixes_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (hasBlurBackground) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            items(mixes, key = { it.id }) { mix ->
                AiMixCard(
                    mix = mix,
                    hasBlur = hasBlurBackground,
                    isDark = isDarkTheme,
                    blurColors = blurColors,
                    onPlayClick = {
                        if (mix.songs.isNotEmpty()) {
                            playbackManager.play(mix.songs.first(), mix.songs, category = "MIXES", playlistName = mix.title)
                        }
                    }
                )
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.ai_analyzing_library),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasBlurBackground) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Header with the cover collage and the learned-songs progress bar.
 */
@Composable
private fun AiCollageBanner(
    allSongs: List<Song>,
    hasBlur: Boolean,
    isDark: Boolean,
    blurColors: com.demonlab.lune.ui.components.BlurSheetColors,
    onSmartShuffleClick: () -> Unit
) {
    val topSongs = remember(allSongs) { allSongs.take(4) }
    val analyzedPercent = if (allSongs.isNotEmpty()) 0.92f else 0.40f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = if (hasBlur) 0.dp else 4.dp,
                shape = AiBannerShape,
                spotColor = Color(0xFF6366F1).copy(alpha = 0.20f)
            ),
        shape = AiBannerShape,
        color = if (hasBlur) {
            Color.White.copy(alpha = 0.12f)
        } else if (isDark) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = if (hasBlur) {
            BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Top row: badge, status and cover collage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: title and badge
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasBlur) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (hasBlur) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.ai_core_title),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (hasBlur) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.ai_musical_intelligence),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (hasBlur) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.ai_local_learning_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasBlur) Color.White.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right: cover collage
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 75.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Tile 3 (background right)
                    if (topSongs.size >= 3) {
                        Surface(
                            shape = AiCollageTileShape,
                            border = BorderStroke(1.5.dp, if (hasBlur) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .size(50.dp)
                                .offset(x = 28.dp, y = (-4).dp)
                                .shadow(4.dp, AiCollageTileShape)
                        ) {
                            SongCoverImage(
                                coverUrl = topSongs[2].coverUrl ?: topSongs[2].uri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                shape = AiCollageTileShape
                            )
                        }
                    }

                    // Tile 2 (background left)
                    if (topSongs.size >= 2) {
                        Surface(
                            shape = AiCollageTileShape,
                            border = BorderStroke(1.5.dp, if (hasBlur) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .size(54.dp)
                                .offset(x = (-24).dp, y = 4.dp)
                                .shadow(4.dp, AiCollageTileShape)
                        ) {
                            SongCoverImage(
                                coverUrl = topSongs[1].coverUrl ?: topSongs[1].uri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                shape = AiCollageTileShape
                            )
                        }
                    }

                    // Tile 1 (front center)
                    if (topSongs.isNotEmpty()) {
                        Surface(
                            shape = AiCollageTileShape,
                            border = BorderStroke(2.dp, if (hasBlur) Color.White else MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .size(58.dp)
                                .shadow(8.dp, AiCollageTileShape)
                        ) {
                            SongCoverImage(
                                coverUrl = topSongs[0].coverUrl ?: topSongs[0].uri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                shape = AiCollageTileShape
                            )
                        }
                    } else {
                        Surface(
                            shape = AiCollageTileShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = if (hasBlur) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Library progress bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.ai_affinity_flow),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (hasBlur) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.ai_songs_learned, allSongs.size),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (hasBlur) Color.White else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val progressTrack = if (hasBlur) Color.White.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant
                val progressColor = if (hasBlur) blurColors.primaryTint else MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(progressTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(analyzedPercent.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(progressColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // CTA button
            Button(
                onClick = onSmartShuffleClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasBlur) blurColors.primaryTint else MaterialTheme.colorScheme.primary,
                    contentColor = if (hasBlur) Color.Black else MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick()
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.ai_start_smart_shuffle),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AiActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    hasBlur: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (hasBlur) Color.White.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainer,
        border = if (hasBlur) BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)) else null,
        modifier = modifier
            .height(115.dp)
            .bounceClick()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = gradient.first().copy(alpha = 0.25f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (hasBlur) Color.White else gradient.first(),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (hasBlur) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasBlur) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AiMixCard(
    mix: AiMix,
    hasBlur: Boolean,
    isDark: Boolean,
    blurColors: com.demonlab.lune.ui.components.BlurSheetColors,
    onPlayClick: () -> Unit
) {
    Surface(
        onClick = onPlayClick,
        shape = RoundedCornerShape(24.dp),
        color = if (hasBlur) Color.White.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainer,
        border = if (hasBlur) BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .bounceClick(scaleDown = 0.97f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Top Banner with Cover Collage & Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Brush.horizontalGradient(mix.gradientColors))
            ) {
                // Background covers collage preview
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy((-16).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val previewSongs = mix.songs.take(4)
                    previewSongs.forEachIndexed { index, song ->
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .size(70.dp)
                                .offset(x = (index * 6).dp)
                                .shadow(4.dp, CircleShape)
                        ) {
                            SongCoverImage(
                                coverUrl = song.coverUrl ?: song.uri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                shape = CircleShape
                            )
                        }
                    }
                }

                // Play Button floating on the right
                FilledIconButton(
                    onClick = onPlayClick,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 18.dp)
                        .size(54.dp)
                        .shadow(8.dp, CircleShape)
                        .bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Mix Details & Track List preview
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mix.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (hasBlur) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (hasBlur) Color.White.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = stringResource(R.string.ai_mix_songs_count, mix.songs.size),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasBlur) Color.White else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mix.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hasBlur) Color.White.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Song Preview list (first 3 songs)
                mix.songs.take(3).forEach { song ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = if (hasBlur) Color.White.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${song.title} • ${song.artist}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasBlur) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
