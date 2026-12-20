package com.example.mymusic.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import com.example.mymusic.formatDurationBrief
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val libraryTabs = listOf("Songs", "Playlists", "Albums", "Artists", "Folders", "Genres")

private val sortChoices = listOf(
    "title" to "Title",
    "artist" to "Artist",
    "album" to "Album",
    "added" to "Date added",
    "duration" to "Length",
)

@Composable
fun HomeScreen(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBar("MyMusic", null, largeTitle = true) {
            IconButton(onClick = { nav(Screen.Search) }) { Icon(Icons.Default.Search, "Search") }
        }
        ForYouTab(vm, artVersion, nav)
    }
}

@Composable
fun LibraryScreen(
    vm: PlayerViewModel,
    ui: PlayerUi,
    artVersion: Int,
    dialogs: DialogState,
    initialTab: Int = 0,
    onTabChange: (Int) -> Unit = {},
    nav: (Screen) -> Unit,
) {
    val pager = rememberPagerState(
        initialPage = initialTab.coerceIn(0, libraryTabs.lastIndex),
        pageCount = { libraryTabs.size },
    )
    LaunchedEffect(pager.currentPage) { onTabChange(pager.currentPage) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        TopBar(libraryTabs[pager.currentPage], null, largeTitle = true) {
            IconButton(onClick = { nav(Screen.Search) }) { Icon(Icons.Default.Search, "Search") }
        }
        ScrollableTabRow(
            selectedTabIndex = pager.currentPage,
            edgePadding = Dimens.TabEdgePadding,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = {},
        ) {
            libraryTabs.forEachIndexed { i, t ->
                Tab(
                    selected = pager.currentPage == i,
                    onClick = { scope.launch { pager.animateScrollToPage(i) } },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { Text(t, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> SongsTab(vm, ui, artVersion, dialogs)
                1 -> PlaylistsTab(vm, artVersion, dialogs, nav)
                2 -> AlbumsTab(vm, artVersion, nav)
                3 -> ArtistsTab(vm, artVersion, nav)
                4 -> FoldersTab(vm, artVersion, nav)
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
        SectionHeader(
            title = title,
            actionLabel = "See all",
            onAction = { nav(Screen.Detail(kind)) },
        )
    }
    item {
        LazyRow(
            contentPadding = PaddingValues(horizontal = Dimens.ScreenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            itemsIndexed(songs, key = { _, s -> "${kind}_${s.id}" }) { i, s ->
                Column(Modifier.width(Dimens.CarouselArt).clickable { vm.play(songs, i) }) {
                    AlbumArt(s, artVersion, 256, Modifier.size(Dimens.CarouselArt), corner = Dimens.CornerLarge)
                    Spacer(Modifier.height(Dimens.Space6))
                    Text(
                        text = s.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = s.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    var initialScanning by remember { mutableStateOf(songs.isEmpty()) }
    LaunchedEffect(songs.isEmpty()) {
        if (songs.isNotEmpty()) {
            initialScanning = false
        } else {
            delay(800L)
            initialScanning = false
        }
    }

    if (initialScanning && songs.isEmpty()) {
        LoadingState(message = "Loading music…")
        return
    }
    if (songs.isEmpty()) {
        EmptyState(
            text = "No music found yet.\nCheck Settings → Library, or add songs to your phone.",
            icon = Icons.Default.MusicNote,
            actionLabel = "Refresh",
            onAction = {
                initialScanning = true
                vm.loadLibrary()
            },
        )
        return
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = LocalBottomContentPadding.current),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(Dimens.ScreenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
            ) {
                PillButton(
                    onClick = { vm.playShuffled(songs) },
                    modifier = Modifier.weight(1f),
                    text = "Shuffle all",
                    icon = Icons.Default.Shuffle,
                )
                PillButton(
                    onClick = { nav(Screen.Detail("fav")) },
                    modifier = Modifier.weight(1f),
                    text = "Favorites",
                    icon = Icons.Default.Favorite,
                    outlined = true,
                )
            }
        }
        item {
            Surface(
                onClick = { nav(Screen.Recap) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Dimens.ScreenHorizontal,
                        end = Dimens.ScreenHorizontal,
                        bottom = Dimens.Space10,
                    ),
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.CardPaddingCompact, vertical = Dimens.Space14),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.BannerIconSize),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "${recap.label} recap",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val summary = if (recap.totalPlays > 0) {
                            "${recap.totalPlays} ${if (recap.totalPlays == 1) "play" else "plays"} · ${formatDurationBrief(recap.listenedMs)} listened"
                        } else {
                            "See your listening stats for this month"
                        }
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open monthly recap",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            val unlockedCount = badges.count { it.unlocked }
            Surface(
                onClick = { nav(Screen.Badges) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Dimens.ScreenHorizontal,
                        end = Dimens.ScreenHorizontal,
                        bottom = Dimens.Space12,
                    ),
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.CardPaddingCompact, vertical = Dimens.Space14),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.BannerIconSize),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Listening badges",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "$unlockedCount of ${badges.size} unlocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open listening badges",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
    val favSongs by vm.favSongs.collectAsState()
    val recentAdded by vm.recentAdded.collectAsState()
    val mostPlayed by vm.mostPlayed.collectAsState()
    val recentPlayed by vm.recentPlayed.collectAsState()
    val favs by vm.favorites.collectAsState()
    val settings by vm.settings.collectAsState()

    var filterKey by rememberSaveable { mutableStateOf("all") }
    var scanning by remember { mutableStateOf(songs.isEmpty()) }
    LaunchedEffect(songs.isEmpty()) {
        if (songs.isNotEmpty()) {
            scanning = false
        } else {
            delay(800L)
            scanning = false
        }
    }

    if (scanning && songs.isEmpty()) {
        LoadingState(message = "Loading songs…")
        return
    }
    if (songs.isEmpty()) {
        EmptyState(
            text = "No songs to show.\nAdd audio files or check excluded folders in Settings.",
            icon = Icons.Default.MusicNote,
            actionLabel = "Refresh",
            onAction = {
                scanning = true
                vm.loadLibrary()
            },
        )
        return
    }

    val displayedSongs = when (filterKey) {
        "fav" -> favSongs
        "recent_added" -> recentAdded
        "most_played" -> mostPlayed
        "recent_played" -> recentPlayed
        else -> songs
    }

    val listState = rememberLazyListState()
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
    )

    SongList(
        songs = displayedSongs,
        current = ui.current,
        artVersion = artVersion,
        favorites = favs,
        isPlaying = ui.isPlaying,
        state = listState,
        header = {
            Column(Modifier.fillMaxWidth().padding(top = Dimens.Space8)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = Dimens.ScreenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    val filters = remember(songs.size, favSongs.size) {
                        listOf(
                            "all" to "All (${songs.size})",
                            "fav" to "Favorites (${favSongs.size})",
                            "recent_added" to "Recently added",
                            "most_played" to "Most played",
                            "recent_played" to "Recently played",
                        )
                    }
                    filters.forEach { (key, label) ->
                        FilterChip(
                            selected = filterKey == key,
                            onClick = { filterKey = key },
                            label = { Text(label) },
                            shape = AppShapes.Pill,
                            colors = chipColors,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = Dimens.ScreenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    FilterChip(
                        selected = true,
                        onClick = { vm.updateSettings { it.copy(sortAsc = !it.sortAsc) } },
                        label = { Text(if (settings.sortAsc) "Ascending" else "Descending") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (settings.sortAsc) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                contentDescription = "Toggle sort order",
                                modifier = Modifier.size(Dimens.FavoriteIconSize),
                            )
                        },
                        shape = AppShapes.Pill,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                    sortChoices.forEach { (key, label) ->
                        val selected = settings.sortKey == key
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) {
                                    vm.updateSettings { it.copy(sortAsc = !it.sortAsc) }
                                } else {
                                    vm.updateSettings { it.copy(sortKey = key) }
                                }
                            },
                            label = { Text(label) },
                            shape = AppShapes.Pill,
                            colors = chipColors,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space8),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    PillButton(
                        onClick = { vm.playShuffled(displayedSongs) },
                        modifier = Modifier.weight(1f),
                        text = "Shuffle all",
                        icon = Icons.Default.Shuffle,
                        enabled = displayedSongs.isNotEmpty(),
                    )
                    PillButton(
                        onClick = { vm.play(displayedSongs, 0) },
                        modifier = Modifier.weight(1f),
                        text = "Play all",
                        icon = Icons.Default.PlayArrow,
                        outlined = true,
                        enabled = displayedSongs.isNotEmpty(),
                    )
                }

                Text(
                    text = "${displayedSongs.size} songs",
                    modifier = Modifier.padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space4),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        emptyContent = {
            EmptyState(
                text = "No songs match this filter.",
                icon = Icons.Default.MusicNote,
                actionLabel = "Show all songs",
                onAction = { filterKey = "all" },
                modifier = Modifier.padding(top = Dimens.EmptyPadding),
            )
        },
        onPlay = { vm.play(displayedSongs, it) },
        onMore = { dialogs.more(it) },
    )
}

// ---------------------------------------------------------------- Playlists

@Composable
private fun PlaylistsTab(vm: PlayerViewModel, artVersion: Int, dialogs: DialogState, nav: (Screen) -> Unit) {
    val playlists by vm.playlists.collectAsState()
    val fav by vm.favSongs.collectAsState()
    val recentAdded by vm.recentAdded.collectAsState()
    val mostPlayed by vm.mostPlayed.collectAsState()
    val recentPlayed by vm.recentPlayed.collectAsState()
    val songs by vm.songs.collectAsState()
    val songsById = remember(songs) { songs.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimens.Space4, bottom = LocalBottomContentPadding.current),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
    ) {
        item(key = "new_playlist_btn") {
            PillButton(
                onClick = { dialogs.newPlaylistWith = emptyList() },
                text = "New playlist",
                icon = Icons.Default.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space6),
            )
        }
        item(key = "your_playlists_hdr") {
            SectionHeader("Your playlists (${playlists.size})")
        }
        if (playlists.isEmpty()) {
            item(key = "playlists_empty") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal),
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.CardPadding, vertical = Dimens.Space20),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.HeroIconSize),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(Dimens.Space8))
                        Text(
                            text = "No custom playlists yet.\nTap \"New playlist\" to create one.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(playlists, key = { it.id }) { p ->
                val resolved = remember(p.songIds, songsById) { p.songIds.mapNotNull { songsById[it] } }
                val count = resolved.size
                val meta = if (count == 0) "0 songs" else "${count} ${if (count == 1) "song" else "songs"} • ${fmtTotal(resolved)}"
                PlaylistCard(
                    title = p.name,
                    subtitle = meta,
                    songs = resolved,
                    artVersion = artVersion,
                    placeholderIcon = Icons.AutoMirrored.Filled.QueueMusic,
                    onClick = { nav(Screen.Detail("playlist", p.id.toString())) },
                    trailing = {
                        IconButton(onClick = { dialogs.playlistMenu = p }) {
                            Icon(Icons.Default.MoreVert, "More")
                        }
                    },
                )
            }
        }
        item(key = "smart_playlists_hdr") {
            Spacer(Modifier.height(Dimens.Space4))
            SectionHeader("Smart playlists")
        }
        val auto = listOf(
            Triple("Favorites", "fav", fav to Icons.Default.Favorite),
            Triple("Recently added", "recent_added", recentAdded to Icons.Default.NewReleases),
            Triple("Most played", "most_played", mostPlayed to Icons.Default.BarChart),
            Triple("Recently played", "recent_played", recentPlayed to Icons.Default.History),
        )
        items(auto, key = { it.second }) { (name, kind, pair) ->
            val (list, icon) = pair
            val count = list.size
            val meta = if (count == 0) "0 songs" else "${count} ${if (count == 1) "song" else "songs"} • ${fmtTotal(list)}"
            PlaylistCard(
                title = name,
                subtitle = meta,
                songs = list,
                artVersion = artVersion,
                placeholderIcon = icon,
                onClick = { nav(Screen.Detail(kind)) },
            )
        }
    }
}

@Composable
private fun PlaylistCard(
    title: String,
    subtitle: String,
    songs: List<Song>,
    artVersion: Int,
    placeholderIcon: ImageVector,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenHorizontal),
        shape = AppShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Dimens.Space12,
                    top = Dimens.Space10,
                    bottom = Dimens.Space10,
                    end = Dimens.RowEndPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlaylistCollageArt(
                songs = songs,
                version = artVersion,
                px = 192,
                modifier = Modifier.size(Dimens.PlaylistCardArt),
                corner = Dimens.CornerSmall,
                placeholderIcon = placeholderIcon,
            )
            Spacer(Modifier.width(Dimens.Space14))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(Dimens.Space2))
                Text(
                    text = subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            trailing()
        }
    }
}

