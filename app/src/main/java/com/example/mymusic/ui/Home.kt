package com.example.mymusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import com.example.mymusic.formatDurationBrief
import kotlinx.coroutines.launch

private val tabs = listOf("For you", "Songs", "Playlists", "Albums", "Artists", "Folders", "Genres")

@Composable
fun HomeScreen(vm: PlayerViewModel, ui: PlayerUi, artVersion: Int, dialogs: DialogState, nav: (Screen) -> Unit) {
    val pager = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        TopBar("MyMusic", null) {
            IconButton(onClick = { nav(Screen.Search) }) { Icon(Icons.Default.Search, "Search") }
            IconButton(onClick = { nav(Screen.Transfer) }) { Icon(Icons.Default.QrCode2, "Transfer") }
            IconButton(onClick = { nav(Screen.Settings) }) { Icon(Icons.Default.Settings, "Settings") }
        }
        ScrollableTabRow(
            selectedTabIndex = pager.currentPage,
            edgePadding = 8.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            tabs.forEachIndexed { i, t ->
                Tab(
                    selected = pager.currentPage == i,
                    onClick = { scope.launch { pager.animateScrollToPage(i) } },
                    text = { Text(t) }
                )
            }
        }
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> ForYouTab(vm, artVersion, nav)
                1 -> SongsTab(vm, ui, artVersion, dialogs)
                2 -> PlaylistsTab(vm, dialogs, nav)
                3 -> AlbumsTab(vm, artVersion, nav)
                4 -> ArtistsTab(vm, artVersion, nav)
                5 -> FoldersTab(vm, artVersion, nav)
                else -> GenresTab(vm, artVersion, nav)
            }
        }
    }
}

// ---------------------------------------------------------------- For you

private fun LazyListScope.songSection(
    title: String,
    songs: List<Song>,
    kind: String,
    artVersion: Int,
    vm: PlayerViewModel,
    nav: (Screen) -> Unit,
) {
    if (songs.isEmpty()) return
    item {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { nav(Screen.Detail(kind)) }) { Text("See all") }
        }
    }
    item {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(songs) { i, s ->
                Column(Modifier.width(120.dp).clickable { vm.play(songs, i) }) {
                    SongArt(s, artVersion, 256, Modifier.size(120.dp), corner = 12.dp)
                    Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        s.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ForYouTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val songs by vm.songs.collectAsState()
    val recentAdded by vm.recentAdded.collectAsState()
    val mostPlayed by vm.mostPlayed.collectAsState()
    val recentPlayed by vm.recentPlayed.collectAsState()
    val recap by vm.currentMonthRecap.collectAsState()
    val badges by vm.badges.collectAsState()
    if (songs.isEmpty()) { EmptyState("No music found yet.\nCheck Settings → Library, or add songs to your phone."); return }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { vm.playShuffled(songs) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Shuffle, null); Spacer(Modifier.width(8.dp)); Text("Shuffle all")
                }
                OutlinedButton(onClick = { nav(Screen.Detail("fav")) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Favorite, null); Spacer(Modifier.width(8.dp)); Text("Favorites")
                }
            }
        }
        item {
            Surface(
                onClick = { nav(Screen.Recap) },
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.88f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.BarChart, null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${recap.label} recap",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val summary = if (recap.totalPlays > 0) {
                            "${recap.totalPlays} ${if (recap.totalPlays == 1) "play" else "plays"} · ${formatDurationBrief(recap.listenedMs)} listened"
                        } else {
                            "See your listening stats for this month"
                        }
                        Text(
                            summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f),
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Open monthly recap")
                }
            }
        }
        item {
            val unlockedCount = badges.count { it.unlocked }
            Surface(
                onClick = { nav(Screen.Badges) },
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.88f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.EmojiEvents, null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Listening badges",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "$unlockedCount of ${badges.size} unlocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.82f),
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Open listening badges")
                }
            }
        }
        songSection("Recently added", recentAdded, "recent_added", artVersion, vm, nav)
        songSection("Most played", mostPlayed, "most_played", artVersion, vm, nav)
        songSection("Recently played", recentPlayed, "recent_played", artVersion, vm, nav)
    }
}

// ---------------------------------------------------------------- Songs

