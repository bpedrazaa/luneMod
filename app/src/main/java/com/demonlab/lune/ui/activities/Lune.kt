package com.demonlab.lune.ui.activities
import android.Manifest
import android.content.ContentUris
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.widget.Toast
import android.app.Activity
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel
import com.demonlab.lune.ui.viewmodels.MusicViewModel
import com.demonlab.lune.ui.screens.stats.StatsDetailScreen
import com.demonlab.lune.ui.screens.stats.StatsScreen
import com.demonlab.lune.ui.screens.stats.StatsSection
import com.demonlab.lune.data.Playlist
import com.demonlab.lune.tools.*
import com.demonlab.lune.ui.components.FastScrollbar
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import com.demonlab.lune.R
import com.demonlab.lune.ui.theme.getControlsPrimaryColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.animation.Crossfade
import androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import com.demonlab.lune.ui.components.SongGridItem
import com.demonlab.lune.ui.components.HeaderSurface
import com.demonlab.lune.ui.components.rememberBlurSheetColors
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.collectAsState
import com.demonlab.lune.tools.CategoryCoverManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage

import com.demonlab.lune.tools.MusicProvider
import com.demonlab.lune.tools.PlaybackManager
import com.demonlab.lune.tools.SettingsManager
import com.demonlab.lune.tools.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.demonlab.lune.tools.MetadataManager
import com.demonlab.lune.ui.theme.LuneTheme
import com.demonlab.lune.ui.utils.*
import com.demonlab.lune.ui.components.*
import com.demonlab.lune.ui.player.*
import com.demonlab.lune.ui.sheets.*
import com.demonlab.lune.ui.screens.OnboardingScreen
import com.demonlab.lune.ui.data.*
import com.demonlab.lune.ui.playlist.*
import com.demonlab.lune.ui.search.*
import com.demonlab.lune.ui.screens.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import coil.imageLoader
import coil.request.ImageRequest

class Lune : AppCompatActivity() {
    companion object {
        const val ACTION_VIEW_PLAYLISTS = "com.demonlab.lune.ACTION_VIEW_PLAYLISTS"
        const val EXTRA_EXPAND_PLAYER = "com.demonlab.lune.EXTRA_EXPAND_PLAYER"
    }