@Composable
private fun CollectionRowCard(
    title: String,
    subtitle: String,
    art: Song?,
    artVersion: Int,
    placeholderIcon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenHorizontal),
        shape = AppShapes.SmallCard,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.Space12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlbumArt(
                song = art,
                version = artVersion,
                px = 128,
                modifier = Modifier.size(Dimens.SongRowArt),
                corner = Dimens.CornerSmall,
                placeholderIcon = placeholderIcon,
            )
            Spacer(Modifier.width(Dimens.Space12))
            Column(Modifier.weight(1f)) {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(Dimens.Space2))
                Text(
                    text = subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Albums / Artists / Folders / Genres

@Composable
private fun AlbumsTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val albums by vm.albums.collectAsState()
    if (albums.isEmpty()) {
        EmptyState(
            text = "No albums yet.\nAlbums appear automatically from your music library.",
            icon = Icons.Default.Album,
        )
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = Dimens.GridMinCellWidth),
        contentPadding = PaddingValues(
            start = Dimens.ScreenHorizontal,
            end = Dimens.ScreenHorizontal,
            top = Dimens.Space4,
            bottom = LocalBottomContentPadding.current,
        ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "albums_hdr") {
            SectionHeader("All albums (${albums.size})", horizontalPadding = Dimens.ElevationNone)
        }
        items(albums, key = { it.id }) { a ->
            Surface(
                onClick = { nav(Screen.Detail("album", a.id.toString())) },
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    AlbumArt(
                        song = a.songs.first(),
                        version = artVersion,
                        px = 400,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        corner = Dimens.CornerLarge,
                        placeholderIconSize = Dimens.HeroIconSize,
                        placeholderIcon = Icons.Default.Album,
                    )
                    Column(Modifier.padding(horizontal = Dimens.Space12, vertical = Dimens.Space10)) {
                        Text(
                            text = a.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(Modifier.height(Dimens.Space2))
                        Text(
                            text = a.artist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtistsTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val artists by vm.artists.collectAsState()
    if (artists.isEmpty()) {
        EmptyState(
            text = "No artists yet.\nArtists appear automatically from your music library.",
            icon = Icons.Default.Person,
        )
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = Dimens.GridMinCellWidth),
        contentPadding = PaddingValues(
            start = Dimens.ScreenHorizontal,
            end = Dimens.ScreenHorizontal,
            top = Dimens.Space4,
            bottom = LocalBottomContentPadding.current,
        ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "artists_hdr") {
            SectionHeader("All artists (${artists.size})", horizontalPadding = Dimens.ElevationNone)
        }
        items(artists, key = { it.name }) { a ->
            Surface(
                onClick = { nav(Screen.Detail("artist", a.name)) },
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.Space12, vertical = Dimens.Space16),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AlbumArt(
                        song = a.songs.first(),
                        version = artVersion,
                        px = 256,
                        modifier = Modifier.size(Dimens.ArtistAvatarSize),
                        corner = Dimens.CircleClipRadius,
                        placeholderIconSize = Dimens.NoPermissionIconSize,
                        placeholderIcon = Icons.Default.Person,
                    )
                    Spacer(Modifier.height(Dimens.Space12))
                    Text(
                        text = a.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(Dimens.Space2))
                    Text(
                        text = "${a.songs.size} ${if (a.songs.size == 1) "song" else "songs"}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FoldersTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val folders by vm.folders.collectAsState()
    if (folders.isEmpty()) {
        EmptyState("No folders found.", icon = Icons.Default.Folder)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimens.Space4, bottom = LocalBottomContentPadding.current),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
    ) {
        item(key = "folders_hdr") { SectionHeader("All folders (${folders.size})") }
        items(folders, key = { it.path }) { f ->
            CollectionRowCard(
                title = f.name,
                subtitle = "${f.songs.size} ${if (f.songs.size == 1) "song" else "songs"} • ${f.path}",
                art = f.songs.first(),
                artVersion = artVersion,
                placeholderIcon = Icons.Default.Folder,
                onClick = { nav(Screen.Detail("folder", f.path)) },
            )
        }
    }
}

@Composable
private fun GenresTab(vm: PlayerViewModel, artVersion: Int, nav: (Screen) -> Unit) {
    val genres by vm.genres.collectAsState()
    if (genres.isEmpty()) {
        EmptyState("No genres found. Genres come from your files' tags.", icon = Icons.Default.MusicNote)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimens.Space4, bottom = LocalBottomContentPadding.current),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
    ) {
        item(key = "genres_hdr") { SectionHeader("All genres (${genres.size})") }
        items(genres, key = { it.name }) { g ->
            CollectionRowCard(
                title = g.name,
                subtitle = "${g.songs.size} ${if (g.songs.size == 1) "song" else "songs"}",
                art = g.songs.first(),
                artVersion = artVersion,
                placeholderIcon = Icons.Default.MusicNote,
                onClick = { nav(Screen.Detail("genre", g.name)) },
            )
        }
    }
}