@Composable
private fun SongsTab(vm: PlayerViewModel, ui: PlayerUi, artVersion: Int, dialogs: DialogState) {
    val songs by vm.songs.collectAsState()
    val favs by vm.favorites.collectAsState()
    val settings by vm.settings.collectAsState()
    var sortMenu by remember { mutableStateOf(false) }
    if (songs.isEmpty()) { EmptyState("No songs to show."); return }
    SongList(
        songs = songs, current = ui.current, artVersion = artVersion, favorites = favs,
        header = {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${songs.size} songs", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onClick = { vm.playShuffled(songs) }) { Icon(Icons.Default.Shuffle, "Shuffle all") }
                Box {
                    IconButton(onClick = { sortMenu = true }) { Icon(Icons.AutoMirrored.Filled.Sort, "Sort") }
                    DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                        listOf("title" to "Title", "artist" to "Artist", "album" to "Album", "added" to "Date added", "duration" to "Length")
                            .forEach { (key, label) ->
                                DropdownMenuItem(
                                    text = { Text(if (settings.sortKey == key) "• $label" else label) },
                                    onClick = { vm.updateSettings { it.copy(sortKey = key) }; sortMenu = false }
                                )
                            }
                        DropdownMenuItem(
                            text = { Text(if (settings.sortAsc) "Ascending ↑ (tap to flip)" else "Descending ↓ (tap to flip)") },
                            onClick = { vm.updateSettings { it.copy(sortAsc = !it.sortAsc) }; sortMenu = false }
                        )
                    }
                }
            }
        },
        onPlay = { vm.play(songs, it) },
        onMore = { dialogs.more(it) }
    )
}

// ---------------------------------------------------------------- Playlists

@Composable
private fun PlaylistsTab(vm: PlayerViewModel, dialogs: DialogState, nav: (Screen) -> Unit) {
    val playlists by vm.playlists.collectAsState()
    val fav by vm.favSongs.collectAsState()
    val recentAdded by vm.recentAdded.collectAsState()
    val mostPlayed by vm.mostPlayed.collectAsState()
    val recentPlayed by vm.recentPlayed.collectAsState()
    val songs by vm.songs.collectAsState()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(
                Modifier.fillMaxWidth().clickable { dialogs.newPlaylistWith = emptyList() }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(16.dp))
                Text("New playlist", color = MaterialTheme.colorScheme.primary)
            }
        }
        val auto = listOf(
            Triple("Favorites", "fav", fav.size),
            Triple("Recently added", "recent_added", recentAdded.size),
            Triple("Most played", "most_played", mostPlayed.size),
            Triple("Recently played", "recent_played", recentPlayed.size),
        )
        items(auto) { (name, kind, count) ->
            ListRow(name, "$count songs", null, 0, { nav(Screen.Detail(kind)) }) {}
        }
        items(playlists, key = { it.id }) { p ->
            val n = p.songIds.count { id -> songs.any { it.id == id } }
            ListRow(p.name, "$n songs", null, 0, { nav(Screen.Detail("playlist", p.id.toString())) }) {
                IconButton(onClick = { dialogs.playlistMenu = p }) { Icon(Icons.Default.MoreVert, "More") }
            }
        }
    }
}

@Composable
private fun ListRow(
    title: String,
    subtitle: String,
    art: Song?,
    artVersion: Int,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (art != null) {
            SongArt(art, artVersion, 128, Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
        } else {
            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null, Modifier.size(48.dp).padding(8.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

// ---------------------------------------------------------------- Albums / Artists / Folders / Genres

@Composable
private fun AlbumsTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val albums by vm.albums.collectAsState()
    if (albums.isEmpty()) { EmptyState("No albums."); return }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(albums, key = { it.id }) { a ->
            Column(Modifier.clickable { nav(Screen.Detail("album", a.id.toString())) }) {
                SongArt(a.songs.first(), artVersion, 400, Modifier.fillMaxWidth().aspectRatio(1f), corner = 12.dp)
                Text(a.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                Text(a.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ArtistsTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val artists by vm.artists.collectAsState()
    if (artists.isEmpty()) { EmptyState("No artists."); return }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        items(artists, key = { it.name }) { a ->
            ListRow(a.name, "${a.albumCount} albums • ${a.songs.size} songs", a.songs.first(), artVersion, { nav(Screen.Detail("artist", a.name)) }) {}
        }
    }
}

@Composable
private fun FoldersTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val folders by vm.folders.collectAsState()
    if (folders.isEmpty()) { EmptyState("No folders."); return }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        items(folders, key = { it.path }) { f ->
            ListRow(f.name, "${f.songs.size} songs • ${f.path}", f.songs.first(), artVersion, { nav(Screen.Detail("folder", f.path)) }) {}
        }
    }
}

@Composable
private fun GenresTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val genres by vm.genres.collectAsState()
    if (genres.isEmpty()) { EmptyState("No genres found. Genres come from your files' tags."); return }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        items(genres, key = { it.name }) { g ->
            ListRow(g.name, "${g.songs.size} songs", g.songs.first(), artVersion, { nav(Screen.Detail("genre", g.name)) }) {}
        }
    }
}
