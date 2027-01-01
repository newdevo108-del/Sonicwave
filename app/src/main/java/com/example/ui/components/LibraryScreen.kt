package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlayerState
import com.example.data.model.LibraryTab
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EqGold
import com.example.ui.theme.SpeedGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FilterType
import com.example.ui.viewmodel.MusicUiState

@Composable
fun LibraryScreen(
    uiState: MusicUiState,
    playerState: PlayerState,
    onSelectTab: (LibraryTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSongClick: (Song, List<Song>) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onOpenFilter: (FilterType, String) -> Unit,
    onClearFilter: () -> Unit,
    onUnhideAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewPlaylistDialog by remember { mutableStateOf(false) }

    if (uiState.activeFilterType != null) {
        BackHandler { onClearFilter() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.activeFilterType != null) {
                IconButton(onClick = onClearFilter) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = resolveFilterHeader(uiState),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(EqGold.copy(alpha = 0.14f))
                        .border(1.dp, EqGold.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = EqGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SonicWave",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${uiState.songs.size} local tracks • Offline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            if (uiState.hiddenCount > 0) {
                IconButton(onClick = onUnhideAll) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = "Restore hidden tracks",
                        tint = TextSecondary
                    )
                }
            }
            IconButton(
                onClick = onRefreshLibrary,
                modifier = Modifier.testTag("refresh_library_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Rescan library",
                    tint = TextSecondary
                )
            }
            IconButton(
                onClick = onOpenEqualizer,
                modifier = Modifier.testTag("library_eq_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Equalizer,
                    contentDescription = "Open equalizer",
                    tint = EqGold
                )
            }
        }

        // Main Content Body
        Box(modifier = Modifier.weight(1f)) {
            if (uiState.activeFilterType != null) {
                val filtered = uiState.filteredSongs
                SongListContent(
                    songs = filtered,
                    currentSongId = playerState.currentSong?.id,
                    isPlaying = playerState.isPlaying,
                    onSongClick = { song -> onSongClick(song, filtered) },
                    onSongMoreClick = onSongMoreClick,
                    emptyMessage = "No songs in this collection yet"
                )
            } else {
                when (uiState.selectedTab) {
                    LibraryTab.SONGS -> SongListContent(
                        songs = uiState.songs,
                        currentSongId = playerState.currentSong?.id,
                        isPlaying = playerState.isPlaying,
                        onSongClick = { song -> onSongClick(song, uiState.songs) },
                        onSongMoreClick = onSongMoreClick,
                        emptyMessage = "No audio files found on device"
                    )
                    LibraryTab.PLAYLISTS -> PlaylistsContent(
                        playlists = uiState.playlists,
                        favoritesCount = uiState.songs.count { it.isFavorite },
                        onOpenFavorites = { onOpenFilter(FilterType.FAVORITES, "Favorites") },
                        onOpenPlaylist = { pl -> onOpenFilter(FilterType.PLAYLIST, pl.id.toString()) },
                        onCreateClick = { showNewPlaylistDialog = true },
                        onDeletePlaylist = onDeletePlaylist
                    )
                    LibraryTab.FOLDERS -> FoldersContent(
                        uiState = uiState,
                        onFolderClick = { folder -> onOpenFilter(FilterType.FOLDER, folder.path) }
                    )
                    LibraryTab.ALBUMS -> AlbumsGridContent(
                        uiState = uiState,
                        onAlbumClick = { album -> onOpenFilter(FilterType.ALBUM, album.name) }
                    )
                    LibraryTab.ARTISTS -> ArtistsListContent(
                        uiState = uiState,
                        onArtistClick = { artist -> onOpenFilter(FilterType.ARTIST, artist.name) }
                    )
                    LibraryTab.SEARCH -> SearchContent(
                        query = uiState.searchQuery,
                        results = uiState.searchResults,
                        currentSongId = playerState.currentSong?.id,
                        isPlaying = playerState.isPlaying,
                        onQueryChange = onSearchQueryChange,
                        onSongClick = { song -> onSongClick(song, uiState.searchResults) },
                        onSongMoreClick = onSongMoreClick
                    )
                }
            }
        }

        // Persistent Mini Player
        playerState.currentSong?.let { activeSong ->
            MiniPlayerBar(
                song = activeSong,
                isPlaying = playerState.isPlaying,
                progress = if (playerState.durationMs > 0) {
                    (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f,
                onClick = onOpenNowPlaying,
                onTogglePlayPause = onTogglePlayPause,
                onSkipNext = onSkipNext
            )
        }

        // 6-Tab Bottom Navigation Bar (Songs, Playlists, Folders, Albums, Artists, Search)
        LibraryBottomBar(
            selectedTab = uiState.selectedTab,
            onSelectTab = onSelectTab
        )
    }

    if (showNewPlaylistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("New Playlist", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("e.g., Late Night Drive", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EqGold,
                        unfocusedBorderColor = CharcoalBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = EqGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePlaylist(name)
                        showNewPlaylistDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EqGold, contentColor = CharcoalBg)
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlaylistDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

private fun resolveFilterHeader(uiState: MusicUiState): String {
    return when (uiState.activeFilterType) {
        FilterType.PLAYLIST -> {
            val id = uiState.activeFilterTitle?.toLongOrNull()
            uiState.playlists.find { it.id == id }?.name ?: "Playlist"
        }
        FilterType.FOLDER -> uiState.folders.find { it.path == uiState.activeFilterTitle }?.name ?: "Folder"
        else -> uiState.activeFilterTitle ?: "Collection"
    }
}

@Composable
private fun SongListContent(
    songs: List<Song>,
    currentSongId: Long?,
    isPlaying: Boolean,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    emptyMessage: String
) {
    if (songs.isEmpty()) {
        EmptyStateBox(emptyMessage)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(songs, key = { it.id }) { song ->
            val isActive = song.id == currentSongId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isActive) CharcoalElevated else CharcoalBg)
                    .clickable { onSongClick(song) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SongArtwork(
                        song = song,
                        cornerRadius = 10.dp,
                        modifier = Modifier.size(50.dp)
                    )
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CharcoalBg.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = EqGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isActive) EqGold else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${song.artist} • ${formatTimeMs(song.durationMs)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (song.isDemoTrack) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DEMO",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpeedGreen,
                                modifier = Modifier
                                    .border(0.8.dp, SpeedGreen.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                if (song.isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Favorite",
                        tint = EqGold,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp)
                    )
                }
                IconButton(onClick = { onSongMoreClick(song) }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Song options",
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistsContent(
    playlists: List<Playlist>,
    favoritesCount: Int,
    onOpenFavorites: () -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onCreateClick: () -> Unit,
    onDeletePlaylist: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalElevated)
                    .border(1.dp, EqGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onCreateClick)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(EqGold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = EqGold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Create New Playlist", style = MaterialTheme.typography.titleMedium, color = EqGold)
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurface)
                    .clickable(onClick = onOpenFavorites)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(EqGold.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = EqGold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Favorites", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("$favoritesCount songs", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
        items(playlists, key = { it.id }) { pl ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurface)
                    .clickable { onOpenPlaylist(pl) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CharcoalElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.PlaylistPlay, contentDescription = null, tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(pl.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${pl.songIds.size} songs", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete playlist", tint = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun FoldersContent(
    uiState: MusicUiState,
    onFolderClick: (com.example.data.model.FolderInfo) -> Unit
) {
    if (uiState.folders.isEmpty()) {
        EmptyStateBox("No folders discovered yet")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(uiState.folders, key = { it.path }) { folder ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurface)
                    .clickable { onFolderClick(folder) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = EqGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(folder.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "${folder.songCount} tracks • ${folder.path}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumsGridContent(
    uiState: MusicUiState,
    onAlbumClick: (com.example.data.model.AlbumInfo) -> Unit
) {
    if (uiState.albums.isEmpty()) {
        EmptyStateBox("No albums found")
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(uiState.albums, key = { it.name }) { album ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(CharcoalSurface)
                    .clickable { onAlbumClick(album) }
                    .padding(10.dp)
            ) {
                SongArtwork(
                    song = uiState.songs.firstOrNull { it.album == album.name },
                    cornerRadius = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = album.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${album.artist} • ${album.songCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ArtistsListContent(
    uiState: MusicUiState,
    onArtistClick: (com.example.data.model.ArtistInfo) -> Unit
) {
    if (uiState.artists.isEmpty()) {
        EmptyStateBox("No artists found")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(uiState.artists, key = { it.name }) { artist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurface)
                    .clickable { onArtistClick(artist) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongArtwork(
                    song = uiState.songs.firstOrNull { it.artist == artist.name },
                    cornerRadius = 26.dp,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(artist.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "${artist.albumCount} albums • ${artist.songCount} songs",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchContent(
    query: String,
    results: List<Song>,
    currentSongId: Long?,
    isPlaying: Boolean,
    onQueryChange: (String) -> Unit,
    onSongClick: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search songs, artists, albums, folders...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EqGold) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EqGold,
                unfocusedBorderColor = CharcoalBorder,
                focusedContainerColor = CharcoalSurface,
                unfocusedContainerColor = CharcoalSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = EqGold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("search_input")
        )
        SongListContent(
            songs = results,
            currentSongId = currentSongId,
            isPlaying = isPlaying,
            onSongClick = onSongClick,
            onSongMoreClick = onSongMoreClick,
            emptyMessage = if (query.isBlank()) "Type to search your offline library" else "No matches for \"$query\""
        )
    }
}

@Composable
private fun EmptyStateBox(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        }
    }
}

@Composable
fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    progress: Float,
    onClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit
) {
    Surface(
        color = CharcoalElevated,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mini_player_bar")
    ) {
        Column {
            LinearProgressIndicator(
                progress = { progress },
                color = EqGold,
                trackColor = CharcoalBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongArtwork(
                    song = song,
                    cornerRadius = 8.dp,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.testTag("mini_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(com.example.R.string.cd_play_pause),
                        tint = EqGold,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier.testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(com.example.R.string.cd_next),
                        tint = TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryBottomBar(
    selectedTab: LibraryTab,
    onSelectTab: (LibraryTab) -> Unit
) {
    Surface(
        color = CharcoalSurface,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = CharcoalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LibraryTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val icon = when (tab) {
                    LibraryTab.SONGS -> if (selected) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote
                    LibraryTab.PLAYLISTS -> Icons.AutoMirrored.Rounded.PlaylistPlay
                    LibraryTab.FOLDERS -> if (selected) Icons.Rounded.Folder else Icons.Outlined.Folder
                    LibraryTab.ALBUMS -> if (selected) Icons.Rounded.Album else Icons.Outlined.Album
                    LibraryTab.ARTISTS -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
                    LibraryTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp)
                        .testTag("tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(tab.labelRes),
                        tint = if (selected) EqGold else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) EqGold else TextMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
