package com.demonlab.lune.ui.viewmodels

import android.app.Application
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.demonlab.lune.data.FavoriteAlbum
import com.demonlab.lune.data.FavoriteAlbumArtist
import com.demonlab.lune.data.FileTagCache
import com.demonlab.lune.data.MusicDatabase
import com.demonlab.lune.data.PlaylistSong
import com.demonlab.lune.tools.LibrarySync
import com.demonlab.lune.tools.MusicProvider
import com.demonlab.lune.tools.ScanNotifier
import com.demonlab.lune.tools.PendingTag
import com.demonlab.lune.tools.Song
import com.demonlab.lune.tools.SettingsManager
import com.demonlab.lune.tools.MetadataManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        // A resume within this window reuses the library already in memory.
        private const val SYNC_THROTTLE_MS = 3 * 60 * 1000L
    }

    private val musicProvider = MusicProvider(application)
    private val metadataManager = MetadataManager(application)
    private val settingsManager = SettingsManager.getInstance(application)
    private val database = MusicDatabase.getDatabase(application)

    var allSongs by mutableStateOf<List<Song>>(emptyList())
        private set

    val visuallyDeletedIds = androidx.compose.runtime.mutableStateListOf<Long>()

    /**
     * Stable across recompositions while [allSongs] and the visual-delete set do
     * not change; deriving it on every read made every caller re-filter 10k songs.
     */
    val filteredSongs: List<Song> by derivedStateOf {
        if (visuallyDeletedIds.isEmpty()) {
            allSongs
        } else {
            allSongs.filter { it.id !in visuallyDeletedIds }
        }
    }

    var randomResumeArtistNames by mutableStateOf<List<String>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    /** Files read out of the tag pass total; the chip only shows while total is set. */
    var tagScanProcessed by mutableStateOf(0)
        private set
    var tagScanTotal by mutableStateOf(0)
        private set

    /** Set when a full tag pass completes, so the screen can say the library is ready. */
    var libraryReadyCount by mutableStateOf<Int?>(null)
        private set

    /** Set when a manual rescan found nothing to read. */
    var libraryUpToDate by mutableStateOf(false)
        private set

    fun consumeLibraryReady() {
        libraryReadyCount = null
    }

    fun consumeLibraryUpToDate() {
        libraryUpToDate = false
    }

    private var manualRescan = false

    private var scanNotificationShown = false
    private var syncJob: Job? = null
    private var enrichmentJob: Job? = null
    private var lastSyncAt = 0L
    private var seenRevision = settingsManager.libraryRevision

    fun updateRandomResumeArtists(songs: List<Song>, force: Boolean = false) {
        if (force || randomResumeArtistNames.isEmpty()) {
            val validArtists = songs
                .filter { it.artist.isNotBlank() && !it.artist.equals("<unknown>", ignoreCase = true) && !it.artist.equals("unknown", ignoreCase = true) }
                .groupBy { it.artist.trim() }
                .filter { (_, artistSongs) ->
                    val distinctAlbums = artistSongs
                        .filter { it.album.isNotBlank() && !it.album.equals("<unknown>", ignoreCase = true) && !it.album.equals("unknown", ignoreCase = true) }
                        .map { it.album.trim().lowercase(java.util.Locale.getDefault()) }
                        .distinct()
                    distinctAlbums.size > 3
                }
                .keys
                .toList()
            if (validArtists.isNotEmpty()) {
                randomResumeArtistNames = validArtists.shuffled().take(3)
            } else {
                randomResumeArtistNames = emptyList()
            }
        }
    }

    fun loadSongs(forceSync: Boolean = false) {
        viewModelScope.launch {
            val scopeChanged = settingsManager.isLibraryScopePending
            if (scopeChanged) {
                allSongs = emptyList()
                syncJob?.cancel()
                enrichmentJob?.cancel()
            }
            if (allSongs.isEmpty() && !scopeChanged) {
                val cached = withContext(Dispatchers.IO) {
                    musicProvider.getCachedSongs()
                }
                if (cached.isNotEmpty()) {
                    allSongs = cached
                    withContext(Dispatchers.Default) { updateRandomResumeArtists(cached) }
                } else {
                    isLoading = true
                }
            }

            val rescanRan = settingsManager.libraryRevision != seenRevision
            val stale = System.currentTimeMillis() - lastSyncAt > SYNC_THROTTLE_MS
            if (forceSync || scopeChanged || rescanRan || allSongs.isEmpty() || stale) {
                requestSync(scanForMissing = forceSync || scopeChanged)
            } else {
                isLoading = false
            }
        }
    }

    fun refreshLibrary() {
        // A rejected request must not leave the flag set: the next unrelated
        // sync would consume it and report an up to date library.
        if (syncJob?.isActive == true) return
        manualRescan = true
        requestSync(scanForMissing = true)
    }

    private fun requestSync(scanForMissing: Boolean) {
        if (syncJob?.isActive == true) return
        syncJob = viewModelScope.launch {
            isLoading = allSongs.isEmpty() || scanForMissing
            try {
                val sync = withContext(Dispatchers.IO) {
                    musicProvider.syncLibrary(scanForMissing)
                }
                applySync(sync)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
                manualRescan = false
            }
        }
    }

    private suspend fun applySync(sync: LibrarySync, syncOnly: Boolean = false) {
        if (manualRescan) {
            manualRescan = false
            if (sync.pendingTags.isEmpty()) libraryUpToDate = true
        }
        if (sync.songs.isEmpty()) {
            // If sync returned empty but we already had songs, don't clear the list.
            // This prevents the "no songs" bug when permissions or MediaStore fail temporarily.
            if (allSongs.isEmpty()) {
                allSongs = emptyList()
            }
            // An empty selected folder is an answer, not a scan still pending, or
            // every resume would rescan it again.
            settingsManager.isLibraryScopePending = false
            seenRevision = settingsManager.libraryRevision
            return
        }

        val changed = withContext(Dispatchers.Default) { sync.songs != allSongs }
        if (changed) {
            allSongs = sync.songs
        }
        withContext(Dispatchers.Default) { updateRandomResumeArtists(sync.songs) }
        lastSyncAt = System.currentTimeMillis()
        seenRevision = settingsManager.libraryRevision
        settingsManager.isLibraryScopePending = false

        if (!syncOnly) startTagEnrichment(sync.pendingTags)
    }

    private fun startTagEnrichment(pending: List<PendingTag>) {
        if (pending.isEmpty()) return
        // A pass already reads what is pending. Restarting it here would throw
        // away the current batch and re-read rows that are already stamped.
        if (enrichmentJob?.isActive == true) return
        enrichmentJob = viewModelScope.launch {
            val unread = musicProvider.pendingToRead(pending)
            // Every row answers its file, so there is no pass to show.
            if (unread.isEmpty()) return@launch
            tagScanProcessed = 0
            tagScanTotal = unread.size
            scanNotificationShown = false
            val app = getApplication<Application>()
            try {
                var wrote = false
                musicProvider.enrichTags(unread) { batch, attempted ->
                    applyTagBatch(batch)
                    tagScanProcessed = (tagScanProcessed + attempted).coerceAtMost(tagScanTotal)
                    // Only a pass that stored something earns a notification.
                    if (batch.isNotEmpty()) {
                        wrote = true
                        scanNotificationShown = true
                        ScanNotifier.update(app, tagScanProcessed, tagScanTotal)
                    }
                }
                // One more pass so tag-derived titles, artists and genres land too.
                val sync = withContext(Dispatchers.IO) { musicProvider.syncLibrary(false) }
                applySync(sync, syncOnly = true)
                if (wrote) libraryReadyCount = allSongs.size
                if (scanNotificationShown) {
                    ScanNotifier.finish(app, allSongs.size)
                    scanNotificationShown = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                if (scanNotificationShown) {
                    ScanNotifier.cancel(app)
                    scanNotificationShown = false
                }
                tagScanProcessed = 0
                tagScanTotal = 0
            }
        }
    }

    private fun applyTagBatch(batch: List<FileTagCache>) {
        if (batch.isEmpty()) return
        val byPath = batch.associateBy { it.path }
        var changed = false
        val updated = allSongs.map { song ->
            val tag = byPath[song.path] ?: return@map song
            val albumArtist = if (song.albumArtist.isBlank()) tag.albumArtist ?: "" else song.albumArtist
            val sampleRate = tag.sampleRate ?: song.sampleRate
            val bitDepth = tag.bitDepth ?: song.bitDepth
            val bitrate = tag.bitrate ?: song.bitrate
            val year = song.year ?: tag.year
            val totalTracks = tag.totalTracks ?: song.totalTracks
            val isHiRes = song.isHiRes || looksHiRes(sampleRate, bitDepth, song.format)

            if (albumArtist == song.albumArtist && sampleRate == song.sampleRate &&
                bitDepth == song.bitDepth && bitrate == song.bitrate && year == song.year &&
                totalTracks == song.totalTracks && isHiRes == song.isHiRes
            ) {
                song
            } else {
                changed = true
                song.copy(
                    albumArtist = albumArtist,
                    sampleRate = sampleRate,
                    bitDepth = bitDepth,
                    bitrate = bitrate,
                    year = year,
                    totalTracks = totalTracks,
                    isHiRes = isHiRes
                )
            }
        }
        if (changed) {
            allSongs = updated
        }
    }

    private fun looksHiRes(sampleRate: Int?, bitDepth: Int?, format: String): Boolean {
        if (format == "DSD") return true
        val sr = sampleRate ?: 0
        val bd = bitDepth ?: 0
        return (sr >= 48000 && bd >= 24) || sr >= 88200
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            val success = metadataManager.updateFavoriteStatus(song.id, !song.isFavorite)
            if (success) {
                allSongs = allSongs.map {
                    if (it.id == song.id) it.copy(isFavorite = !song.isFavorite) else it
                }
            }
        }
    }

    fun syncFavoriteStatusInMemory(songId: Long, isFavorite: Boolean) {
        allSongs = allSongs.map {
            if (it.id == songId) it.copy(isFavorite = isFavorite) else it
        }
    }

    // ALBUM AND ALBUM ARTIST FAVORITES
    var favoriteAlbumKeys by mutableStateOf<Set<String>>(emptySet())
        private set
    var favoriteAlbumArtistNames by mutableStateOf<Set<String>>(emptySet())
        private set

    fun isFavoriteAlbum(albumArtist: String, albumTitle: String): Boolean =
        com.demonlab.lune.ui.data.Album.keyFor(albumArtist, albumTitle) in favoriteAlbumKeys

    fun isFavoriteAlbumArtist(name: String): Boolean = name.trim() in favoriteAlbumArtistNames

    private fun loadFavorites() {
        viewModelScope.launch {
            val albums = withContext(Dispatchers.IO) { database.favoriteDao().getAlbums() }
            val artists = withContext(Dispatchers.IO) { database.favoriteDao().getAlbumArtists() }
            favoriteAlbumKeys = albums
                .map { com.demonlab.lune.ui.data.Album.keyFor(it.albumArtist, it.albumTitle) }
                .toSet()
            favoriteAlbumArtistNames = artists.map { it.name.trim() }.toSet()
        }
    }

    fun toggleFavoriteAlbum(albumArtist: String, albumTitle: String) {
        val artist = albumArtist.trim()
        val title = albumTitle.trim()
        val key = com.demonlab.lune.ui.data.Album.keyFor(artist, title)
        val adding = key !in favoriteAlbumKeys
        favoriteAlbumKeys = if (adding) favoriteAlbumKeys + key else favoriteAlbumKeys - key
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val dao = database.favoriteDao()
                if (adding) dao.addAlbum(FavoriteAlbum(artist, title))
                else dao.removeAlbum(FavoriteAlbum(artist, title))
            }
        }
    }

    fun toggleFavoriteAlbumArtist(name: String) {
        val key = name.trim()
        if (key.isEmpty()) return
        val adding = key !in favoriteAlbumArtistNames
        favoriteAlbumArtistNames = if (adding) favoriteAlbumArtistNames + key
            else favoriteAlbumArtistNames - key
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val dao = database.favoriteDao()
                if (adding) dao.addAlbumArtist(FavoriteAlbumArtist(key))
                else dao.removeAlbumArtist(FavoriteAlbumArtist(key))
            }
        }
    }

    // PLAYLISTS
    var playlists by mutableStateOf<List<com.demonlab.lune.data.Playlist>>(emptyList())
        private set

    var playlistMappings by mutableStateOf<List<com.demonlab.lune.data.PlaylistSong>>(emptyList())
        private set

    var topSongStats by mutableStateOf<List<com.demonlab.lune.data.PlaybackStats>>(emptyList())
        private set
    var topArtistStats by mutableStateOf<List<com.demonlab.lune.data.PlaybackStats>>(emptyList())
        private set
    var topGenreStats by mutableStateOf<List<com.demonlab.lune.data.PlaybackStats>>(emptyList())
        private set

    // Unbounded counters for the Stats tab; the top lists above stay for Home.
    var allSongStats by mutableStateOf<List<com.demonlab.lune.data.PlaybackStats>>(emptyList())
        private set
    var allAlbumStats by mutableStateOf<List<com.demonlab.lune.data.PlaybackStats>>(emptyList())
        private set
    var allPlaylistStats by mutableStateOf<List<com.demonlab.lune.data.PlaybackStats>>(emptyList())
        private set

    fun loadPlaylists() {
        viewModelScope.launch {
            val (newPlaylists, newMappings) = withContext(Dispatchers.IO) {
                val db = com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication())
                Pair(db.playlistDao().getAllPlaylists(), db.playlistDao().getAllPlaylistMappings())
            }
            playlists = newPlaylists
            playlistMappings = newMappings
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().insertPlaylist(
                    com.demonlab.lune.data.Playlist(name = name)
                )
            }
            loadPlaylists()
            notifyPlaylistsChanged()
        }
    }

    private fun notifyPlaylistsChanged() {
        com.demonlab.lune.tools.PlaylistBackupManager(getApplication()).triggerAutoSync()
    }

    private suspend fun awaitLoadPlaylists() {
        val (newPlaylists, newMappings) = withContext(Dispatchers.IO) {
            val db = com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication())
            Pair(db.playlistDao().getAllPlaylists(), db.playlistDao().getAllPlaylistMappings())
        }
        playlists = newPlaylists
        playlistMappings = newMappings
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = MusicDatabase.getDatabase(getApplication())
                val maxPos = db.playlistDao().getMaxPosition(playlistId) ?: 0
                db.playlistDao().addSongToPlaylist(
                    PlaylistSong(playlistId, songId, position = maxPos + 1)
                )
            }
            awaitLoadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = MusicDatabase.getDatabase(getApplication())
                val maxPos = db.playlistDao().getMaxPosition(playlistId) ?: 0
                val playlistSongs = songIds.mapIndexed { index, id ->
                    PlaylistSong(playlistId, id, position = maxPos + 1 + index)
                }
                db.playlistDao().addSongsToPlaylist(playlistSongs)
            }
            awaitLoadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun reorderPlaylist(playlistId: Long, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = MusicDatabase.getDatabase(getApplication())
                val dao = db.playlistDao()
                val mappings = dao.getPlaylistSongs(playlistId).toMutableList()
                if (fromIndex in mappings.indices && toIndex in mappings.indices) {
                    val moved = mappings.removeAt(fromIndex)
                    mappings.add(toIndex, moved)
                    val updatedMappings = mappings.mapIndexed { index, mapping ->
                        mapping.copy(position = index)
                    }
                    dao.updatePlaylistSongs(updatedMappings)
                }
            }
            awaitLoadPlaylists()
            notifyPlaylistsChanged()
        }
    }

    fun savePlaylistOrder(playlistId: Long, orderedSongIds: List<Long>) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = MusicDatabase.getDatabase(getApplication())
                val dao = db.playlistDao()
                val mappings = dao.getPlaylistSongs(playlistId)
                val mappingBySongId = mappings.associateBy { it.songId }
                val updatedMappings = orderedSongIds.mapIndexedNotNull { index, songId ->
                    mappingBySongId[songId]?.copy(position = index)
                }
                if (updatedMappings.isNotEmpty()) {
                    dao.updatePlaylistSongs(updatedMappings)
                }
            }
            awaitLoadPlaylists()
            notifyPlaylistsChanged()
        }
    }

    fun removeSongsFromPlaylist(playlistId: Long, songIds: List<Long>, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication())
                db.playlistDao().removeSongsFromPlaylist(playlistId, songIds)
            }
            awaitLoadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().removeSongFromPlaylist(playlistId, songId)
            }
            awaitLoadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun getPlaylistsContainingSong(songId: Long, callback: (List<Long>) -> Unit) {
        viewModelScope.launch {
            // This is a bit inefficient but works for now: check all playlists
            val all = withContext(Dispatchers.IO) {
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().getAllPlaylists()
            }
            val matches = mutableListOf<Long>()
            for (p in all) {
                val sIds = withContext(Dispatchers.IO) {
                    com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().getSongIdsForPlaylist(p.id)
                }
                if (sIds.contains(songId)) {
                    matches.add(p.id)
                }
            }
            callback(matches)
        }
    }

    fun getSongsForPlaylist(playlistId: Long, callback: (List<Song>) -> Unit) {
        viewModelScope.launch {
            val ids = withContext(Dispatchers.IO) {
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().getSongIdsForPlaylist(playlistId)
            }
            val songMap = allSongs.associateBy { it.id }
            callback(ids.mapNotNull { songMap[it] })
        }
    }

    fun getSongsForPlaylistSync(playlistId: Long): List<Song> {
        val songIds = playlistMappings.filter { it.playlistId == playlistId }
            .sortedWith(compareBy({ it.position }, { it.addedAt }))
            .map { it.songId }
        val songMap = allSongs.associateBy { it.id }
        return songIds.mapNotNull { songMap[it] }
    }

    fun deletePlaylist(playlist: com.demonlab.lune.data.Playlist, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                com.demonlab.lune.tools.PlaylistCoverManager.deleteCoversForPlaylist(getApplication(), playlist.id)
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().deletePlaylist(playlist)
            }
            loadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun updatePlaylist(
        playlistId: Long,
        newName: String,
        customCovers: List<String>?,
        onComplete: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication())
                val playlist = db.playlistDao().getAllPlaylists().find { it.id == playlistId }
                if (playlist != null) {
                    val finalCovers = if (customCovers != null) {
                        com.demonlab.lune.tools.PlaylistCoverManager.saveCovers(getApplication(), playlistId, customCovers)
                    } else {
                        emptyList()
                    }
                    val coversFormatted = com.demonlab.lune.tools.PlaylistCoverManager.formatCovers(finalCovers)
                    db.playlistDao().updatePlaylist(playlist.copy(name = newName, customCovers = coversFormatted))
                }
            }
            loadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val db = com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication())
                val playlist = db.playlistDao().getAllPlaylists().find { it.id == playlistId }
                if (playlist != null) {
                    db.playlistDao().updatePlaylist(playlist.copy(name = newName))
                }
            }
            loadPlaylists()
            notifyPlaylistsChanged()
            onComplete?.invoke()
        }
    }

    fun getPlaylistPreviewCovers(playlistId: Long, callback: (List<String?>) -> Unit) {
        viewModelScope.launch {
            val pl = playlists.find { it.id == playlistId }
            val custom = com.demonlab.lune.tools.PlaylistCoverManager.parseCovers(pl?.customCovers)
            if (custom.isNotEmpty()) {
                callback(custom.take(4))
                return@launch
            }
            val ids = withContext(Dispatchers.IO) {
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().getSongIdsForPlaylist(playlistId)
            }
            val covers = allSongs.filter { it.id in ids.take(4) }.map { it.coverUrl ?: it.albumArtUri?.toString() }
            callback(covers)
        }
    }

    fun getPlaylistInfo(playlistId: Long, callback: (Int, Long) -> Unit) {
        viewModelScope.launch {
            val ids = withContext(Dispatchers.IO) {
                com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication()).playlistDao().getSongIdsForPlaylist(playlistId)
            }
            val playlistSongs = allSongs.filter { it.id in ids }
            val count = playlistSongs.size
            val totalDuration = playlistSongs.sumOf { it.duration }
            callback(count, totalDuration)
        }
    }

    private fun observeStats() {
        viewModelScope.launch {
            val db = com.demonlab.lune.data.MusicDatabase.getDatabase(getApplication())
            val dao = db.playbackStatsDao()

            launch {
                dao.getTopByCountFlow("SONG", 50).collect { topSongStats = it }
            }
            launch {
                dao.getTopByCountFlow("ARTIST", 50).collect { topArtistStats = it }
            }
            launch {
                dao.getTopByCountFlow("GENRE", 10).collect { topGenreStats = it }
            }
            launch {
                dao.getAllFlow("SONG").collect { allSongStats = it }
            }
            launch {
                dao.getAllFlow("ALBUM").collect { allAlbumStats = it }
            }
            launch {
                dao.getAllFlow("PLAYLIST").collect { allPlaylistStats = it }
            }
        }
    }

    fun prepareDeleteSong(song: Song) {
        if (!visuallyDeletedIds.contains(song.id)) {
            visuallyDeletedIds.add(song.id)
        }
    }

    fun undoDeleteSong(song: Song) {
        visuallyDeletedIds.remove(song.id)
    }

    fun deleteSongPermanently(songId: Long, songData: String, songUri: android.net.Uri) {
        val context = getApplication<Application>()
        val settingsManager = SettingsManager.getInstance(context)
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) {
                try {
                    var success = false

                    // 1. Try to delete via SAF if we have a folder URI
                    val folderUriString = settingsManager.musicFolderUri
                    if (folderUriString != null) {
                        val folderUri = android.net.Uri.parse(folderUriString)
                        val tree = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, folderUri)
                        if (tree != null && tree.canWrite()) {
                            val fileName = java.io.File(songData).name
                            val fileInSaf = tree.findFile(fileName)
                            if (fileInSaf?.delete() == true) success = true
                        }
                    }

                    // 2. Delete from MediaStore
                    val rows = context.contentResolver.delete(songUri, null, null)
                    if (rows > 0) success = true

                    // 3. Fallback: direct file delete
                    val file = java.io.File(songData)
                    if (file.exists() && file.delete()) success = true

                    // 4. Delete metadata overrides (only if deletion succeeded)
                    if (success) {
                        val db = com.demonlab.lune.data.MusicDatabase.getDatabase(context)
                        val override = db.songOverrideDao().getOverrideForSong(songId)
                        if (override != null) {
                            db.songOverrideDao().deleteOverride(override)
                        }
                        db.fileTagDao().delete(songData)
                    }

                    success
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

            if (deleted) {
                loadSongs(forceSync = true)
            }
            visuallyDeletedIds.remove(songId)
        }
    }

    private var mediaStoreObserver: ContentObserver? = null
    private var debounceJob: Job? = null

    private fun registerMediaStoreObserver() {
        val context = getApplication<Application>()
        val handler = Handler(Looper.getMainLooper())
        val observer = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                onChange(selfChange, null)
            }
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                debounceJob?.cancel()
                debounceJob = viewModelScope.launch {
                    delay(2000)
                    requestSync(scanForMissing = false)
                }
            }
        }
        context.contentResolver.registerContentObserver(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            true,
            observer
        )
        mediaStoreObserver = observer
    }

    init {
        registerMediaStoreObserver()
        loadSongs()
        loadPlaylists()
        observeStats()
        loadFavorites()
    }

    override fun onCleared() {
        super.onCleared()
        enrichmentJob?.cancel()
        mediaStoreObserver?.let {
            getApplication<Application>().contentResolver.unregisterContentObserver(it)
        }
    }
}