    private var shortcutFolder = mutableStateOf<String?>(null)
    private var pendingExpandPlayer = mutableStateOf(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == ACTION_VIEW_PLAYLISTS) {
            shortcutFolder.value = "PLAYLISTS"
        }
        if (intent?.getBooleanExtra(EXTRA_EXPAND_PLAYER, false) == true) {
            pendingExpandPlayer.value = true
        }
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: intent.clipData?.let { if (it.itemCount > 0) it.getItemAt(0).uri else null }
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {}
                val song = SongResolver.resolveSongFromUri(this, uri)
                if (song != null) {
                    val resolved = SongResolver.resolvePlaybackQueue(this, song)
                    PlaybackManager.getInstance(this).play(
                        resolved.song,
                        resolved.queue,
                        resolved.playlistId,
                        category = resolved.playlistName
                    )
                    pendingExpandPlayer.value = true
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        val settingsManager = SettingsManager.getInstance(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val context = LocalContext.current
            val settingsManager = SettingsManager.getInstance(context)
            val musicViewModel: MusicViewModel = viewModel()
            val playbackManager = remember { PlaybackManager.getInstance(context) }

            // Stable Tab IDs
            val TAB_RESUME = "RESUME"
            val TAB_MIXES = "MIXES"
            val TAB_ALL = "ALL"
            val TAB_FAVORITES = "FAVORITES"
            val TAB_ALBUMS = "ALBUMS"
            val TAB_ARTISTS = "ARTISTS"
            val TAB_PLAYLISTS = "PLAYLISTS"
            val TAB_FOLDERS = "FOLDERS"

            // LIFTED STRINGS
            val sTabPlaylists = stringResource(R.string.playlists)

            // LIFTED STATES & LOGIC
            var showOnboarding by remember { mutableStateOf(settingsManager.isFirstRun) }
            var useCustomColors by remember { mutableStateOf(settingsManager.useCustomColors) }
            var customColorPalette by remember { mutableIntStateOf(settingsManager.customColorPalette) }
            var useAmoledPitchBlack by remember { mutableStateOf(settingsManager.useAmoledPitchBlack) }
            var isSectionCustomizationEnabled by remember { mutableStateOf(settingsManager.isSectionCustomizationEnabled) }
            var hiddenSectionTabs by remember { mutableStateOf(settingsManager.hiddenSectionTabs) }
            var showAiSection by remember { mutableStateOf(settingsManager.showAiSection) }
            var keepScreenOn by remember { mutableStateOf(settingsManager.keepScreenOn) }

            LaunchedEffect(keepScreenOn) {
                if (keepScreenOn) {
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            if (showOnboarding) {
                LuneTheme(
                    darkTheme = isSystemInDarkTheme(),
                    useCustomColors = useCustomColors,
                    customColorPalette = customColorPalette,
                    useAmoledPitchBlack = useAmoledPitchBlack
                ) {
                    OnboardingScreen(onStartClick = {
                        settingsManager.isFirstRun = false
                        showOnboarding = false
                    })
                }
                return@setContent
            }

            val rawAllSongs = musicViewModel.filteredSongs
            val initialFolder = remember {
                val savedDefault = settingsManager.defaultSectionTab
                if (savedDefault.isNotEmpty()) savedDefault else TAB_RESUME
            }
            var selectedFolder by rememberSaveable { mutableStateOf(initialFolder) }
            var defaultSectionTab by remember { mutableStateOf(settingsManager.defaultSectionTab) }
            
            // Handle Shortcut Navigation
            LaunchedEffect(shortcutFolder.value) {
                shortcutFolder.value?.let {
                    selectedFolder = it
                    shortcutFolder.value = null
                }
            }
            
            var showFolderSheet by remember { mutableStateOf(false) }
            val hiddenFolders = remember { mutableStateOf(settingsManager.hiddenFolders) }
            
            // Sync hidden folders when songs update (e.g. initial scan)
            LaunchedEffect(rawAllSongs) {
                hiddenFolders.value = settingsManager.hiddenFolders
            }

            // Restore playback state once songs are loaded
            LaunchedEffect(musicViewModel.allSongs) {
                if (musicViewModel.allSongs.isNotEmpty()) {
                    try {
                        if (!playbackManager.stateRestored) {
                            playbackManager.restorePlaybackState(musicViewModel.allSongs)
                        } else if (playbackManager.activePlaylist.size <= 1 && playbackManager.currentSong != null) {
                            playbackManager.restorePlaybackState(musicViewModel.allSongs)
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("Lune", "Failed to restore playback state in LaunchedEffect", e)
                    }
                }
            }

            // Sync favorite status from external sources (notification, system media)
            LaunchedEffect(Unit) {
                playbackManager.favoriteChanged.collect { (songId, isFavorite) ->
                    musicViewModel.syncFavoriteStatusInMemory(songId, isFavorite)
                }
            }
            
            val currentSong = playbackManager.currentSong
            val playingSnapshot = currentSong
            val isPlaying = playbackManager.isPlaying
            var isPlayerExpanded by rememberSaveable { mutableStateOf(pendingExpandPlayer.value) }
            var playbackProgress by remember { mutableStateOf(playbackManager.getProgress()) }

            LaunchedEffect(pendingExpandPlayer.value) {
                if (pendingExpandPlayer.value) {
                    isPlayerExpanded = true
                    pendingExpandPlayer.value = false
                }
            }

            var coverShape by remember { mutableIntStateOf(settingsManager.coverShape) }
            var coverScale by remember { mutableFloatStateOf(settingsManager.coverScale) }
            var coverSpin by remember { mutableStateOf(settingsManager.coverSpin) }
            var coverVinylEffect by remember { mutableStateOf(settingsManager.coverVinylEffect) }

            var controlsIconStyle by remember { mutableIntStateOf(settingsManager.controlsIconStyle) }
            var isControlsFilled by remember { mutableStateOf(settingsManager.isControlsFilled) }
            var useCustomControlsColor by remember { mutableStateOf(settingsManager.useCustomControlsColor) }
            var controlsColorPalette by remember { mutableIntStateOf(settingsManager.controlsColorPalette) }

            LaunchedEffect(currentSong, isPlayerExpanded) {
                if (currentSong == null && isPlayerExpanded) {
                    isPlayerExpanded = false
                }
            }

            // Tag data arrives in batches, so the playing song object goes stale
            // until the library hands over a fresher copy.
            LaunchedEffect(playingSnapshot, musicViewModel.allSongs) {
                val playing = playingSnapshot ?: return@LaunchedEffect
                val fresh = musicViewModel.allSongs.firstOrNull { it.id == playing.id } ?: return@LaunchedEffect
                if (fresh != playing) playbackManager.refreshCurrentSong(fresh)
            }

            // Permissions logic lifted
            val essentialPermissions = remember {
                val list = mutableListOf<String>()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    list.add(Manifest.permission.READ_MEDIA_AUDIO)
                } else {
                    list.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                }
                list
            }

            var hasPermission by remember {
                mutableStateOf(essentialPermissions.all { 
                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED 
                })
            }

            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                val granted = essentialPermissions.all { permissions[it] == true }
                hasPermission = granted
                if (granted) musicViewModel.loadSongs()
                else Toast.makeText(context, context.getString(R.string.permission_required), Toast.LENGTH_SHORT).show()
            }

            val recordAudioLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    playbackManager.startVisualizer()
                }
            }

            LaunchedEffect(hasPermission) {
                if (hasPermission) {
                    musicViewModel.loadSongs()
                } else {
                    launcher.launch(essentialPermissions.toTypedArray())
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_PAUSE) {
                        playbackManager.savePlaybackState()
                    }
                    if (event == Lifecycle.Event.ON_RESUME) {
                        useCustomColors = settingsManager.useCustomColors
                        customColorPalette = settingsManager.customColorPalette
                        useAmoledPitchBlack = settingsManager.useAmoledPitchBlack
                        coverShape = settingsManager.coverShape
                        coverScale = settingsManager.coverScale
                        coverSpin = settingsManager.coverSpin
                        coverVinylEffect = settingsManager.coverVinylEffect
                        controlsIconStyle = settingsManager.controlsIconStyle
                        isControlsFilled = settingsManager.isControlsFilled
                        useCustomControlsColor = settingsManager.useCustomControlsColor
                        controlsColorPalette = settingsManager.controlsColorPalette
                        isSectionCustomizationEnabled = settingsManager.isSectionCustomizationEnabled
                        hiddenSectionTabs = settingsManager.hiddenSectionTabs
                        showAiSection = settingsManager.showAiSection
                        keepScreenOn = settingsManager.keepScreenOn
                        if (hasPermission) {
                            musicViewModel.loadSongs()
                            musicViewModel.loadPlaylists()
                        }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Sync Progress
            LaunchedEffect(isPlaying) {
                if (isPlaying) {
                    var saveCounter = 0
                    while (isPlaying) {
                        playbackProgress = playbackManager.getProgress()
                        saveCounter++
                        if (saveCounter >= 10) { // Save position every ~5 seconds
                            saveCounter = 0
                            playbackManager.savePlaybackState(wasPlaying = true)
                        }
                        kotlinx.coroutines.delay(500)
                    }
                } else {
                    // Only reset progress when the queue actually ended, not on user pause
                    if (playbackManager.isQueueFinished) {
                        playbackProgress = 0f
                    }
                }
            }
            // Sync Visualizer when permission or playback state changes
            LaunchedEffect(isPlaying, isPlayerExpanded) {
                val hasAudioPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                val visualizerNeeded = playbackManager.isMiniPlayerVisualizerEnabled || (isPlayerExpanded && playbackManager.isFullPlayerVisualizerEnabled)
                if (hasAudioPermission && isPlaying && visualizerNeeded) {
                    playbackManager.startVisualizer()
                } else if (!isPlaying || !visualizerNeeded) {
                    playbackManager.stopVisualizer()
                }
            }

            // Derivations (Reactive)
            val allFolders = remember(rawAllSongs) {
                rawAllSongs.map { it.folderName }.distinct().sorted()
            }
            val visibleFolders = remember(allFolders, hiddenFolders.value) {
                allFolders.filter { !hiddenFolders.value.contains(it) }
            }
            val folders = remember(visibleFolders, rawAllSongs, sTabPlaylists, isSectionCustomizationEnabled, hiddenSectionTabs, showAiSection, defaultSectionTab, musicViewModel.favoriteAlbumKeys, musicViewModel.favoriteAlbumArtistNames) {
                val hasFavorites = rawAllSongs.any { it.isFavorite } ||
                    musicViewModel.favoriteAlbumKeys.isNotEmpty() ||
                    musicViewModel.favoriteAlbumArtistNames.isNotEmpty()
                // Home is the landing page; the browsing axes follow it.
                val base = mutableListOf("RESUME", "ALBUMS", "ALBUM_ARTISTS", "ARTISTS", "GENRES", "PLAYLISTS", "ALL")
                if (hasFavorites) base.add("FAVORITES")
                base.add("STATS")
                // Mixes stay last, after the lists the user actually browses.
                if (showAiSection) base.add("MIXES")
                if (isSectionCustomizationEnabled) {
                    base.removeAll(hiddenSectionTabs)
                    if ("RESUME" !in base && defaultSectionTab != "RESUME") base.add(0, "RESUME")
                }
                if (defaultSectionTab.isNotEmpty() && defaultSectionTab in base) {
                    base.remove(defaultSectionTab)
                    base.add(0, defaultSectionTab)
                }
                base
            }
            LaunchedEffect(folders) {
                if (selectedFolder !in folders && selectedFolder.isNotEmpty()) {
                    selectedFolder = folders.firstOrNull() ?: TAB_RESUME
                }
            }
            val visibleSongs = remember(rawAllSongs, hiddenFolders.value) {
                rawAllSongs.filter { !hiddenFolders.value.contains(it.folderName) }
            }

            // Theme State (No animation)
            var themeMode by remember { mutableIntStateOf(settingsManager.themeMode) }
            val systemInDarkTheme = isSystemInDarkTheme()
            val targetDarkTheme = when (themeMode) {
                1 -> false // Light
                2 -> true  // Dark
                else -> systemInDarkTheme // Auto
            }

            LuneTheme(
                darkTheme = targetDarkTheme,
                useCustomColors = useCustomColors,
                customColorPalette = customColorPalette,
                useAmoledPitchBlack = useAmoledPitchBlack
            ) {
                MainScreen(
                    themeMode = themeMode,
                    onThemeModeChange = { 
                        val newMode = (themeMode + 1) % 3
                        themeMode = newMode
                        settingsManager.themeMode = newMode
                    },
                    rawAllSongs = rawAllSongs,
                    folders = folders,
                    isSectionCustomizationEnabled = isSectionCustomizationEnabled,
                    allFolders = allFolders,
                    selectedFolder = selectedFolder,
                    onSelectedFolderChange = { selectedFolder = it },
                    defaultSectionTab = defaultSectionTab,
                    onDefaultSectionTabChange = { newTab ->
                        defaultSectionTab = newTab
                        settingsManager.defaultSectionTab = newTab
                    },
                    showFolderSheet = showFolderSheet,
                    onShowFolderSheetChange = { showFolderSheet = it },
                    hiddenFolders = hiddenFolders,
                    currentSong = currentSong,
                    onCurrentSongChange = { /* reactive */ },
                    isPlaying = isPlaying,
                    onIsPlayingChange = { /* reactive */ },
                    isPlayerExpanded = isPlayerExpanded,
                    onIsPlayerExpandedChange = { isPlayerExpanded = it },
                    playbackProgress = { playbackProgress },
                    onPlaybackProgressChange = { playbackProgress = it },
                    hasPermission = hasPermission,
                    playbackManager = playbackManager,
                    onRefreshSongs = { musicViewModel.refreshLibrary() },
                    musicViewModel = musicViewModel,
                    settingsManager = settingsManager,
                    coverShape = coverShape,
                    coverScale = coverScale,
                    coverSpin = coverSpin,
                    coverVinylEffect = coverVinylEffect,
                    controlsIconStyle = controlsIconStyle,
                    isControlsFilled = isControlsFilled,
                    useCustomControlsColor = useCustomControlsColor,
                    controlsColorPalette = controlsColorPalette,
                    onRequestAudioPermission = { recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                )

            }
        }
    }

    override fun onDestroy() {
        val settingsManager = SettingsManager.getInstance(this)
        if (settingsManager.stopOnTaskRemoved && isFinishing) {
            val pm = PlaybackManager.getInstance(this)
            pm.pause()
            val intent = Intent(this, MusicService::class.java).apply {
                action = MusicService.ACTION_DISMISS
            }
            startService(intent)
        }
        super.onDestroy()
    }
}

/** The selected folder as a readable label: "primary:Music/MyMusic" becomes "Music/MyMusic". */
private fun scopedFolderLabel(treeUri: String?): String? {
    val raw = treeUri?.takeIf { it.isNotBlank() } ?: return null
    // The segment is already decoded by Uri.
    val segment = runCatching { android.net.Uri.parse(raw).lastPathSegment }.getOrNull() ?: return null
    return segment.substringAfter(':', segment).trim().ifBlank { null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    themeMode: Int,
    onThemeModeChange: () -> Unit,
    rawAllSongs: List<Song>,
    folders: List<String>,
    isSectionCustomizationEnabled: Boolean,
    allFolders: List<String>,
    selectedFolder: String,
    onSelectedFolderChange: (String) -> Unit,
    defaultSectionTab: String = "",
    onDefaultSectionTabChange: (String) -> Unit = {},
    showFolderSheet: Boolean,
    onShowFolderSheetChange: (Boolean) -> Unit,
    hiddenFolders: MutableState<Set<String>>,
    currentSong: Song?,
    onCurrentSongChange: (Song?) -> Unit,
    isPlaying: Boolean,
    onIsPlayingChange: (Boolean) -> Unit,
    isPlayerExpanded: Boolean,
    onIsPlayerExpandedChange: (Boolean) -> Unit,
    playbackProgress: () -> Float,
    onPlaybackProgressChange: (Float) -> Unit,
    hasPermission: Boolean,
    playbackManager: PlaybackManager,
    onRefreshSongs: () -> Unit,
    musicViewModel: com.demonlab.lune.ui.viewmodels.MusicViewModel,
    settingsManager: SettingsManager,
    coverShape: Int,
    coverScale: Float,
    coverSpin: Boolean,
    coverVinylEffect: Boolean,
    controlsIconStyle: Int,
    isControlsFilled: Boolean,
    useCustomControlsColor: Boolean,
    controlsColorPalette: Int,
    onRequestAudioPermission: () -> Unit
) {
    val context = LocalContext.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = if (currentSong != null && !settingsManager.isMiniPlayerMinimized) {
        bottomInset + 168.dp
    } else {
        bottomInset + 94.dp
    }
    var miniCoverBounds by remember { mutableStateOf<Rect?>(null) }
    val playerExpansionFraction = remember { Animatable(if (isPlayerExpanded) 1f else 0f) }

    val libraryReadyCount = musicViewModel.libraryReadyCount
    LaunchedEffect(libraryReadyCount) {
        if (libraryReadyCount != null) {
            Toast.makeText(
                context,
                context.getString(R.string.mod_scan_ready, libraryReadyCount),
                Toast.LENGTH_LONG
            ).show()
            musicViewModel.consumeLibraryReady()
        }
    }

    val libraryUpToDate = musicViewModel.libraryUpToDate
    LaunchedEffect(libraryUpToDate) {
        if (libraryUpToDate) {
            Toast.makeText(context, context.getString(R.string.mod_scan_none), Toast.LENGTH_LONG).show()
            musicViewModel.consumeLibraryUpToDate()
        }
    }

    LaunchedEffect(isPlayerExpanded) {
        val target = if (isPlayerExpanded) 1f else 0f
        if (playerExpansionFraction.targetValue != target) {
            val spec = if (target == 1f) {
                tween<Float>(durationMillis = 380, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
            } else {
                tween<Float>(durationMillis = 320, easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f))
            }
            playerExpansionFraction.animateTo(
                targetValue = target,
                animationSpec = spec
            )
        }
    }
    val expansionProgress = playerExpansionFraction.value
    val sTabAlbumArtists = stringResource(R.string.tab_album_artists)
    val sTabGenres = stringResource(R.string.tab_genres)

    val visibleFolders = remember(allFolders, hiddenFolders.value) {
        allFolders.filter { !hiddenFolders.value.contains(it) }
    }

    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var infoSong by remember { mutableStateOf<Song?>(null) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showSectionMenuSheet by remember { mutableStateOf(false) }
    var showMainAddToPlaylistDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var songToDelete by remember { mutableStateOf<Song?>(null) }
    var undoSecondsRemaining by remember { mutableIntStateOf(0) }
    var undoProgress by remember { mutableFloatStateOf(1f) }
    var selectedPlaylist by remember { mutableStateOf<com.demonlab.lune.data.Playlist?>(null) }
    
    val isDarkThemeMini = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val hasBlurBackgroundMini = settingsManager.isBlurEnabled &&
        (if (isDarkThemeMini) settingsManager.isBlurDarkMode else settingsManager.isBlurLightMode)
    val listActiveControlsColor = if (useCustomControlsColor) getControlsPrimaryColor(useCustomControlsColor, controlsColorPalette) else null

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(initialHeightOffset = -Float.MAX_VALUE)
    )
    
    var showMenu by remember { mutableStateOf(false) }
    var selectedAlbum by remember { mutableStateOf<Album?>(null) }
    var statsSection by remember { mutableStateOf<StatsSection?>(null) }
    var detailAlbumArtistName by remember { mutableStateOf<String?>(null) }
    var selectedFolderItem by remember { mutableStateOf<String?>(null) }
    var isAlbumView by remember { mutableStateOf(settingsManager.albumBrowseMode) }
    var folderHierarchyMode by remember { mutableStateOf(settingsManager.folderHierarchyMode) }
    var tracksViewStyle by remember { mutableIntStateOf(settingsManager.tracksViewStyle) }
    var showSectionHeaders by remember { mutableStateOf(settingsManager.showSectionHeaders) }
    val categoryCoverUpdates by CategoryCoverManager.updates.collectAsState()

    val pagerState = rememberPagerState(
        pageCount = { folders.size },
        initialPage = (folders.indexOf(selectedFolder).coerceAtLeast(0))
    )

    val currentActiveFolder = folders.getOrNull(pagerState.currentPage) ?: selectedFolder
    var isPagerProgrammaticScroll by remember { mutableStateOf(false) }

    LaunchedEffect(selectedFolder, folders) {
        val target = folders.indexOf(selectedFolder)
        if (target >= 0 && pagerState.currentPage != target) {
            isPagerProgrammaticScroll = true
            pagerState.scrollToPage(target)
            isPagerProgrammaticScroll = false
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (!isPagerProgrammaticScroll) {
            val currentTarget = folders.getOrNull(pagerState.currentPage)
            if (currentTarget != null && currentTarget != selectedFolder) {
                onSelectedFolderChange(currentTarget)
            }
        }
    }

    val visibleSongs = remember(rawAllSongs, hiddenFolders.value) {
        rawAllSongs.filter { !hiddenFolders.value.contains(it.folderName) }
    }

    fun openAlbumByName(albumName: String, albumArtist: String) {
        val albumSongs = visibleSongs.filter {
            it.album.trim().equals(albumName.trim(), ignoreCase = true) &&
                it.displayAlbumArtist.trim().equals(albumArtist.trim(), ignoreCase = true)
        }
        if (albumSongs.isEmpty()) return
        selectedAlbum = Album(
            id = Album.idFor(albumArtist, albumName),
            name = albumSongs.first().album,
            artist = albumSongs.first().displayAlbumArtist,
            albumArtUri = albumSongs.first().albumArtUri,
            coverUrl = albumSongs.first().coverUrl,
            songs = albumSongs.sortedWith(compareBy({ it.trackNumber }, { it.title }))
        )
        isAlbumView = true
        onIsPlayerExpandedChange(false)
        onSelectedFolderChange("ALBUMS")
    }

    fun openAlbumArtistByName(albumArtistName: String) {
        val albumArtistSongs = visibleSongs.filter {
            it.displayAlbumArtist.trim().equals(albumArtistName.trim(), ignoreCase = true)
        }
        if (albumArtistSongs.isEmpty()) return
        selectedAlbum = Album(
            id = albumArtistName.hashCode().toLong(),
            name = albumArtistName,
            artist = "",
            albumArtUri = albumArtistSongs.firstOrNull()?.albumArtUri,
            coverUrl = albumArtistSongs.firstOrNull()?.coverUrl,
            songs = albumArtistSongs
        )
        isAlbumView = false
        onIsPlayerExpandedChange(false)
        onSelectedFolderChange("ALBUM_ARTISTS")
    }

    fun openTrackArtistByName(artistName: String) {
        val wanted = artistName.trim()
        val artistSongs = visibleSongs.filter { song ->
            song.artist.split(",").any { it.trim().equals(wanted, ignoreCase = true) }
        }
        if (artistSongs.isEmpty()) return
        selectedAlbum = Album(
            id = artistName.hashCode().toLong(),
            name = artistName,
            artist = "",
            albumArtUri = artistSongs.firstOrNull()?.albumArtUri,
            coverUrl = artistSongs.firstOrNull()?.coverUrl,
            songs = artistSongs.sortedBy { it.title }
        )
        isAlbumView = false
        onIsPlayerExpandedChange(false)
        onSelectedFolderChange("ARTISTS")
    }

    val contextId = remember(selectedFolder) {
        when (selectedFolder) {
            "RESUME", "STATS", "ALL", "ALBUMS", "ARTISTS", "GENRES" -> -100L
            "FAVORITES" -> -200L
            else -> selectedFolder.hashCode().toLong()
        }
    }
    val currentSortKey = remember(selectedFolder, selectedPlaylist, selectedAlbum, selectedFolderItem) {
        when {
            selectedPlaylist != null -> "playlist_${selectedPlaylist?.id}"
            selectedAlbum != null -> "album_${selectedAlbum?.name}"
            selectedFolderItem != null -> "folder_item_$selectedFolderItem"
            else -> "folder_$selectedFolder"
        }
    }
    val activeContextId = remember(selectedFolder, selectedPlaylist, selectedAlbum, selectedFolderItem) {
        when {
            selectedPlaylist != null -> selectedPlaylist?.id ?: -1L
            selectedAlbum != null -> selectedAlbum?.id ?: -1L
            selectedFolderItem != null -> selectedFolderItem?.hashCode()?.toLong() ?: -1L
            else -> contextId
        }
    }
    var activeSortOption by remember(currentSortKey) {
        mutableStateOf(settingsManager.getSortOption(currentSortKey))
    }
    var activeIsSortAscending by remember(currentSortKey) {
        mutableStateOf(settingsManager.getIsSortAscending(currentSortKey))
    }
    var activeIsCaseSensitive by remember(currentSortKey) {
        mutableStateOf(settingsManager.getIsCaseSensitiveSort(currentSortKey))
    }

    data class FolderEntry(val name: String, val depth: Int, val isVirtual: Boolean)

    val folderSortOption = if (selectedFolder == "FOLDERS") activeSortOption else settingsManager.getSortOption("folder_FOLDERS")
    val folderSortAscending = if (selectedFolder == "FOLDERS") activeIsSortAscending else settingsManager.getIsSortAscending("folder_FOLDERS")
    val folderCaseSensitive = if (selectedFolder == "FOLDERS") activeIsCaseSensitive else settingsManager.getIsCaseSensitiveSort("folder_FOLDERS")

    // Counting songs per folder inside the list items or the comparator scanned
    // the whole library once per folder row (millions of comparisons on scroll).
    val songCountByFolder = remember(rawAllSongs) {
        rawAllSongs.groupingBy { it.folderName }.eachCount()
    }
    val firstSongByFolder = remember(rawAllSongs) {
        rawAllSongs.associateBy { it.folderName }
    }

    val hierarchyEntries = remember(visibleFolders, firstSongByFolder, songCountByFolder, folderHierarchyMode, folderSortOption, folderSortAscending, folderCaseSensitive) {
        val folderComparator: Comparator<String> = when (folderSortOption) {
            "TRACK_COUNT" -> compareBy { folder -> songCountByFolder[folder] ?: 0 }
            else -> if (folderCaseSensitive) compareBy { it } else compareBy { it.lowercase(java.util.Locale.getDefault()) }
        }
        val comparator = if (folderSortAscending) folderComparator else folderComparator.reversed()

        if (!folderHierarchyMode) {
            visibleFolders.sortedWith(comparator).map { FolderEntry(it, 0, false) }
        } else {
            val dirMap = visibleFolders.mapNotNull { folder ->
                firstSongByFolder[folder]
                    ?.let { folder to it.path.substringBeforeLast("/") }
            }.toMap()

            val songDirDepths = dirMap.values.map { it.count { c -> c == '/' } }
            val minDepth = if (songDirDepths.isEmpty()) 0 else songDirDepths.min()

            val virtualParents = mutableMapOf<String, String>()
            for ((folder, dir) in dirMap) {
                val depth = dir.count { c -> c == '/' }
                val parentPath = dir.substringBeforeLast("/")
                val parentName = parentPath.substringAfterLast("/")
                if (parentName !in visibleFolders && depth > minDepth) {
                    virtualParents[parentName] = parentPath
                }
            }

            val allNames = dirMap.keys + virtualParents.keys

            val childrenMap = mutableMapOf<String, MutableList<String>>()
            val roots = mutableListOf<String>()

            for ((folder, dir) in dirMap) {
                val parentDir = dir.substringBeforeLast("/")
                val parentName = parentDir.substringAfterLast("/")
                if (parentName in allNames) {
                    childrenMap.getOrPut(parentName) { mutableListOf() }.add(folder)
                } else {
                    roots.add(folder)
                }
            }

            for ((parentName, parentPath) in virtualParents) {
                val grandParentDir = parentPath.substringBeforeLast("/")
                val grandParentName = grandParentDir.substringAfterLast("/")
                if (grandParentName in allNames) {
                    childrenMap.getOrPut(grandParentName) { mutableListOf() }.add(parentName)
                } else {
                    roots.add(parentName)
                }
            }

            val entries = mutableListOf<FolderEntry>()
            fun addEntry(name: String, depth: Int) {
                val isVirtual = name !in visibleFolders
                entries.add(FolderEntry(name, depth, isVirtual))
                childrenMap[name]?.sortedWith(comparator)?.forEach { addEntry(it, depth + 1) }
            }
            roots.sortedWith(comparator).forEach { addEntry(it, 0) }
            visibleFolders.filter { it !in dirMap }.sortedWith(comparator).forEach {
                entries.add(FolderEntry(it, 0, false))
            }
            entries
        }
    }

    val albumSortOption = if (selectedFolder == "ALBUMS") activeSortOption else settingsManager.getSortOption("folder_ALBUMS")
    val albumSortAscending = if (selectedFolder == "ALBUMS") activeIsSortAscending else settingsManager.getIsSortAscending("folder_ALBUMS")
    val albumCaseSensitive = if (selectedFolder == "ALBUMS") activeIsCaseSensitive else settingsManager.getIsCaseSensitiveSort("folder_ALBUMS")

    val albumsList = remember(rawAllSongs, hiddenFolders.value, albumSortOption, albumSortAscending, albumCaseSensitive) {
        val base = rawAllSongs.filter { !hiddenFolders.value.contains(it.folderName) }
            .groupBy { Album.keyFor(it.displayAlbumArtist, it.album) }
            .map { (_, songs) ->
                val albumName = songs.first().album.trim()
                val albumArtist = songs.first().displayAlbumArtist.trim()
                Album(
                    id = Album.idFor(albumArtist, albumName),
                    name = albumName,
                    artist = albumArtist,
                    albumArtUri = songs.first().albumArtUri,
                    coverUrl = songs.first().coverUrl,
                    songs = songs.sortedBy { it.title }
                )
            }
        val comparator: Comparator<Album> = when (albumSortOption) {
            "ARTIST" -> compareBy { artistSortName(it.artist, albumCaseSensitive) }
            "TRACK_COUNT" -> compareBy { it.songs.size }
            "DATE_ADDED" -> compareBy { it.songs.maxOfOrNull { s -> s.dateAdded } ?: 0L }
            "RELEASE_YEAR" -> compareBy { it.year ?: Int.MAX_VALUE }
            "DURATION" -> compareBy { it.songs.sumOf { s -> s.duration } }
            else -> if (albumCaseSensitive) compareBy { it.name } else compareBy { it.name.lowercase(java.util.Locale.getDefault()) }
        }
        if (albumSortAscending) base.sortedWith(comparator) else base.sortedWith(comparator.reversed())
    }

    val artistSortOption = if (selectedFolder == "ARTISTS") activeSortOption else settingsManager.getSortOption("folder_ARTISTS")
    val artistSortAscending = if (selectedFolder == "ARTISTS") activeIsSortAscending else settingsManager.getIsSortAscending("folder_ARTISTS")
    val artistCaseSensitive = if (selectedFolder == "ARTISTS") activeIsCaseSensitive else settingsManager.getIsCaseSensitiveSort("folder_ARTISTS")

    val artistsList = remember(rawAllSongs, hiddenFolders.value, artistSortOption, artistSortAscending, artistCaseSensitive) {
        val base = rawAllSongs.filter { !hiddenFolders.value.contains(it.folderName) }
            .groupBy { it.artist }
            .map { (artistName, songs) -> 
                Album(
                    id = artistName.hashCode().toLong(),
                    name = artistName, 
                    artist = "", 
                    albumArtUri = songs.first().albumArtUri, 
                    coverUrl = songs.first().coverUrl, 
                    songs = songs.sortedWith(compareBy({ it.album }, { it.title }))
                ) 
            }
        val comparator: Comparator<Album> = when (artistSortOption) {
            "TRACK_COUNT" -> compareBy { it.songs.size }
            "ALBUM_COUNT" -> compareBy { it.songs.map { s -> s.album }.distinct().size }
            else -> compareBy { artistSortName(it.name, artistCaseSensitive) }
        }
        if (artistSortAscending) base.sortedWith(comparator) else base.sortedWith(comparator.reversed())
    }

    val albumArtistSortOption = if (selectedFolder == "ALBUM_ARTISTS") activeSortOption else settingsManager.getSortOption("folder_ALBUM_ARTISTS")
    val albumArtistSortAscending = if (selectedFolder == "ALBUM_ARTISTS") activeIsSortAscending else settingsManager.getIsSortAscending("folder_ALBUM_ARTISTS")
    val albumArtistCaseSensitive = if (selectedFolder == "ALBUM_ARTISTS") activeIsCaseSensitive else settingsManager.getIsCaseSensitiveSort("folder_ALBUM_ARTISTS")

    val albumArtistsList = remember(rawAllSongs, hiddenFolders.value, albumArtistSortOption, albumArtistSortAscending, albumArtistCaseSensitive) {
        val base = rawAllSongs.filter { !hiddenFolders.value.contains(it.folderName) }
            .groupBy { it.displayAlbumArtist }
            .map { (albumArtistName, songs) ->
                Album(
                    id = albumArtistName.hashCode().toLong(),
                    name = albumArtistName,
                    artist = "",
                    albumArtUri = songs.first().albumArtUri,
                    coverUrl = songs.first().coverUrl,
                    songs = songs.sortedWith(compareBy({ it.album }, { it.trackNumber }, { it.title }))
                )
            }
        val comparator: Comparator<Album> = when (albumArtistSortOption) {
            "TRACK_COUNT" -> compareBy { it.songs.size }
            "ALBUM_COUNT" -> compareBy { it.songs.map { s -> s.album }.distinct().size }
            else -> compareBy { artistSortName(it.name, albumArtistCaseSensitive) }
        }
        if (albumArtistSortAscending) base.sortedWith(comparator) else base.sortedWith(comparator.reversed())
    }

    val genreSortOption = if (selectedFolder == "GENRES") activeSortOption else settingsManager.getSortOption("folder_GENRES")
    val genreSortAscending = if (selectedFolder == "GENRES") activeIsSortAscending else settingsManager.getIsSortAscending("folder_GENRES")
    val genreCaseSensitive = if (selectedFolder == "GENRES") activeIsCaseSensitive else settingsManager.getIsCaseSensitiveSort("folder_GENRES")

    val genresList = remember(rawAllSongs, hiddenFolders.value, genreSortOption, genreSortAscending, genreCaseSensitive) {
        val base = rawAllSongs.filter { !hiddenFolders.value.contains(it.folderName) }
            .groupBy {
                val g = it.genre?.trim()
                if (g.isNullOrEmpty() || g.equals("<unknown>", ignoreCase = true) || g.equals("unknown", ignoreCase = true)) {
                    "Desconocido"
                } else {
                    g
                }
            }
            .map { (genreName, songs) ->
                Album(
                    id = genreName.hashCode().toLong(),
                    name = genreName,
                    artist = "",
                    albumArtUri = songs.firstOrNull { it.albumArtUri != null }?.albumArtUri,
                    coverUrl = songs.firstOrNull { it.coverUrl != null }?.coverUrl,
                    songs = songs.sortedWith(compareBy({ it.album }, { it.title }))
                )
            }
        val comparator: Comparator<Album> = when (genreSortOption) {
            "TRACK_COUNT" -> compareBy { it.songs.size }
            else -> if (genreCaseSensitive) {
                compareBy { if (it.name == "Desconocido") "\uffff" else it.name }
            } else {
                compareBy { if (it.name == "Desconocido") "\uffff" else it.name.lowercase(java.util.Locale.getDefault()) }
            }
        }
        if (genreSortAscending) base.sortedWith(comparator) else base.sortedWith(comparator.reversed())
    }

    // A jump letter only means something when the list is ordered by name. In the
    // count sorts it would hop between initials with no alphabetical grouping.
    val artistItemLetter: (Album) -> String = {
        if (artistSortOption == "TRACK_COUNT" || artistSortOption == "ALBUM_COUNT") "" else artistLetter(it.name)
    }
    val albumArtistItemLetter: (Album) -> String = {
        if (albumArtistSortOption == "TRACK_COUNT" || albumArtistSortOption == "ALBUM_COUNT") "" else artistLetter(it.name)
    }
    val genreItemLetter: (Album) -> String = {
        if (genreSortOption == "TRACK_COUNT") "" else firstLetter(it.name)
    }

    LaunchedEffect(selectedFolder) {
        if (selectedFolder.isNotEmpty()) {
            settingsManager.lastCategory = selectedFolder
        }
    }

    LaunchedEffect(folders) {
        if (selectedFolder !in folders && selectedFolder.isNotEmpty()) {
            onSelectedFolderChange("RESUME")
        }
        if (isSectionCustomizationEnabled &&
            playbackManager.activeCategory != null &&
            playbackManager.activeCategory !in folders &&
            playbackManager.activeCategory != PlaybackManager.CATEGORY_RADIO
        ) {
            playbackManager.stopAndClearQueue()
        }
    }



    if (statsSection != null) {
        BackHandler {
            statsSection = null
        }
    }

    if (selectedAlbum != null) {
        BackHandler {
            selectedAlbum = null
        }
    }
    
    if (selectedPlaylist != null) {
        BackHandler {
            selectedPlaylist = null
        }
    }

    if (selectedFolderItem != null) {
        BackHandler {
            selectedFolderItem = null
        }
    }

    val vibrator = LocalContext.current.getSystemService(android.os.Vibrator::class.java)!!

    val playNext = {
        if (settingsManager.isHapticVibrationEnabled) {
            vibrator.triggerLightVibration()
        }
        playbackManager.playNextFromService()
        onCurrentSongChange(playbackManager.currentSong)
        onIsPlayingChange(playbackManager.isPlaying)
    }

    @Composable
    fun AnimatedLogo(
        isPlaying: Boolean,
        modifier: Modifier = Modifier,
        tintColor: Color = MaterialTheme.colorScheme.primary
    ) {
        val rotation = remember { Animatable(0f) }

        LaunchedEffect(isPlaying) {
            if (isPlaying) {
                while (true) {
                    rotation.animateTo(
                        targetValue = 360f,
                        animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
                    )
                    rotation.snapTo(0f)
                }
            } else {
                rotation.snapTo(0f)
            }
        }

        Box(
            modifier = modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_logo_diamonds),
                contentDescription = null,
                tint = tintColor.copy(alpha = 0.3f),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(rotationZ = rotation.value)
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_logo_note),
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    val playPrevious = {
        if (settingsManager.isHapticVibrationEnabled) {
            vibrator.triggerLightVibration()
        }
        playbackManager.playPreviousFromService()
        onCurrentSongChange(playbackManager.currentSong)
        onIsPlayingChange(playbackManager.isPlaying)
    }

    var showSearchScreen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val scrollToCurrentTrigger = remember { mutableStateOf(0) }

        if (hasBlurBackgroundMini && currentSong != null && !isPlayerExpanded) {
            Crossfade(
                targetState = currentSong.toArtwork(),
                animationSpec = tween(durationMillis = 350, easing = LinearOutSlowInEasing),
                label = "GlobalBlurCrossfade"
            ) { targetSong ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(40.dp)
                            .alpha(if (isDarkThemeMini) 0.35f else 0.45f)
                    ) {
                        val sharedBlurReq = remember(targetSong.id, targetSong.coverUrl) {
                            ImageRequest.Builder(context)
                                .data(targetSong.coverUrl ?: targetSong.uri)
                                .size(200, 200)
                                .build()
                        }
                        AsyncImage(
                            model = sharedBlurReq,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isDarkThemeMini) {
                                    Color.Black.copy(alpha = 0.52f)
                                } else {
                                    Color.Black.copy(alpha = 0.28f)
                                }
                            )
                    )
                }
            }
        }

        Scaffold(
            snackbarHost = { 
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter) // Restored to standard position
                        .padding(bottom = if (currentSong != null && !isPlayerExpanded) 80.dp else 0.dp)
                ) { data ->
                    Surface(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(vertical = 8.dp, horizontal = 12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Countdown
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(32.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { undoProgress },
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 2.dp,
                                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                )
                                Text(
                                    text = undoSecondsRemaining.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            // Message
                            Text(
                                text = data.visuals.message,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Action
                            data.visuals.actionLabel?.let { label ->
                                TextButton(
                                    onClick = { data.performAction() },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp) // Match countdown height for balance
                                ) {
                                    Text(
                                        text = label, 
                                        fontWeight = FontWeight.Bold, 
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = if (hasBlurBackgroundMini && currentSong != null) Color.Transparent else MaterialTheme.colorScheme.surface,
            topBar = {
                val activePrimary = getControlsPrimaryColor(useCustomControlsColor, controlsColorPalette)
                val titleColor = if (useCustomControlsColor) {
                    activePrimary
                } else if (hasBlurBackgroundMini) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.primary
                }

                val actionBtnBg = if (useCustomControlsColor) {
                    activePrimary.copy(alpha = 0.20f)
                } else if (hasBlurBackgroundMini) {
                    Color.White.copy(alpha = 0.15f)
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                }

                val actionBtnTint = if (useCustomControlsColor) {
                    activePrimary
                } else if (hasBlurBackgroundMini) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.primary
                }

                LargeTopAppBar(
                    title = { 
                        val customTitle by settingsManager.customTitleFlow.collectAsState()
                        val appDefaultTitle = if (customTitle.isEmpty()) "Lune" else customTitle

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AnimatedLogo(
                                isPlaying = isPlaying,
                                tintColor = titleColor,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            ResponsiveText(
                                text = appDefaultTitle,
                                modifier = Modifier.fillMaxWidth(),
                                targetTextSize = 26.sp,
                                color = titleColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    actions = {
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (showSectionHeaders) 0f else 180f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "headerChevronRotation"
                        )
                        IconButton(
                            onClick = {
                                val newState = !showSectionHeaders
                                showSectionHeaders = newState
                                settingsManager.showSectionHeaders = newState
                            }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = actionBtnBg,
                                modifier = Modifier
                                    .size(40.dp)
                                    .bounceClick()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = if (showSectionHeaders) stringResource(R.string.hide_headers) else stringResource(R.string.show_headers),
                                        tint = actionBtnTint,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .graphicsLayer { rotationZ = chevronRotation }
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onThemeModeChange
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = actionBtnBg,
                                modifier = Modifier
                                    .size(40.dp)
                                    .bounceClick()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (themeMode) {
                                            1 -> Icons.Outlined.LightMode
                                            2 -> Icons.Outlined.DarkMode
                                            else -> Icons.Outlined.BrightnessAuto
                                        },
                                        contentDescription = when (themeMode) {
                                            1 -> stringResource(R.string.theme_light)
                                            2 -> stringResource(R.string.theme_dark)
                                            else -> stringResource(R.string.theme_auto)
                                        },
                                        tint = actionBtnTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { 
                                context.startActivity(Intent(context, SettingsActivity::class.java))
                            },
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = actionBtnBg,
                                modifier = Modifier
                                    .size(40.dp)
                                    .bounceClick()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Settings,
                                        contentDescription = stringResource(R.string.settings),
                                        tint = actionBtnTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    titleContentColor = if (hasBlurBackgroundMini) (if (isDarkThemeMini) Color.White else MaterialTheme.colorScheme.onSurface) else MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(top = innerPadding.calculateTopPadding())) {

                // Only claim a folder while the scan is actually limited to it.
                val folderLabel = remember(settingsManager.musicFolderUri, settingsManager.showAllFoldersOnStart) {
                    if (settingsManager.showAllFoldersOnStart) null
                    else scopedFolderLabel(settingsManager.musicFolderUri)
                }
                val scanTotal = musicViewModel.tagScanTotal
                val scanDone = musicViewModel.tagScanProcessed
                val stripColor = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                if (folderLabel != null || scanTotal > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (folderLabel != null) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = stripColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = folderLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = stripColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        if (scanTotal > 0) {
                            LinearProgressIndicator(
                                progress = { (scanDone.toFloat() / scanTotal.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(3.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.mod_scan_progress, scanDone, scanTotal),
                                style = MaterialTheme.typography.labelSmall,
                                color = stripColor,
                                maxLines = 1
                            )
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                    beyondViewportPageCount = 1
                ) { pageIndex ->
                    val folder = folders.getOrElse(pageIndex) { "ALL" }

                    val pageFilteredSongs = remember(visibleSongs, folder) {
                        when (folder) {
                            "RESUME", "MIXES", "STATS", "ALL", "ALBUMS", "FOLDERS" -> visibleSongs
                            "ARTISTS" -> visibleSongs
                            "ALBUM_ARTISTS" -> visibleSongs
                            "GENRES" -> visibleSongs
                            "FAVORITES" -> visibleSongs.filter { it.isFavorite }
                            "PLAYLISTS" -> emptyList()
                            else -> visibleSongs.filter { it.folderName == folder }
                        }
                    }

                    val pageSortedSongs = remember(pageFilteredSongs, activeSortOption, activeIsSortAscending, activeIsCaseSensitive) {
                        playbackManager.getSortedList(pageFilteredSongs, activeSortOption, activeIsSortAscending, activeIsCaseSensitive)
                    }

                    val pageContextId = remember(folder) {
                        when (folder) {
                            "RESUME", "MIXES", "STATS", "ALL", "ALBUMS", "FOLDERS" -> -100L
                            "FAVORITES" -> -200L
                            else -> folder.hashCode().toLong()
                        }
                    }

                    val pageCurrentScreen = remember(folder, pageFilteredSongs.isEmpty()) {
                        when {
                            folder == "RESUME" -> "RESUME"
                            folder == "STATS" -> "STATS"
                            folder == "MIXES" -> "MIXES"
                            folder == "ALBUMS" -> "ALBUM_GRID"
                            folder == "ARTISTS" -> "ARTIST_GRID"
                            folder == "ALBUM_ARTISTS" -> "ALBUM_ARTIST_GRID"
                            folder == "GENRES" -> "GENRE_GRID"
                            folder == "FOLDERS" -> "FOLDER_GRID"
                            folder == "PLAYLISTS" -> "PLAYLIST_GRID"
                            folder == "FAVORITES" -> "FAVORITES"
                            pageFilteredSongs.isEmpty() -> "EMPTY"
                            else -> "LIST"
                        }
                    }

                    val pageMainListState = remember(folder) { LazyListState() }

                    when (pageCurrentScreen) {

                        "RESUME" -> {
                            com.demonlab.lune.ui.screens.ResumeScreen(
                                viewModel = musicViewModel,
                                allSongs = pageFilteredSongs,
                                allPlaylists = musicViewModel.playlists,
                                bottomPadding = bottomPadding,
                                currentSong = currentSong,
                                hasBlurBackground = hasBlurBackgroundMini,
                                isDarkTheme = isDarkThemeMini,
                                useCustomControlsColor = useCustomControlsColor,
                                controlsColorPalette = controlsColorPalette,
                                onSongClick = { song, listContext, queueId, category ->
                                    onCurrentSongChange(song)
                                    playbackManager.play(song, listContext, queueId, category = category, shuffleMode = playbackManager.isShuffle)
                                    onIsPlayingChange(true)
                                },
                                onPlaylistClick = { playlist ->
                                    selectedPlaylist = playlist
                                },
                                onArtistClick = { artistName ->
                                    val artistSongs = visibleSongs.filter { it.artist.trim().equals(artistName.trim(), ignoreCase = true) }
                                    val artistAlbum = Album(
                                        id = artistName.hashCode().toLong(),
                                        name = artistName,
                                        artist = "",
                                        albumArtUri = artistSongs.firstOrNull()?.albumArtUri,
                                        coverUrl = artistSongs.firstOrNull()?.coverUrl,
                                        songs = artistSongs.sortedBy { it.title }
                                    )
                                    selectedAlbum = artistAlbum
                                    isAlbumView = false
                                    onSelectedFolderChange("ARTISTS")
                                },
                                onAlbumClick = { album ->
                                    selectedAlbum = album
                                    isAlbumView = true
                                },
                                onGenreClick = { genreName ->
                                    val genreSongs = if (genreName == "Desconocido") {
                                        visibleSongs.filter {
                                            val g = it.genre?.trim()
                                            g.isNullOrEmpty() || g.equals("<unknown>", ignoreCase = true) || g.equals("unknown", ignoreCase = true)
                                        }
                                    } else {
                                        visibleSongs.filter { it.genre?.trim() == genreName }
                                    }
                                    val genreAlbum = Album(
                                        id = genreName.hashCode().toLong(),
                                        name = genreName,
                                        artist = "",
                                        albumArtUri = genreSongs.firstOrNull()?.albumArtUri,
                                        coverUrl = genreSongs.firstOrNull()?.coverUrl,
                                        songs = genreSongs.sortedBy { it.title }
                                    )
                                    selectedAlbum = genreAlbum
                                    isAlbumView = false
                                    onSelectedFolderChange("GENRES")
                                }
                            )
                        }
                        "STATS" -> {
                            StatsScreen(
                                viewModel = musicViewModel,
                                allSongs = pageFilteredSongs,
                                bottomPadding = bottomPadding,
                                hasBlurBackground = hasBlurBackgroundMini,
                                onSongClick = { song, listContext, queueId, category ->
                                    onCurrentSongChange(song)
                                    playbackManager.play(song, listContext, queueId, category = category, shuffleMode = playbackManager.isShuffle)
                                    onIsPlayingChange(true)
                                },
                                onAlbumClick = { album ->
                                    selectedAlbum = album
                                    isAlbumView = true
                                },
                                onAlbumArtistClick = { albumArtistName ->
                                    openAlbumArtistByName(albumArtistName)
                                },
                                onPlaylistClick = { playlist ->
                                    selectedPlaylist = playlist
                                },
                                onSeeAll = { section ->
                                    statsSection = section
                                }
                            )
                        }
                        "MIXES" -> {
                            com.demonlab.lune.ui.screens.ai.AiMixesScreen(
                                allSongs = visibleSongs,
                                playbackManager = playbackManager,
                                viewModel = musicViewModel,
                                hasBlurBackground = hasBlurBackgroundMini,
                                isDarkTheme = isDarkThemeMini,
                                bottomPadding = bottomPadding
                            )
                        }
                        "ALBUM_GRID" -> {
                            var viewStyle by remember { mutableIntStateOf(settingsManager.albumViewStyle) }
                            
                            Column(modifier = Modifier.fillMaxSize()) {
                                AnimatedVisibility(
                                    visible = showSectionHeaders,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    HeaderSurface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        hasBlurBackground = hasBlurBackgroundMini && currentSong != null
                                    ) {
                                        AlbumsListHeader(
                                            albumCount = albumsList.size,
                                            viewStyle = viewStyle,
                                            onToggleViewStyle = {
                                                val newStyle = if (viewStyle == 0) 1 else 0
                                                viewStyle = newStyle
                                                settingsManager.albumViewStyle = newStyle
                                            },
                                            isAlbumView = true,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            isSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending,
                                            onSortClick = { showSortSheet = true },
                                            useCustomControlsColor = useCustomControlsColor,
                                            controlsColorPalette = controlsColorPalette,
                                            onToggleAlbumView = null
                                        )
                                    }
                                }
                                
                                Box(modifier = Modifier.weight(1f)) {
                                    if (viewStyle == 0) {
                                        AlbumGrid(
                                            albums = albumsList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            customActiveColor = listActiveControlsColor,
                                            activePlaylistId = currentSong?.let { Album.idFor(it.displayAlbumArtist, it.album) },
                                            category = "ALBUMS",
                                            isFavorite = { musicViewModel.isFavoriteAlbum(it.artist, it.name) },
                                            onFavoriteClick = { album ->
                                                musicViewModel.toggleFavoriteAlbum(album.artist, album.name)
                                            },
                                            itemLetter = {
                                                when (albumSortOption) {
                                                    "ARTIST" -> artistLetter(it.artist)
                                                    "ALPHABETICAL" -> firstLetter(it.name)
                                                    else -> ""
                                                }
                                            }
                                        )
                                    } else {
                                        AlbumStackedCarousel(
                                            albums = albumsList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            activePlaylistId = currentSong?.let { Album.idFor(it.displayAlbumArtist, it.album) },
                                            itemLetter = {
                                                when (albumSortOption) {
                                                    "ARTIST" -> artistLetter(it.artist)
                                                    "ALPHABETICAL" -> firstLetter(it.name)
                                                    else -> ""
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        "ARTIST_GRID" -> {
                            var viewStyle by remember { mutableIntStateOf(settingsManager.albumViewStyle) }
                            
                            Column(modifier = Modifier.fillMaxSize()) {
                                AnimatedVisibility(
                                    visible = showSectionHeaders,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    HeaderSurface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        hasBlurBackground = hasBlurBackgroundMini && currentSong != null
                                    ) {
                                        AlbumsListHeader(
                                            albumCount = artistsList.size,
                                            viewStyle = viewStyle,
                                            onToggleViewStyle = {
                                                val newStyle = if (viewStyle == 0) 1 else 0
                                                viewStyle = newStyle
                                                settingsManager.albumViewStyle = newStyle
                                            },
                                            isAlbumView = false,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            isSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending,
                                            onSortClick = { showSortSheet = true },
                                            useCustomControlsColor = useCustomControlsColor,
                                            controlsColorPalette = controlsColorPalette,
                                            onToggleAlbumView = null
                                        )
                                    }
                                }
                                
                                Box(modifier = Modifier.weight(1f)) {
                                    if (viewStyle == 0) {
                                        AlbumGrid(
                                            albums = artistsList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            customActiveColor = listActiveControlsColor,
                                            activePlaylistId = currentSong?.artist?.hashCode()?.toLong(),
                                            category = "ARTISTS",
                                            itemLetter = artistItemLetter
                                        )
                                    } else {
                                        AlbumStackedCarousel(
                                            albums = artistsList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            activePlaylistId = currentSong?.artist?.hashCode()?.toLong(),
                                            itemLetter = artistItemLetter
                                        )
                                    }
                                }
                            }
                        }
                        "ALBUM_ARTIST_GRID" -> {
                            var viewStyle by remember { mutableIntStateOf(settingsManager.albumViewStyle) }

                            Column(modifier = Modifier.fillMaxSize()) {
                                AnimatedVisibility(
                                    visible = showSectionHeaders,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    HeaderSurface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        hasBlurBackground = hasBlurBackgroundMini && currentSong != null
                                    ) {
                                        AlbumsListHeader(
                                            albumCount = albumArtistsList.size,
                                            viewStyle = viewStyle,
                                            onToggleViewStyle = {
                                                val newStyle = if (viewStyle == 0) 1 else 0
                                                viewStyle = newStyle
                                                settingsManager.albumViewStyle = newStyle
                                            },
                                            isAlbumView = false,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            isSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending,
                                            onSortClick = { showSortSheet = true },
                                            useCustomControlsColor = useCustomControlsColor,
                                            controlsColorPalette = controlsColorPalette,
                                            onToggleAlbumView = null,
                                            title = sTabAlbumArtists,
                                            icon = SectionUi.icon("ALBUM_ARTISTS")
                                        )
                                    }
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    if (viewStyle == 0) {
                                        AlbumGrid(
                                            albums = albumArtistsList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            customActiveColor = listActiveControlsColor,
                                            activePlaylistId = currentSong?.displayAlbumArtist?.hashCode()?.toLong(),
                                            category = "ALBUM_ARTISTS",
                                            isFavorite = { musicViewModel.isFavoriteAlbumArtist(it.name) },
                                            onFavoriteClick = { album ->
                                                musicViewModel.toggleFavoriteAlbumArtist(album.name)
                                            },
                                            itemLetter = albumArtistItemLetter
                                        )
                                    } else {
                                        AlbumStackedCarousel(
                                            albums = albumArtistsList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            activePlaylistId = currentSong?.displayAlbumArtist?.hashCode()?.toLong(),
                                            itemLetter = albumArtistItemLetter
                                        )
                                    }
                                }
                            }
                        }
                        "GENRE_GRID" -> {
                            var viewStyle by remember { mutableIntStateOf(settingsManager.albumViewStyle) }
                            
                            Column(modifier = Modifier.fillMaxSize()) {
                                AnimatedVisibility(
                                    visible = showSectionHeaders,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    HeaderSurface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        hasBlurBackground = hasBlurBackgroundMini && currentSong != null
                                    ) {
                                        AlbumsListHeader(
                                            albumCount = genresList.size,
                                            viewStyle = viewStyle,
                                            onToggleViewStyle = {
                                                val newStyle = if (viewStyle == 0) 1 else 0
                                                viewStyle = newStyle
                                                settingsManager.albumViewStyle = newStyle
                                            },
                                            isAlbumView = false,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            isSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending,
                                            onSortClick = { showSortSheet = true },
                                            useCustomControlsColor = useCustomControlsColor,
                                            controlsColorPalette = controlsColorPalette,
                                            onToggleAlbumView = null,
                                            title = sTabGenres,
                                            icon = Icons.Default.Category
                                        )
                                    }
                                }
                                
                                Box(modifier = Modifier.weight(1f)) {
                                    if (viewStyle == 0) {
                                        AlbumGrid(
                                            albums = genresList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            isDarkTheme = isDarkThemeMini,
                                            customActiveColor = listActiveControlsColor,
                                            activePlaylistId = null,
                                            category = "GENRES",
                                            itemLetter = genreItemLetter
                                        )
                                    } else {
                                        AlbumStackedCarousel(
                                            albums = genresList,
                                            onAlbumClick = { selectedAlbum = it },
                                            bottomPadding = bottomPadding,
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            activePlaylistId = null,
                                            itemLetter = genreItemLetter
                                        )
                                    }
                                }
                            }
                        }
                        "PLAYLIST_GRID" -> {
                            PlaylistListScreen(
                                viewModel = musicViewModel,
                                onPlaylistClick = { selectedPlaylist = it },
                                onPlayPlaylist = { playlist ->
                                    musicViewModel.getSongsForPlaylist(playlist.id) { songs ->
                                        if (songs.isNotEmpty()) {
                                            playbackManager.play(songs[0], songs, playlist.id, playlist.name, category = "PLAYLISTS")
                                            onCurrentSongChange(songs[0])
                                            onIsPlayingChange(true)
                                        }
                                    }
                                },
                                onDeletePlaylist = { playlist ->
                                    val isActive = playbackManager.activePlaylistId == playlist.id
                                    musicViewModel.deletePlaylist(playlist) {
                                        playbackManager.checkPlaylistStatus()
                                        if (isActive) {
                                            if (musicViewModel.allSongs.isNotEmpty()) {
                                                playbackManager.play(currentSong ?: musicViewModel.allSongs[0], musicViewModel.allSongs, -100L, category = "ALL", shuffleMode = playbackManager.isShuffle)
                                            }
                                        }
                                    }
                                },
                                bottomPadding = bottomPadding,
                                hasBlurBackground = hasBlurBackgroundMini,
                                isSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending,
                                onSortClick = { showSortSheet = true },
                                useCustomControlsColor = useCustomControlsColor,
                                controlsColorPalette = controlsColorPalette,
                                showSectionHeader = showSectionHeaders
                            )
                        }
                        "FOLDER_GRID" -> {
                            val folderIconBg = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.secondaryContainer
                            val folderIconTint = if (hasBlurBackgroundMini) Color.White else MaterialTheme.colorScheme.primary
                            val folderTitleColor = if (hasBlurBackgroundMini) Color.White else MaterialTheme.colorScheme.onSurface
                            val folderCountColor = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.80f) else MaterialTheme.colorScheme.onSurfaceVariant
                            val folderActionInactiveBg = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.secondaryContainer
                            val folderActionInactiveTint = if (hasBlurBackgroundMini) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                            val activeControlsPrimary = getControlsPrimaryColor(useCustomControlsColor, controlsColorPalette)
                            val folderActionActiveBg = if (useCustomControlsColor) activeControlsPrimary else if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.35f) else MaterialTheme.colorScheme.primary
                            val folderActionActiveTint = if (folderActionActiveBg.luminance() > 0.45f) {
                                MaterialTheme.colorScheme.onPrimary.takeIf { it.luminance() < 0.4f } ?: Color(0xFF141316)
                            } else {
                                MaterialTheme.colorScheme.onPrimary.takeIf { it.luminance() > 0.6f } ?: Color.White
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                AnimatedVisibility(
                                    visible = showSectionHeaders,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    HeaderSurface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        hasBlurBackground = hasBlurBackgroundMini
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = folderIconBg,
                                                modifier = Modifier.height(44.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Folder,
                                                        contentDescription = null,
                                                        tint = folderIconTint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = visibleFolders.size.toString(),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = folderCountColor
                                                    )
                                                }
                                            }

                                            val isFolderSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending
                                            Surface(
                                                onClick = { showSortSheet = true },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isFolderSortActive) folderActionActiveBg else folderActionInactiveBg,
                                                modifier = Modifier.size(44.dp).bounceClick()
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (isFolderSortActive) Icons.Default.Schedule else Icons.Default.SortByAlpha,
                                                        contentDescription = stringResource(R.string.sort_options_title),
                                                        tint = if (isFolderSortActive) folderActionActiveTint else folderActionInactiveTint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            Surface(
                                                onClick = {
                                                    folderHierarchyMode = !folderHierarchyMode
                                                    settingsManager.folderHierarchyMode = folderHierarchyMode
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (folderHierarchyMode) folderActionActiveBg else folderActionInactiveBg,
                                                modifier = Modifier.size(44.dp).bounceClick()
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        if (folderHierarchyMode) Icons.AutoMirrored.Filled.List else Icons.Default.Folder,
                                                        contentDescription = null,
                                                        tint = if (folderHierarchyMode) folderActionActiveTint else folderActionInactiveTint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            Surface(
                                                onClick = { onShowFolderSheetChange(true) },
                                                shape = RoundedCornerShape(14.dp),
                                                color = folderActionInactiveBg,
                                                modifier = Modifier.size(44.dp).bounceClick()
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Default.FilterList,
                                                        contentDescription = null,
                                                        tint = folderActionInactiveTint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                val parentFolders = remember(hierarchyEntries) {
                                    hierarchyEntries.filterIndexed { index, entry ->
                                        index + 1 < hierarchyEntries.size && hierarchyEntries[index + 1].depth > entry.depth
                                    }.map { it.name }.toSet()
                                }

                                var expandedFolders by remember { mutableStateOf<Set<String>>(emptySet()) }

                                val filteredHierarchy = remember(hierarchyEntries, expandedFolders) {
                                    val result = mutableListOf<FolderEntry>()
                                    var i = 0
                                    while (i < hierarchyEntries.size) {
                                        val entry = hierarchyEntries[i]
                                        result.add(entry)
                                        val nextIdx = i + 1
                                        if (nextIdx < hierarchyEntries.size && hierarchyEntries[nextIdx].depth > entry.depth) {
                                            if (entry.name !in expandedFolders) {
                                                while (i + 1 < hierarchyEntries.size && hierarchyEntries[i + 1].depth > entry.depth) {
                                                    i++
                                                }
                                            }
                                        }
                                        i++
                                    }
                                    result
                                }

                                val folderDirMap = remember(visibleFolders, firstSongByFolder) {
                                    visibleFolders.mapNotNull { folder ->
                                        firstSongByFolder[folder]
                                            ?.let { folder to it.path.substringBeforeLast("/") }
                                    }.toMap()
                                }

                                val isFolderCategory = playbackManager.activeCategory == "FOLDERS"
                                val playingFolderName = remember(playbackManager.activePlaylistId, visibleFolders) {
                                    if (playbackManager.activeCategory == "FOLDERS" && playbackManager.activePlaylistId != null) {
                                        visibleFolders.firstOrNull { it.hashCode().toLong() == playbackManager.activePlaylistId }
                                    } else null
                                }

                                val ancestorNames = remember(playingFolderName, folderDirMap) {
                                    val playingDir = playingFolderName?.let { folderDirMap[it] } ?: return@remember emptySet()
                                    folderDirMap.filter { (name, dir) ->
                                        name != playingFolderName && playingDir.startsWith(dir + "/")
                                    }.keys
                                }

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(bottom = bottomPadding + 16.dp)
                                ) {
                                    if (folderHierarchyMode) {
                                        itemsIndexed(filteredHierarchy) { index, entry ->
                                            val songCount = songCountByFolder[entry.name] ?: 0
                                            val hasChildren = entry.name in parentFolders
                                            val isPlaying = isFolderCategory && playbackManager.activePlaylistId == entry.name.hashCode().toLong()
                                            val isAncestor = entry.name in ancestorNames
                                            val folderTitleColor = if (hasBlurBackgroundMini) Color.White else MaterialTheme.colorScheme.onSurface
                                            val folderSubColor = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            val folderIconBg = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.18f) else (if (entry.isVirtual) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.secondaryContainer)
                                            val folderIconTint = if (hasBlurBackgroundMini) Color.White else (if (entry.isVirtual) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSecondaryContainer)

                                            ListItem(
                                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                                supportingContent = {
                                                    if (!entry.isVirtual) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(14.dp), tint = folderSubColor)
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("$songCount", style = MaterialTheme.typography.bodySmall, color = folderSubColor)
                                                        }
                                                    }
                                                },
                                                leadingContent = {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = folderIconBg,
                                                            modifier = Modifier.size(56.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    Icons.Default.Folder,
                                                                    contentDescription = null,
                                                                    tint = folderIconTint,
                                                                    modifier = Modifier.size(24.dp)
                                                                )
                                                            }
                                                        }
                                                        if (isPlaying) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .size(14.dp)
                                                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                                    .border(2.dp, if (hasBlurBackgroundMini) Color.Transparent else MaterialTheme.colorScheme.surface, CircleShape)
                                                            )
                                                        }
                                                    }
                                                },
                                                trailingContent = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        if (isAncestor) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(8.dp)
                                                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                        }
                                                        if (hasChildren) {
                                                            IconButton(onClick = {
                                                                expandedFolders = if (entry.name in expandedFolders) {
                                                                    expandedFolders - entry.name
                                                                } else {
                                                                    expandedFolders + entry.name
                                                                }
                                                            }) {
                                                                Icon(
                                                                    if (entry.name in expandedFolders) Icons.Default.ArrowDropDown else Icons.AutoMirrored.Filled.ArrowRight,
                                                                    contentDescription = null,
                                                                    tint = folderSubColor
                                                                )
                                                            }
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .padding(start = (entry.depth * 24).dp)
                                                    .then(
                                                        if (entry.isVirtual) Modifier else Modifier.clickable { selectedFolderItem = entry.name }
                                                    )
                                            ) {
                                                Text(entry.name, fontWeight = FontWeight.SemiBold, color = folderTitleColor)
                                            }
                                        }
                                    } else {
                                        itemsIndexed(hierarchyEntries) { index, entry ->
                                            val songCount = songCountByFolder[entry.name] ?: 0
                                            val isPlaying = isFolderCategory && playbackManager.activePlaylistId == entry.name.hashCode().toLong()
                                            val folderTitleColor = if (hasBlurBackgroundMini) Color.White else MaterialTheme.colorScheme.onSurface
                                            val folderSubColor = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            val folderIconBg = if (hasBlurBackgroundMini) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.secondaryContainer
                                            val folderIconTint = if (hasBlurBackgroundMini) Color.White else MaterialTheme.colorScheme.onSecondaryContainer

                                            ListItem(
                                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                                supportingContent = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(14.dp), tint = folderSubColor)
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("$songCount", style = MaterialTheme.typography.bodySmall, color = folderSubColor)
                                                    }
                                                },
                                                leadingContent = {
                                                    val folderCustomCovers = remember(entry.name, categoryCoverUpdates) {
                                                        CategoryCoverManager.getCustomCovers(context, "FOLDERS", entry.name)
                                                    }
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Surface(shape = CircleShape, color = folderIconBg, modifier = Modifier.size(56.dp)) {
                                                            if (folderCustomCovers.isNotEmpty()) {
                                                                AsyncImage(
                                                                    model = folderCustomCovers.first(),
                                                                    contentDescription = null,
                                                                    contentScale = ContentScale.Crop,
                                                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                                                )
                                                            } else {
                                                                Box(contentAlignment = Alignment.Center) {
                                                                    Icon(Icons.Default.Folder, contentDescription = null, tint = folderIconTint, modifier = Modifier.size(24.dp))
                                                                }
                                                            }
                                                        }
                                                        if (isPlaying) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .size(14.dp)
                                                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                                    .border(2.dp, if (hasBlurBackgroundMini) Color.Transparent else MaterialTheme.colorScheme.surface, CircleShape)
                                                            )
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .padding(start = (entry.depth * 24).dp)
                                                    .clickable { selectedFolderItem = entry.name }
                                            ) {
                                                Text(entry.name, fontWeight = FontWeight.SemiBold, color = folderTitleColor)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "FAVORITES" -> {
                            val isCurrentListPlaying = playbackManager.activePlaylistId == -200L &&
                                playbackManager.activeCategory == "FAVORITES"
                            var favShuffle by remember(pageContextId) {
                                mutableStateOf(settingsManager.getPlaylistShuffle(pageContextId))
                            }
                            val favoriteAlbums = remember(albumsList, musicViewModel.favoriteAlbumKeys) {
                                albumsList.filter { musicViewModel.isFavoriteAlbum(it.artist, it.name) }
                            }
                            val favoriteAlbumArtists = remember(albumArtistsList, musicViewModel.favoriteAlbumArtistNames) {
                                albumArtistsList.filter { musicViewModel.isFavoriteAlbumArtist(it.name) }
                            }
                            com.demonlab.lune.ui.screens.FavoritesScreen(
                                songs = pageSortedSongs,
                                albums = favoriteAlbums,
                                albumArtists = favoriteAlbumArtists,
                                currentSongId = currentSong?.id,
                                isPlaying = isPlaying,
                                isCurrentListPlaying = isCurrentListPlaying,
                                isShuffleActive = favShuffle,
                                hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                isDarkTheme = isDarkThemeMini,
                                useCustomControlsColor = useCustomControlsColor,
                                controlsColorPalette = controlsColorPalette,
                                bottomPadding = bottomPadding,
                                onPlayClick = {
                                    if (isCurrentListPlaying) {
                                        if (isPlaying) playbackManager.pause() else playbackManager.resume()
                                        onIsPlayingChange(!isPlaying)
                                    } else if (pageSortedSongs.isNotEmpty()) {
                                        val songToPlay = if (favShuffle) pageSortedSongs.random() else pageSortedSongs[0]
                                        onCurrentSongChange(songToPlay)
                                        playbackManager.play(songToPlay, pageSortedSongs, pageContextId, category = "FAVORITES", shuffleMode = favShuffle)
                                        onIsPlayingChange(true)
                                    }
                                },
                                onShuffleClick = {
                                    favShuffle = !favShuffle
                                    settingsManager.setPlaylistShuffle(pageContextId, favShuffle)
                                },
                                onSongClick = { song ->
                                    if (playbackManager.currentSong?.id != song.id || playbackManager.activePlaylistId != pageContextId) {
                                        onCurrentSongChange(song)
                                        playbackManager.play(song, pageSortedSongs, pageContextId, category = "FAVORITES", shuffleMode = favShuffle)
                                        onIsPlayingChange(true)
                                    }
                                },
                                onSongOptions = { song ->
                                    optionsSong = song
                                    showOptionsSheet = true
                                },
                                onSongFavorite = { song ->
                                    playbackManager.toggleFavorite(song)?.let { updated ->
                                        musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                                    }
                                },
                                onAlbumClick = { album ->
                                    detailAlbumArtistName = null
                                    isAlbumView = true
                                    selectedAlbum = album
                                },
                                onArtistClick = { artist ->
                                    detailAlbumArtistName = artist.name
                                    isAlbumView = false
                                    selectedAlbum = artist
                                },
                                onAlbumFavorite = { album ->
                                    musicViewModel.toggleFavoriteAlbum(album.artist, album.name)
                                },
                                onArtistFavorite = { artist ->
                                    musicViewModel.toggleFavoriteAlbumArtist(artist.name)
                                }
                            )
                        }
                        "EMPTY" -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.MusicNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = if (hasPermission) stringResource(R.string.no_music_available) else stringResource(R.string.permission_required),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                        "LIST" -> {
                            val isCurrentListPlaying = playbackManager.activePlaylistId == pageContextId && playbackManager.activeCategory == folder
                            var localShuffleState by remember(pageContextId) { mutableStateOf(settingsManager.getPlaylistShuffle(pageContextId)) }
                            val isShuffleActive = if (folder == "ALL" || isCurrentListPlaying) playbackManager.isShuffle else localShuffleState
                            val hasHeader = folder == "ALL" || folder == "FAVORITES" || (!listOf("RESUME", "ALBUMS", "PLAYLISTS").contains(folder))
                            val isGridMode = folder == "ALL" && tracksViewStyle == 1
                            val pageMainGridState = remember(folder) { LazyGridState() }

                            Column(modifier = Modifier.fillMaxSize()) {
                                if (hasHeader) {
                                    AnimatedVisibility(
                                        visible = showSectionHeaders,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        HeaderSurface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            hasBlurBackground = hasBlurBackgroundMini
                                        ) {
                                            SongsListHeader(
                                                songs = pageSortedSongs,
                                                folderName = folder,
                                                isShuffleActive = isShuffleActive,
                                                isCurrentListPlaying = isCurrentListPlaying,
                                                isSortActive = activeSortOption != "ALPHABETICAL" || !activeIsSortAscending,
                                                hasBlurBackground = hasBlurBackgroundMini,
                                                isDarkTheme = isDarkThemeMini,
                                                useCustomControlsColor = useCustomControlsColor,
                                                controlsColorPalette = controlsColorPalette,
                                                onSortClick = { showSortSheet = true },
                                                onPlayClick = {
                                                    if (settingsManager.isHapticVibrationEnabled) {
                                                        vibrator.triggerLightVibration()
                                                    }
                                                    if (isCurrentListPlaying) {
                                                        if (isPlaying) playbackManager.pause() else playbackManager.resume()
                                                        onIsPlayingChange(!isPlaying)
                                                    } else if (pageSortedSongs.isNotEmpty()) {
                                                        val songToPlay = if (isShuffleActive) pageSortedSongs.random() else pageSortedSongs[0]
                                                        onCurrentSongChange(songToPlay)
                                                        playbackManager.play(songToPlay, pageSortedSongs, pageContextId, category = folder, shuffleMode = isShuffleActive)
                                                        onIsPlayingChange(true)
                                                    }
                                                },
                                                onShuffleClick = {
                                                    if (isCurrentListPlaying || folder == "ALL") {
                                                        playbackManager.toggleShuffle()
                                                        localShuffleState = playbackManager.isShuffle
                                                    } else {
                                                        localShuffleState = !localShuffleState
                                                        settingsManager.setPlaylistShuffle(pageContextId, localShuffleState)
                                                    }
                                                },
                                                isGridLayout = isGridMode,
                                                onToggleLayout = if (folder == "ALL") {
                                                    {
                                                        val newMode = if (isGridMode) 0 else 1
                                                        tracksViewStyle = newMode
                                                        settingsManager.tracksViewStyle = newMode
                                                    }
                                                } else null
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    if (isGridMode) {
                                        LazyVerticalGrid(
                                            state = pageMainGridState,
                                            columns = GridCells.Fixed(2),
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomPadding + 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            itemsIndexed(
                                                pageSortedSongs,
                                                key = { _, it -> it.id },
                                                contentType = { _, _ -> "song_grid_item" }
                                            ) { index, song ->
                                                SongGridItem(
                                                    song = song,
                                                    currentlyPlaying = playbackManager.currentSong?.id == song.id && playbackManager.activePlaylistId == pageContextId,
                                                    isPlaying = isPlaying,
                                                    hasBlurBackground = hasBlurBackgroundMini,
                                                    useCustomControlsColor = useCustomControlsColor,
                                                    controlsColorPalette = controlsColorPalette,
                                                    onClick = {
                                                        if (playbackManager.currentSong?.id != song.id || playbackManager.activePlaylistId != pageContextId) {
                                                            onCurrentSongChange(song)
                                                            playbackManager.play(song, pageSortedSongs, pageContextId, category = folder, shuffleMode = isShuffleActive)
                                                            onIsPlayingChange(true)
                                                        }
                                                    },
                                                    onOptionsClick = {
                                                        optionsSong = song
                                                        showOptionsSheet = true
                                                    },
                                                    onFavoriteClick = { s ->
                                                        playbackManager.toggleFavorite(s)?.let { updated ->
                                                            musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    } else {
                                        LazyColumn(
                                            state = pageMainListState,
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(bottom = bottomPadding)
                                        ) {
                                            itemsIndexed(
                                                pageSortedSongs,
                                                key = { _, it -> it.id },
                                                contentType = { _, _ -> "song_item" }
                                            ) { index, song ->
                                                val isFirst = index == 0
                                                val isLast = index == pageSortedSongs.lastIndex
                                                SongItem(
                                                    isFirst = isFirst,
                                                    isLast = isLast,
                                                    song = song,
                                                    currentlyPlaying = playbackManager.currentSong?.id == song.id,
                                                    isPlaying = isPlaying,
                                                    hasBlurBackground = hasBlurBackgroundMini,
                                                    useCustomControlsColor = useCustomControlsColor,
                                                    controlsColorPalette = controlsColorPalette,
                                                    onClick = {
                                                        if (playbackManager.currentSong?.id != song.id || playbackManager.activePlaylistId != pageContextId) {
                                                            onCurrentSongChange(song)
                                                            playbackManager.play(song, pageSortedSongs, pageContextId, category = folder, shuffleMode = isShuffleActive)
                                                            onIsPlayingChange(true)
                                                        }
                                                    },
                                                    onOptionsClick = {
                                                        optionsSong = song
                                                        showOptionsSheet = true
                                                    },
                                                    onFavoriteClick = { s ->
                                                        playbackManager.toggleFavorite(s)?.let { updated ->
                                                            musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    val targetIndex = remember(pageSortedSongs, playbackManager.currentSong, pageContextId, playbackManager.activePlaylistId) {
                                        val cs = playbackManager.currentSong
                                        if (cs != null && playbackManager.activePlaylistId == pageContextId) {
                                            pageSortedSongs.indexOfFirst { it.id == cs.id }
                                        } else -1
                                    }

                                    LaunchedEffect(scrollToCurrentTrigger.value) {
                                        if (targetIndex != -1 && scrollToCurrentTrigger.value > 0) {
                                            if (isGridMode) {
                                                pageMainGridState.fastSmoothScrollToItem(targetIndex)
                                            } else {
                                                pageMainListState.fastSmoothScrollToItem(targetIndex)
                                            }
                                            scrollToCurrentTrigger.value = 0
                                        }
                                    }

                                    if (!isGridMode) {
                                        FastScrollbar(
                                            listState = pageMainListState,
                                            items = pageSortedSongs,
                                            headerItemCount = 0,
                                            itemKeyOrLetter = { if (activeSortOption == "ALPHABETICAL") it.title else "" },
                                            hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                            useCustomControlsColor = useCustomControlsColor,
                                            controlsColorPalette = controlsColorPalette,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .padding(bottom = bottomPadding)
                                        )
                                    }

                                    val isScrollToTopVisible = if (isGridMode) {
                                        rememberScrollToTopVisibility(pageMainGridState, settingsManager.isScrollToTopEnabled)
                                    } else {
                                        rememberScrollToTopVisibility(pageMainListState, settingsManager.isScrollToTopEnabled)
                                    }

                                    ScrollToTopPill(
                                        visible = isScrollToTopVisible.value,
                                        onClick = {
                                            coroutineScope.launch {
                                                if (isGridMode) {
                                                    pageMainGridState.fastSmoothScrollToItem(0)
                                                } else {
                                                    pageMainListState.fastSmoothScrollToItem(0)
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = bottomPadding + 14.dp),
                                        hasBlurBackground = hasBlurBackgroundMini && currentSong != null,
                                        isDarkTheme = isDarkThemeMini,
                                        customActiveColor = listActiveControlsColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showFolderSheet) {
            val blurColors = rememberBlurSheetColors(currentSong)
            val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
            ModalBottomSheet(
                onDismissRequest = { onShowFolderSheetChange(false) },
                sheetState = sheetState,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = blurColors.containerColor,
                dragHandle = null,
                contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
            ) {
                AppBlurBackdrop(
                    hasBlurBackground = blurColors.hasBlur,
                    isDarkTheme = blurColors.isDark,
                    currentSong = currentSong,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            BottomSheetDefaults.DragHandle(
                                color = if (blurColors.hasBlur) Color.White.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FolderFilterContent(
                            allFolders = allFolders,
                            hiddenFolders = hiddenFolders,
                            selectedFolder = selectedFolder,
                            onSelectedFolderChange = onSelectedFolderChange
                        )
                    }
                }
            }
        }

        // Stats Detail Overlay
        AnimatedVisibility(
            visible = statsSection != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            var lastStatsSection by remember { mutableStateOf(statsSection) }
            if (statsSection != null) {
                lastStatsSection = statsSection
            }
            lastStatsSection?.let { section ->
                StatsDetailScreen(
                    section = section,
                    viewModel = musicViewModel,
                    allSongs = visibleSongs,
                    bottomPadding = bottomPadding,
                    onBack = { statsSection = null },
                    onSongClick = { song, listContext, queueId, category ->
                        onCurrentSongChange(song)
                        playbackManager.play(song, listContext, queueId, category = category, shuffleMode = playbackManager.isShuffle)
                        onIsPlayingChange(true)
                    },
                    onAlbumClick = { album ->
                        selectedAlbum = album
                        isAlbumView = true
                    },
                    onAlbumArtistClick = { albumArtistName ->
                        openAlbumArtistByName(albumArtistName)
                    },
                    onPlaylistClick = { playlist ->
                        selectedPlaylist = playlist
                    }
                )
            }
        }

        // com.demonlab.lune.data.Playlist Detail Overlay
        AnimatedVisibility(
            visible = selectedPlaylist != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            var lastPlaylist by remember { mutableStateOf(selectedPlaylist) }
            if (selectedPlaylist != null) {
                lastPlaylist = selectedPlaylist
            }
            
            val playlistSongs = remember(lastPlaylist, musicViewModel.allSongs, musicViewModel.playlistMappings) {
                lastPlaylist?.let {
                    musicViewModel.getSongsForPlaylistSync(it.id)
                } ?: emptyList()
            }
            
            lastPlaylist?.let { playListRender ->
                val currentRenderPlaylist = musicViewModel.playlists.find { it.id == playListRender.id } ?: playListRender
                PlaylistDetailView(
                    playlist = currentRenderPlaylist,
                    songs = playlistSongs,
                    sortOption = activeSortOption,
                    isSortAscending = activeIsSortAscending,
                    isCaseSensitive = activeIsCaseSensitive,
                    onBack = { selectedPlaylist = null },
                    onSongClick = { song, sortedList ->
                        playbackManager.play(song, sortedList, playListRender.id, playListRender.name, category = "PLAYLISTS")
                        onCurrentSongChange(song)
                        onIsPlayingChange(true)
                    },
                    onOptionsClick = { song ->
                        optionsSong = song
                        showOptionsSheet = true
                    },
                    onSortClick = { showSortSheet = true },
                    currentlyPlayingId = currentSong?.id,
                    bottomPadding = bottomPadding,
                    viewModel = musicViewModel,
                    onFavoriteClick = { song ->
                        playbackManager.toggleFavorite(song)?.let { updated ->
                            musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                        }
                    },
                    scrollToCurrentTrigger = scrollToCurrentTrigger,
                    hasBlurBackground = hasBlurBackgroundMini,
                    isDarkTheme = isDarkThemeMini,
                    useCustomControlsColor = useCustomControlsColor,
                    controlsColorPalette = controlsColorPalette
                )
            }
        }

        // Album Detail Overlay
        AnimatedVisibility(
            visible = selectedAlbum != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            var lastAlbum by remember { mutableStateOf(selectedAlbum) }
            if (selectedAlbum != null) {
                lastAlbum = selectedAlbum
            }
            
            lastAlbum?.let { albumRender ->
                // Keyed on the album id: two albums can share a title, and the
                // artist or genre pages reuse this overlay.
                val albumSongs = remember(albumRender.id, visibleSongs, selectedFolder, isAlbumView) {
                    when (selectedFolder) {
                        "GENRES" -> {
                            if (albumRender.name == "Desconocido") {
                                visibleSongs.filter {
                                    val g = it.genre?.trim()
                                    g.isNullOrEmpty() || g.equals("<unknown>", ignoreCase = true) || g.equals("unknown", ignoreCase = true)
                                }
                            } else {
                                visibleSongs.filter { it.genre?.trim().equals(albumRender.name.trim(), ignoreCase = true) }
                            }
                        }
                        "ARTISTS" -> visibleSongs.filter { song ->
                            val name = albumRender.name.trim()
                            song.artist.trim().equals(name, ignoreCase = true) ||
                                song.artist.split(",").any { it.trim().equals(name, ignoreCase = true) }
                        }
                        "ALBUM_ARTISTS" -> visibleSongs.filter { it.displayAlbumArtist.trim().equals(albumRender.name.trim(), ignoreCase = true) }
                        "ALBUMS" -> {
                            if (!isAlbumView && albumRender.artist.isEmpty()) {
                                visibleSongs.filter { it.artist.trim().equals(albumRender.name.trim(), ignoreCase = true) }
                            } else {
                                // Same identity as the grid, or a shared title pulls
                                // the other artist's tracks into this album.
                                val albumKey = Album.keyFor(albumRender.artist, albumRender.name)
                                visibleSongs.filter { Album.keyFor(it.displayAlbumArtist, it.album) == albumKey }
                            }
                        }
                        "STATS" -> {
                            // The stats album carries the album artist, so identity
                            // resolves like the grid rather than by track artist.
                            val albumKey = Album.keyFor(albumRender.artist, albumRender.name)
                            visibleSongs.filter { Album.keyFor(it.displayAlbumArtist, it.album) == albumKey }
                        }
                        else -> {
                            if (isAlbumView) {
                                val matches = visibleSongs.filter {
                                    it.album == albumRender.name && (albumRender.artist.isEmpty() || it.artist.trim().equals(albumRender.artist.trim(), ignoreCase = true))
                                }
                                if (matches.isNotEmpty()) matches else visibleSongs.filter { it.album == albumRender.name }
                            } else {
                                visibleSongs.filter { it.artist.trim().equals(albumRender.name.trim(), ignoreCase = true) }
                            }
                        }
                    }
                }
                val songsToDisplay = if (albumSongs.isNotEmpty()) albumSongs else albumRender.songs
                val currentCategory = when (selectedFolder) {
                    "GENRES" -> "GENRES"
                    "ARTISTS" -> "ARTISTS"
                    "ALBUM_ARTISTS" -> "ALBUM_ARTISTS"
                    else -> "ALBUMS"
                }
                AlbumDetailView(
                    album = albumRender,
                    songs = songsToDisplay,
                    sortOption = activeSortOption,
                    isSortAscending = activeIsSortAscending,
                    isCaseSensitive = activeIsCaseSensitive,
                    onBack = { selectedAlbum = null },
                    onSongClick = { song, sortedList ->
                        playbackManager.play(song, sortedList, albumRender.id, category = currentCategory)
                        onCurrentSongChange(song)
                        onIsPlayingChange(true)
                    },
                    onOptionsClick = { song ->
                        optionsSong = song
                        showOptionsSheet = true
                    },
                    onSortClick = { showSortSheet = true },
                    currentlyPlayingId = currentSong?.id,
                    bottomPadding = bottomPadding,
                    onFavoriteClick = { song ->
                        playbackManager.toggleFavorite(song)?.let { updated ->
                            musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                        }
                    },
                    isAlbumFavorite = when {
                        detailAlbumArtistName != null && detailAlbumArtistName == albumRender.name ->
                            musicViewModel.isFavoriteAlbumArtist(albumRender.name)
                        currentCategory == "ALBUM_ARTISTS" ->
                            musicViewModel.isFavoriteAlbumArtist(albumRender.name)
                        currentCategory == "ALBUMS" ->
                            musicViewModel.isFavoriteAlbum(albumRender.artist, albumRender.name)
                        else -> false
                    },
                    onAlbumFavoriteClick = when {
                        detailAlbumArtistName != null && detailAlbumArtistName == albumRender.name ->
                            ({ musicViewModel.toggleFavoriteAlbumArtist(albumRender.name) })
                        currentCategory == "ALBUM_ARTISTS" ->
                            ({ musicViewModel.toggleFavoriteAlbumArtist(albumRender.name) })
                        currentCategory == "ALBUMS" ->
                            ({ musicViewModel.toggleFavoriteAlbum(albumRender.artist, albumRender.name) })
                        else -> null
                    },
                    scrollToCurrentTrigger = scrollToCurrentTrigger,
                    hasBlurBackground = hasBlurBackgroundMini,
                    isDarkTheme = isDarkThemeMini,
                    useCustomControlsColor = useCustomControlsColor,
                    controlsColorPalette = controlsColorPalette,
                    isArtistView = currentCategory == "ARTISTS" ||
                        currentCategory == "ALBUM_ARTISTS" ||
                        (!isAlbumView && albumRender.artist.isEmpty() && selectedFolder != "GENRES"),
                    category = currentCategory
                )
            }
        }

        // com.demonlab.lune.data.Folder Detail Overlay
        AnimatedVisibility(
            visible = selectedFolderItem != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            var lastFolder by remember { mutableStateOf(selectedFolderItem) }
            if (selectedFolderItem != null) {
                lastFolder = selectedFolderItem
            }

            lastFolder?.let { folderName ->
                val folderSongs = remember(folderName, visibleSongs) {
                    visibleSongs.filter { it.folderName == folderName }
                }
                FolderDetailView(
                    folderName = folderName,
                    songs = folderSongs,
                    sortOption = activeSortOption,
                    isSortAscending = activeIsSortAscending,
                    isCaseSensitive = activeIsCaseSensitive,
                    onBack = { selectedFolderItem = null },
                    onSongClick = { song, sortedList ->
                        playbackManager.play(song, sortedList, folderName.hashCode().toLong(), category = "FOLDERS")
                        onCurrentSongChange(song)
                        onIsPlayingChange(true)
                    },
                    onOptionsClick = { song ->
                        optionsSong = song
                        showOptionsSheet = true
                    },
                    onSortClick = { showSortSheet = true },
                    currentlyPlayingId = currentSong?.id,
                    bottomPadding = bottomPadding,
                    onFavoriteClick = { song ->
                        playbackManager.toggleFavorite(song)?.let { updated ->
                            musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                        }
                    },
                    scrollToCurrentTrigger = scrollToCurrentTrigger,
                    hasBlurBackground = hasBlurBackgroundMini,
                    isDarkTheme = isDarkThemeMini,
                    useCustomControlsColor = useCustomControlsColor,
                    controlsColorPalette = controlsColorPalette
                )
            }
        }

        val miniPlayerShape = RoundedCornerShape(20.dp)

        // Mini Player

        // Bottom Controls (Unified Pill + Mini Player)
        val isMiniPlayerVisible = expansionProgress < 1f
        if (isMiniPlayerVisible) {
            val miniAlpha = (1f - (expansionProgress * 3.2f)).coerceIn(0f, 1f)
            // Dark keeps the chosen blue-grey; light follows the theme surface,
            // where a fixed tint would clash with the light chrome.
            val stripIsDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val stripColor = if (stripIsDark) {
                Color(0xFF1B2A36)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
            val stripEdgeColor = if (stripIsDark) {
                Color(0xFF74A6C2)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = miniAlpha
                    }
            ) {
            // One opaque strip behind the player and the bar, so the page
            // content stops at a visible line instead of showing through.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(stripColor)
            )
            HorizontalDivider(
                modifier = Modifier.align(Alignment.TopCenter),
                thickness = 1.dp,
                color = stripEdgeColor
            )
            AnimatedContent(
                targetState = currentSong != null,
                transitionSpec = {
                    (fadeIn(tween(250)) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { it / 2 }
                    ) + scaleIn(
                        initialScale = 0.9f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )) togetherWith (
                        fadeOut(tween(180)) + slideOutVertically(
                            animationSpec = tween(200),
                            targetOffsetY = { it / 2 }
                        ) + scaleOut(
                            targetScale = 0.9f,
                            animationSpec = tween(200)
                        )
                    ) using SizeTransform(clip = false) { _, _ ->
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                label = "bottomContainerTransition"
            ) { hasSong ->
                if (hasSong && currentSong != null) {
                    val song = currentSong
                    AnimatedContent(
                        targetState = settingsManager.isMiniPlayerMinimized,
                        transitionSpec = {
                            (fadeIn(tween(250)) + scaleIn(
                                initialScale = 0.88f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )) togetherWith (
                                fadeOut(tween(180)) + scaleOut(
                                    targetScale = 0.88f,
                                    animationSpec = tween(200)
                                )
                            ) using SizeTransform(clip = false) { _, _ ->
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = "miniPlayerMinimizedTransition"
                    ) { minimized ->
                        if (minimized) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = bottomInset + 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    UnifiedHeaderPill(
                                        selectedFolder = currentActiveFolder,
                                        folders = folders,
                                        onSelectedFolderChange = onSelectedFolderChange,
                                        showSectionMenuSheet = { showSectionMenuSheet = true },
                                        showSearchScreen = { showSearchScreen = true },
                                        playbackManager = playbackManager,
                                        song = song,
                                        hasBlurBackground = hasBlurBackgroundMini,
                                        isDarkTheme = isDarkThemeMini,
                                        useCustomControlsColor = useCustomControlsColor,
                                        controlsColorPalette = controlsColorPalette,
                                        showSearchText = false
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                MiniPlayerMinimized(
                                    song = song,
                                    coverShape = coverShape,
                                    coverScale = coverScale,
                                    coverSpin = coverSpin,
                                    coverVinylEffect = coverVinylEffect,
                                    hasBlurBackground = hasBlurBackgroundMini,
                                    isDarkTheme = isDarkThemeMini,
                                    isPlaying = isPlaying,
                                    onRestore = { settingsManager.isMiniPlayerMinimized = false },
                                    onExpandPlayer = { onIsPlayerExpandedChange(true) },
                                    onCoverPositioned = { bounds -> if (expansionProgress <= 0.05f) miniCoverBounds = bounds }
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = bottomInset + 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val isCurrentPlaybackListViewed = remember(
                                    selectedPlaylist,
                                    selectedAlbum,
                                    selectedFolderItem,
                                    currentActiveFolder,
                                    playbackManager.activeCategory,
                                    playbackManager.activePlaylistId,
                                    playbackManager.currentSong
                                ) {
                                    if (playbackManager.currentSong == null) return@remember false
                                    val activeCat = playbackManager.activeCategory
                                    val activeId = playbackManager.activePlaylistId

                                    when {
                                        selectedPlaylist != null -> {
                                            activeCat == "PLAYLISTS" && activeId == selectedPlaylist?.id
                                        }
                                        selectedAlbum != null -> {
                                            (activeCat == "ALBUMS" || activeCat == "ARTISTS" || activeCat == "GENRES") && activeId == selectedAlbum?.id
                                        }
                                        selectedFolderItem != null -> {
                                            activeCat == "FOLDERS" && activeId == selectedFolderItem?.hashCode()?.toLong()
                                        }
                                        else -> {
                                            when (currentActiveFolder) {
                                                "ALL" -> activeCat == "ALL" && activeId == -100L
                                                "FAVORITES" -> activeCat == "FAVORITES" && activeId == -200L
                                                "RESUME", "STATS", "MIXES", "ALBUMS", "ARTISTS", "GENRES", "FOLDERS", "PLAYLISTS" -> false
                                                else -> activeCat == currentActiveFolder && activeId == currentActiveFolder.hashCode().toLong()
                                            }
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    MiniPlayer(
                                        song = song,
                                        isPlaying = isPlaying,
                                        progressProvider = playbackProgress,
                                        showWaveform = playbackManager.isMiniPlayerVisualizerEnabled,
                                        currentOutputIcon = playbackManager.currentOutputIcon,
                                        coverShape = coverShape,
                                        coverScale = coverScale,
                                        coverSpin = coverSpin,
                                        coverVinylEffect = coverVinylEffect,
                                        controlsIconStyle = controlsIconStyle,
                                        isControlsFilled = isControlsFilled,
                                        useCustomControlsColor = useCustomControlsColor,
                                        controlsColorPalette = controlsColorPalette,
                                        shape = miniPlayerShape,
                                        hasBlurBackground = hasBlurBackgroundMini,
                                        isDarkTheme = isDarkThemeMini,
                                        onTogglePlay = { 
                                            if (settingsManager.isHapticVibrationEnabled) {
                                                vibrator.triggerLightVibration()
                                            }
                                            if (isPlaying) playbackManager.pause() else playbackManager.resume()
                                             onIsPlayingChange(!isPlaying)
                                        },
                                        onExpand = { onIsPlayerExpandedChange(true) },
                                        onPrevious = playPrevious,
                                        onNext = playNext,
                                        onSearchClick = { showSearchScreen = true },
                                        onScrollToCurrent = if (isCurrentPlaybackListViewed) { { scrollToCurrentTrigger.value++ } } else null,
                                        onMinimize = { settingsManager.isMiniPlayerMinimized = true },
                                        onCoverPositioned = { bounds -> if (expansionProgress <= 0.05f) miniCoverBounds = bounds }
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    UnifiedHeaderPill(
                                        selectedFolder = currentActiveFolder,
                                        folders = folders,
                                        onSelectedFolderChange = onSelectedFolderChange,
                                        showSectionMenuSheet = { showSectionMenuSheet = true },
                                        showSearchScreen = { showSearchScreen = true },
                                        playbackManager = playbackManager,
                                        song = song,
                                        hasBlurBackground = hasBlurBackgroundMini,
                                        isDarkTheme = isDarkThemeMini,
                                        useCustomControlsColor = useCustomControlsColor,
                                        controlsColorPalette = controlsColorPalette,
                                        showSearchText = true
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = bottomInset + 8.dp)
                    ) {
                        UnifiedHeaderPill(
                            selectedFolder = currentActiveFolder,
                            folders = folders,
                            onSelectedFolderChange = onSelectedFolderChange,
                            showSectionMenuSheet = { showSectionMenuSheet = true },
                            showSearchScreen = { showSearchScreen = true },
                            playbackManager = playbackManager,
                            song = null,
                            hasBlurBackground = hasBlurBackgroundMini,
                            isDarkTheme = isDarkThemeMini,
                            useCustomControlsColor = useCustomControlsColor,
                            controlsColorPalette = controlsColorPalette
                        )
                    }
                }
            }
        }
    }

        // Full Player
        val isFullPlayerVisible = isPlayerExpanded || expansionProgress > 0f
        if (isFullPlayerVisible && currentSong != null) {
            FullPlayer(
                song = currentSong,
                isPlaying = isPlaying,
                progressProvider = playbackProgress,
                onProgressChange = { newProgress -> 
                    onPlaybackProgressChange(newProgress)
                    playbackManager.seekTo(newProgress)
                },
                onTogglePlay = { 
                    if (settingsManager.isHapticVibrationEnabled) {
                        vibrator.triggerLightVibration()
                    }
                    if (isPlaying) playbackManager.pause() else playbackManager.resume()
                    onIsPlayingChange(!isPlaying)
                },
                onMinimize = { onIsPlayerExpandedChange(false) },
                onNext = playNext,
                onPrevious = playPrevious,
                onRefreshSongs = onRefreshSongs,
                onSyncFavorite = { songId, isFav -> musicViewModel.syncFavoriteStatusInMemory(songId, isFav) },
                showWaveform = playbackManager.isFullPlayerVisualizerEnabled,
                onToggleWaveform = {}, // Not used anymore as we have settings sheet
                coverShape = coverShape,
                coverScale = coverScale,
                coverSpin = coverSpin,
                coverVinylEffect = coverVinylEffect,
                controlsIconStyle = controlsIconStyle,
                isControlsFilled = isControlsFilled,
                useCustomControlsColor = useCustomControlsColor,
                controlsColorPalette = controlsColorPalette,
                onShowLyrics = {
                    val intent = Intent(context, LyricsActivity::class.java)
                    context.startActivity(intent)
                },
                onRequestAudioPermission = onRequestAudioPermission,
                onAlbumArtistClick = { albumArtistName ->
                    openAlbumArtistByName(albumArtistName)
                },
                onAlbumClick = { albumName, albumArtist ->
                    openAlbumByName(albumName, albumArtist)
                },
                expansionFraction = expansionProgress,
                miniCoverBounds = miniCoverBounds
            )
        }
    }

    if (isPlayerExpanded || expansionProgress > 0f) {
        BackHandler {
            onIsPlayerExpandedChange(false)
        }
    }

    val shouldStopOnClose = settingsManager.stopOnTaskRemoved
    BackHandler(enabled = !isPlayerExpanded && selectedAlbum == null && selectedPlaylist == null && selectedFolderItem == null && statsSection == null && !showSearchScreen && shouldStopOnClose) {
        val pm = PlaybackManager.getInstance(context)
        pm.pause()
        val intent = Intent(context, MusicService::class.java).apply {
            action = MusicService.ACTION_DISMISS
        }
        context.startService(intent)
        (context as? Activity)?.finishAffinity()
    }

    // Search Screen Overlay
    AnimatedVisibility(
        visible = showSearchScreen,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = Modifier.fillMaxSize()
    ) {
        SearchScreen(
            viewModel = musicViewModel,
            allFolders = visibleFolders,
            onDismiss = { showSearchScreen = false },
            onSongClick = { song, queue, category, parentId ->
                val useAllContext = parentId == -300L
                playbackManager.play(song, queue, playlistId = if (useAllContext) -100L else parentId, category = if (useAllContext) "ALL" else category)
                onCurrentSongChange(song)
                onIsPlayingChange(true)
                onSelectedFolderChange(if (useAllContext) "ALL" else category)
                showSearchScreen = false
            },
            onPlayAll = { matchedSongs, shuffleOn ->
                playbackManager.play(matchedSongs.first(), matchedSongs, playlistId = -300L, category = "ALL", shuffleMode = shuffleOn)
                onCurrentSongChange(matchedSongs.first())
                onIsPlayingChange(true)
                onSelectedFolderChange("RESUME")
                showSearchScreen = false
            },
            onNavigateToAlbum = { album ->
                selectedAlbum = album
                isAlbumView = album.artist.isNotEmpty()
                showSearchScreen = false
                onSelectedFolderChange("ALBUMS")
            },
            onNavigateToAlbumArtist = { albumArtistName ->
                showSearchScreen = false
                openAlbumArtistByName(albumArtistName)
            },
            onNavigateToTrackArtist = { artistName ->
                showSearchScreen = false
                openTrackArtistByName(artistName)
            },
            onNavigateToPlaylist = { playlist ->
                selectedPlaylist = playlist
                showSearchScreen = false
                onSelectedFolderChange("PLAYLISTS")
            },
            onNavigateToFolder = { folder ->
                onSelectedFolderChange("FOLDERS")
                selectedFolderItem = folder
                showSearchScreen = false
            },
            onOptionsClick = { song ->
                optionsSong = song
                showOptionsSheet = true
            },
            onFavoriteClick = { song ->
                playbackManager.toggleFavorite(song)?.let { updated ->
                    musicViewModel.syncFavoriteStatusInMemory(updated.id, updated.isFavorite)
                }
            },
            currentlyPlayingId = currentSong?.id,
            activeCategory = playbackManager.activeCategory,
            activePlaylistId = playbackManager.activePlaylistId
        )
    }
    if (showOptionsSheet && optionsSong != null) {
        val sheetSong = optionsSong!!
        SongOptionsBottomSheet(
            song = sheetSong,
            onDismiss = { showOptionsSheet = false },
            onInfoClick = { infoSong = optionsSong },
            onAddToPlaylistClick = { showMainAddToPlaylistDialog = true },
            onGoToAlbum = if (sheetSong.album.isBlank()) null else ({
                showOptionsSheet = false
                showSearchScreen = false
                openAlbumByName(sheetSong.album, sheetSong.displayAlbumArtist)
            }),
            onGoToAlbumArtist = if (sheetSong.displayAlbumArtist.isBlank()) null else ({
                showOptionsSheet = false
                showSearchScreen = false
                openAlbumArtistByName(sheetSong.displayAlbumArtist)
            }),
            onDeleteClick = {
                songToDelete = optionsSong
                showDeleteDialog = true
            },
            allSongs = visibleSongs
        )
    }

    if (infoSong != null) {
        SongInfoBottomSheet(
            song = infoSong!!,
            onDismiss = { infoSong = null }
        )
    }

    if (showSortSheet) {
        val sectionOptions = when {
            selectedPlaylist != null || selectedAlbum != null || selectedFolderItem != null -> null
            selectedFolder == "ALBUMS" -> listOf(
                "ALPHABETICAL" to R.string.sort_alphabetical,
                "ARTIST" to R.string.sort_artist,
                "RELEASE_YEAR" to R.string.sort_release_year,
                "TRACK_COUNT" to R.string.sort_track_count,
                "DATE_ADDED" to R.string.sort_date_added,
                "DURATION" to R.string.sort_duration
            )
            selectedFolder == "ARTISTS" -> listOf(
                "ALPHABETICAL" to R.string.sort_alphabetical,
                "TRACK_COUNT" to R.string.sort_track_count,
                "ALBUM_COUNT" to R.string.sort_album_count
            )
            selectedFolder == "ALBUM_ARTISTS" -> listOf(
                "ALPHABETICAL" to R.string.sort_alphabetical,
                "TRACK_COUNT" to R.string.sort_track_count,
                "ALBUM_COUNT" to R.string.sort_album_count
            )
            selectedFolder == "GENRES" -> listOf(
                "ALPHABETICAL" to R.string.sort_alphabetical,
                "TRACK_COUNT" to R.string.sort_track_count
            )
            selectedFolder == "PLAYLISTS" -> listOf(
                "ALPHABETICAL" to R.string.sort_alphabetical,
                "DATE_ADDED" to R.string.sort_date_added,
                "TRACK_COUNT" to R.string.sort_track_count
            )
            selectedFolder == "FOLDERS" -> listOf(
                "ALPHABETICAL" to R.string.sort_alphabetical,
                "TRACK_COUNT" to R.string.sort_track_count
            )
            else -> null
        }

        SortBottomSheet(
            sortOption = activeSortOption,
            isSortAscending = activeIsSortAscending,
            isCaseSensitive = activeIsCaseSensitive,
            allowCustomOrder = selectedPlaylist != null,
            availableOptions = sectionOptions,
            onSortSettingsChange = { option, ascending, caseSensitive ->
                activeSortOption = option
                activeIsSortAscending = ascending
                activeIsCaseSensitive = caseSensitive
                settingsManager.setSortOption(currentSortKey, option)
                settingsManager.setIsSortAscending(currentSortKey, ascending)
                settingsManager.setIsCaseSensitiveSort(currentSortKey, caseSensitive)
                if (playbackManager.activePlaylistId == activeContextId) {
                    playbackManager.setSortSettings(option, ascending, caseSensitive)
                }
            },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showDeleteDialog && songToDelete != null) {
        val blurColors = rememberBlurSheetColors()
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = blurColors.containerColor,
            shape = RoundedCornerShape(28.dp),
            title = { 
                Text(
                    stringResource(R.string.delete_song),
                    fontWeight = FontWeight.Bold,
                    color = blurColors.textColor
                ) 
            },
            text = { 
                Text(
                    stringResource(R.string.delete_song_warning),
                    color = blurColors.textSecondaryColor
                ) 
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val song = songToDelete!!
                        showDeleteDialog = false
                        
                        // Fix: If current song is deleted, skip to next (respect pause state)
                        if (currentSong?.id == song.id) {
                            playbackManager.playNextFromService(startPlayback = isPlaying)
                        }
                        
                        musicViewModel.prepareDeleteSong(song)
                        coroutineScope.launch {
                            val totalTime = 8000L
                            val startTime = System.currentTimeMillis()
                            
                            val timerJob = launch {
                                while (System.currentTimeMillis() - startTime < totalTime) {
                                    val elapsed = System.currentTimeMillis() - startTime
                                    undoProgress = 1f - (elapsed.toFloat() / totalTime)
                                    undoSecondsRemaining = ((totalTime - elapsed) / 1000).toInt() + 1
                                    kotlinx.coroutines.delay(50)
                                }
                                undoProgress = 0f
                                undoSecondsRemaining = 0
                            }
                            
                            val result = snackbarHostState.showSnackbar(
                                message = context.getString(R.string.song_deleted),
                                actionLabel = context.getString(R.string.restore_music),
                                duration = SnackbarDuration.Indefinite
                            )
                            
                            timerJob.cancel()
                            
                            if (result == SnackbarResult.ActionPerformed) {
                                musicViewModel.undoDeleteSong(song)
                            } else {
                                musicViewModel.deleteSongPermanently(song.id, song.path, song.uri)
                            }
                        }
                        
                        // Auto-dismiss indefinite snackbar after 8s
                        coroutineScope.launch {
                             kotlinx.coroutines.delay(8000)
                             snackbarHostState.currentSnackbarData?.dismiss()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.bounceClick()
                ) {
                    Text(stringResource(R.string.delete), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }, modifier = Modifier.bounceClick()) {
                    Text(stringResource(R.string.cancel), color = blurColors.textSecondaryColor)
                }
            }
        )
    }

    if (showMainAddToPlaylistDialog && optionsSong != null) {
        AddToPlaylistDialog(
            song = optionsSong!!,
            viewModel = musicViewModel,
            playbackManager = playbackManager,
            onDismiss = { showMainAddToPlaylistDialog = false }
        )
    }

    if (showSectionMenuSheet) {
        val blurColors = rememberBlurSheetColors(currentSong)
        ModalBottomSheet(
            onDismissRequest = { showSectionMenuSheet = false },
            containerColor = blurColors.containerColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {
            AppBlurBackdrop(
                hasBlurBackground = blurColors.hasBlur,
                isDarkTheme = blurColors.isDark,
                currentSong = currentSong,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        BottomSheetDefaults.DragHandle(
                            color = if (blurColors.hasBlur) Color.White.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = stringResource(R.string.sections_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = blurColors.textColor,
                        modifier = Modifier.padding(start = 8.dp, bottom = 16.dp)
                    )

                    folders.forEach { folder ->
                        val isSelected = selectedFolder == folder
                        val isDefaultSection = defaultSectionTab == folder
                        val label = SectionUi.labelRes(folder)?.let { stringResource(it) } ?: folder

                        Surface(
                            onClick = {
                                onSelectedFolderChange(folder)
                                showSectionMenuSheet = false
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) (if (blurColors.hasBlur) blurColors.primaryTint.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primaryContainer) else blurColors.itemContainerColor,
                            border = if (isSelected) BorderStroke(1.dp, blurColors.primaryTint.copy(alpha = 0.5f)) else blurColors.itemBorderColor?.let { BorderStroke(1.dp, it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .bounceClick()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) blurColors.primaryTint else (if (blurColors.hasBlur) blurColors.textColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceContainerHigh),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val iconTint = if (isSelected) (if (blurColors.hasBlur && blurColors.isDark) Color.Black else MaterialTheme.colorScheme.onPrimary) else blurColors.textSecondaryColor
                                        Icon(SectionUi.icon(folder), contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) (if (blurColors.hasBlur) blurColors.textColor else MaterialTheme.colorScheme.onPrimaryContainer) else blurColors.textColor,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (settingsManager.isHapticVibrationEnabled) {
                                            vibrator.triggerLightVibration()
                                        }
                                        if (isDefaultSection) {
                                            onDefaultSectionTabChange("")
                                        } else {
                                            onDefaultSectionTabChange(folder)
                                            onSelectedFolderChange(folder)
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDefaultSection) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (isDefaultSection) "Restaurar estado predeterminado" else "Definir como sección favorita al abrir",
                                        tint = if (isDefaultSection) blurColors.primaryTint else (if (blurColors.hasBlur) Color.White.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = blurColors.primaryTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun UnifiedHeaderPill(
    selectedFolder: String,
    folders: List<String>,
    onSelectedFolderChange: (String) -> Unit,
    showSectionMenuSheet: () -> Unit,
    showSearchScreen: () -> Unit,
    playbackManager: PlaybackManager,
    song: Song? = null,
    hasBlurBackground: Boolean = false,
    isDarkTheme: Boolean = false,
    useCustomControlsColor: Boolean = false,
    controlsColorPalette: Int = 0,
    showSearchText: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activePrimary = getControlsPrimaryColor(useCustomControlsColor, controlsColorPalette)
    // A light custom colour cannot carry white text; keep it as a tint instead.
    val activePrimaryIsLight = activePrimary.luminance() > 0.5f
    val surfaceColor = MaterialTheme.colorScheme.surface
    val luma = surfaceColor.red * 0.299f + surfaceColor.green * 0.587f + surfaceColor.blue * 0.114f
    val isDark = if (hasBlurBackground) isDarkTheme else luma < 0.5f

    val outerPillColor = if (hasBlurBackground) {
        MaterialTheme.colorScheme.surface
    } else if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }

    val selectedBg = if (useCustomControlsColor) {
        if (activePrimaryIsLight) activePrimary.copy(alpha = 0.22f) else activePrimary
    } else if (hasBlurBackground) {
        if (isDark) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.35f)
    } else if (isDark) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.primary
    }

    val onSelected = when {
        useCustomControlsColor && activePrimaryIsLight -> activePrimary
        useCustomControlsColor -> Color.White
        hasBlurBackground -> Color.White
        isDark -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onPrimary
    }

    val searchTextColor = if (hasBlurBackground) {
        Color.White.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val searchIconBg = if (useCustomControlsColor) {
        activePrimary.copy(alpha = 0.25f)
    } else if (hasBlurBackground) {
        Color.White.copy(alpha = 0.2f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    }

    val searchIconTint = if (useCustomControlsColor) {
        activePrimary
    } else if (hasBlurBackground) {
        Color.White
    } else {
        MaterialTheme.colorScheme.primary
    }

    val entranceNudge = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entranceNudge.animateTo(
            targetValue = 28f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
        )
        entranceNudge.animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f)
        )
    }

    val sectionPillScale = remember { Animatable(1f) }
    LaunchedEffect(selectedFolder) {
        sectionPillScale.snapTo(0.88f)
        sectionPillScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 350f)
        )
    }

    Surface(
        shape = RoundedCornerShape(35.dp),
        color = outerPillColor,
        tonalElevation = if (hasBlurBackground) 0.dp else 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasBlurBackground) {
                if (song != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(80.dp)
                            .alpha(if (isDark) 0.2f else 0.35f)
                    ) {
                        val pillBlurRequest = remember(song.id, song.coverUrl) {
                            ImageRequest.Builder(context)
                                .data(song.coverUrl ?: song.uri)
                                .size(200)
                                .crossfade(true)
                                .build()
                        }
                        AsyncImage(
                            model = pillBlurRequest,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (!isDark) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.28f))
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.06f))
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT SIDE: Active Section Pill
                val activeLabel = SectionUi.labelRes(selectedFolder)?.let { stringResource(it) } ?: selectedFolder

                val isCurrentContext = playbackManager.activeCategory == selectedFolder && playbackManager.currentSong != null && playbackManager.activePlaylistId != -300L

                Surface(
                    onClick = { showSectionMenuSheet() },
                    shape = RoundedCornerShape(35.dp),
                    color = selectedBg,
                    modifier = Modifier
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = entranceNudge.value
                            scaleX = sectionPillScale.value
                            scaleY = sectionPillScale.value
                        }
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(SectionUi.icon(selectedFolder), contentDescription = activeLabel, tint = onSelected, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        AnimatedContent(
                            targetState = activeLabel,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(200)) + slideInHorizontally { it / 2 } togetherWith
                                    fadeOut(animationSpec = tween(150)) + slideOutHorizontally { -it / 2 }
                            },
                            label = "section_label"
                        ) { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = onSelected
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = onSelected.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                        if (isCurrentContext) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(onSelected, CircleShape)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // RIGHT SIDE: Search Bar (Text + Icon)
                Row(
                    modifier = Modifier
                        .bounceClick()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { showSearchScreen() }
                        .padding(
                            start = if (showSearchText) 12.dp else 6.dp,
                            end = if (showSearchText) 10.dp else 6.dp,
                            top = 6.dp,
                            bottom = 6.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedVisibility(
                        visible = showSearchText,
                        enter = fadeIn(tween(200)) + expandHorizontally(),
                        exit = fadeOut(tween(150)) + shrinkHorizontally()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.search),
                                color = searchTextColor,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = searchIconBg,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.search),
                                tint = searchIconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}



