package com.example.mymusic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.mymusic.FolderItem
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Playlist
import com.example.mymusic.Song

private class DetailData(
    val kindLabel: String,
    val title: String,
    val subtitle: String,
    val songs: List<Song>,
    val playlist: Playlist? = null,
    val folder: FolderItem? = null,
    val smartPlaylist: Pair<String, String>? = null,
    val coverKey: String? = null,
    val isArtist: Boolean = false,
    val useCollage: Boolean = false,
    val placeholderIcon: ImageVector = Icons.Default.MusicNote,
    val emptyMessage: String = "Nothing here yet.",
    val found: Boolean = true,
)

private fun trackSummary(songs: List<Song>): String {
    val word = if (songs.size == 1) "song" else "songs"
    return if (songs.isEmpty()) "0 songs" else "${songs.size} $word • ${fmtTotal(songs)}"
}

@Composable
fun DetailScreen(
    vm: PlayerViewModel,
    ui: PlayerUi,
    artVersion: Int,
    dialogs: DialogState,
    kind: String,
    key: String,
    onBack: () -> Unit,
) {
    val albums by vm.albums.collectAsState()
    val artists by vm.artists.collectAsState()
    val folders by vm.folders.collectAsState()
    val genres by vm.genres.collectAsState()
    val playlists by vm.playlists.collectAsState()
    val songs by vm.songs.collectAsState()
    val fav by vm.favSongs.collectAsState()
    val recentAdded by vm.recentAdded.collectAsState()
    val mostPlayed by vm.mostPlayed.collectAsState()
    val recentPlayed by vm.recentPlayed.collectAsState()
    val favs by vm.favorites.collectAsState()

    val songsById = remember(songs) { songs.associateBy { it.id } }
    val matchedPlaylist = if (kind == "playlist") playlists.firstOrNull { it.id.toString() == key } else null
    var sawPlaylist by remember(kind, key) { mutableStateOf(false) }
    if (matchedPlaylist != null) sawPlaylist = true
    LaunchedEffect(kind, key, sawPlaylist, matchedPlaylist) {
        if (kind == "playlist" && sawPlaylist && matchedPlaylist == null) onBack()
    }

    val data: DetailData = when (kind) {
        "album" -> albums.firstOrNull { it.id.toString() == key }?.let { a ->
            DetailData(
                kindLabel = "Album",
                title = a.name,
                subtitle = "${a.artist} • ${trackSummary(a.songs)}",
                songs = a.songs,
                placeholderIcon = Icons.Default.Album,
                emptyMessage = "No songs in this album.",
            )
        }
        "artist" -> artists.firstOrNull { it.name == key }?.let { a ->
            val albumWord = if (a.albumCount == 1) "album" else "albums"
            DetailData(
                kindLabel = "Artist",
                title = a.name,
                subtitle = "${a.albumCount} $albumWord • ${trackSummary(a.songs)}",
                songs = a.songs,
                isArtist = true,
                placeholderIcon = Icons.Default.Person,
                emptyMessage = "No songs for this artist.",
            )
        }
        "folder" -> folders.firstOrNull { it.path == key }?.let { f ->
            DetailData(
                kindLabel = "Folder",
                title = f.name,
                subtitle = trackSummary(f.songs),
                songs = f.songs,
                folder = f,
                coverKey = "folder:${f.path}",
                placeholderIcon = Icons.Default.Folder,
                emptyMessage = "No audio files in this folder.",
            )
        }
        "genre" -> genres.firstOrNull { it.name == key }?.let { g ->
            DetailData(
                kindLabel = "Genre",
                title = g.name,
                subtitle = trackSummary(g.songs),
                songs = g.songs,
                placeholderIcon = Icons.Default.MusicNote,
                emptyMessage = "No songs in this genre.",
            )
        }
        "playlist" -> matchedPlaylist?.let { p ->
            val list = p.songIds.mapNotNull { songsById[it] }
            DetailData(
                kindLabel = "Playlist",
                title = p.name,
                subtitle = trackSummary(list),
                songs = list,
                playlist = p,
                coverKey = "playlist:${p.id}",
                useCollage = true,
                placeholderIcon = Icons.AutoMirrored.Filled.QueueMusic,
                emptyMessage = "No songs in this playlist yet.\nUse \"Add to playlist\" on any song to add tracks.",
            )
        }
        "fav" -> DetailData(
            kindLabel = "Playlist",
            title = "Favorites",
            subtitle = trackSummary(fav),
            songs = fav,
            smartPlaylist = "fav" to "Favorites",
            coverKey = "smart:fav",
            useCollage = true,
            placeholderIcon = Icons.Default.Favorite,
            emptyMessage = "No favorite tracks yet.\nTap the heart icon on any song to add it here.",
        )
        "recent_added" -> DetailData(
            kindLabel = "Playlist",
            title = "Recently added",
            subtitle = trackSummary(recentAdded),
            songs = recentAdded,
            smartPlaylist = "recent_added" to "Recently added",
            coverKey = "smart:recent_added",
            useCollage = true,
            placeholderIcon = Icons.Default.NewReleases,
            emptyMessage = "No recently added tracks.",
        )
        "most_played" -> DetailData(
            kindLabel = "Playlist",
            title = "Most played",
            subtitle = trackSummary(mostPlayed),
            songs = mostPlayed,
            smartPlaylist = "most_played" to "Most played",
            coverKey = "smart:most_played",
            useCollage = true,
            placeholderIcon = Icons.Default.BarChart,
            emptyMessage = "Play songs to populate Most played.",
        )
        "recent_played" -> DetailData(
            kindLabel = "Playlist",
            title = "Recently played",
            subtitle = trackSummary(recentPlayed),
            songs = recentPlayed,
            smartPlaylist = "recent_played" to "Recently played",
            coverKey = "smart:recent_played",
            useCollage = true,
            placeholderIcon = Icons.Default.History,
            emptyMessage = "No recently played tracks yet.",
        )
        else -> null
    } ?: DetailData(
        kindLabel = "Collection",
        title = "Not found",
        subtitle = "0 songs",
        songs = emptyList(),
        found = false,
    )

    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 280 }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(
            title = if (collapsed || !data.found) data.title else data.kindLabel,
            onBack = onBack,
        ) {
            val openMenu: (() -> Unit)? = when {
                data.playlist != null -> ({ dialogs.playlistMenu = data.playlist })
                data.folder != null -> ({ dialogs.folderMenu = data.folder })
                data.smartPlaylist != null -> ({ dialogs.smartPlaylistMenu = data.smartPlaylist })
                else -> null
            }
            if (openMenu != null) {
                LabeledIconButton(label = "More", onClick = openMenu) {
                    Icon(Icons.Default.MoreVert, "More")
                }
            }
        }
        if (!data.found) {
            EmptyState(data.emptyMessage, icon = data.placeholderIcon)
        } else {
            SongList(
                songs = data.songs,
                current = ui.current,
                artVersion = artVersion,
                favorites = favs,
                isPlaying = ui.isPlaying,
                state = listState,
                header = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when {
                            data.isArtist -> AlbumArt(
                                song = data.songs.firstOrNull(),
                                version = artVersion,
                                px = 512,
                                modifier = Modifier.size(Dimens.DetailHeroArt),
                                corner = Dimens.CircleClipRadius,
                                placeholderIconSize = Dimens.ArtPlaceholderLargeIcon,
                                placeholderIcon = data.placeholderIcon,
                            )
                            data.useCollage -> PlaylistCollageArt(
                                songs = data.songs,
                                version = artVersion,
                                px = 512,
                                modifier = Modifier.size(Dimens.DetailHeroArt),
                                corner = Dimens.CornerLarge,
                                placeholderIconSize = Dimens.ArtPlaceholderLargeIcon,
                                placeholderIcon = data.placeholderIcon,
                                customCoverKey = data.coverKey,
                            )
                            else -> AlbumArt(
                                song = data.songs.firstOrNull(),
                                version = artVersion,
                                px = 512,
                                modifier = Modifier.size(Dimens.DetailHeroArt),
                                corner = Dimens.CornerLarge,
                                placeholderIconSize = Dimens.ArtPlaceholderLargeIcon,
                                placeholderIcon = data.placeholderIcon,
                                customCoverKey = data.coverKey,
                            )
                        }
                        Spacer(Modifier.height(Dimens.Space16))
                        Text(
                            text = data.title,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(Dimens.Space4))
                        Text(
                            text = data.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(Dimens.Space16))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                        ) {
                            PillButton(
                                onClick = { vm.play(data.songs, 0) },
                                text = "Play",
                                icon = Icons.Default.PlayArrow,
                                enabled = data.songs.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                            )
                            PillButton(
                                onClick = { vm.playShuffled(data.songs) },
                                text = "Shuffle",
                                icon = Icons.Default.Shuffle,
                                outlined = true,
                                enabled = data.songs.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(Dimens.Space12))
                        SectionHeader(
                            title = if (data.songs.isEmpty()) "Tracks" else "Tracks (${data.songs.size})",
                            horizontalPadding = Dimens.ElevationNone,
                        )
                    }
                },
                emptyContent = {
                    EmptyState(
                        text = data.emptyMessage,
                        icon = data.placeholderIcon,
                        modifier = Modifier.padding(top = Dimens.Space16),
                    )
                },
                onPlay = { vm.play(data.songs, it) },
                onMore = { dialogs.more(it, data.playlist?.id) },
            )
        }
    }
}
