package com.example.mymusic.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import com.example.mymusic.formatDurationBrief
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val mainTabs = listOf("For you", "Songs", "Playlists", "Folders", "Albums", "Artists")

private val sortChoices = listOf(
    "title" to "Title",
    "artist" to "Artist",
    "album" to "Album",
    "added" to "Date added",
    "duration" to "Duration",
    "plays" to "Play count",
)

private fun cleanMetaArtist(raw: String): String {
    val t = raw.trim()
    return if (t.isBlank() || t.equals("<unknown>", true) || t.equals("none", true) || t.equals("null", true)) {
        "Unknown artist"
    } else t
}

@Composable
fun MainTabsScreen(
    vm: PlayerViewModel,
    ui: PlayerUi,
    artVersion: Int,
    dialogs: DialogState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    showRecapPill: Boolean,
    needsAttention: Boolean,
    onOpenDrawer: () -> Unit,
    nav: (Screen) -> Unit,
) {
    val pager = rememberPagerState(
        initialPage = selectedTab.coerceIn(0, mainTabs.lastIndex),
        pageCount = { mainTabs.size },
    )
    LaunchedEffect(selectedTab) {
        val target = selectedTab.coerceIn(0, mainTabs.lastIndex)
        if (pager.currentPage != target) {
            pager.animateScrollToPage(target)
        }
    }
    LaunchedEffect(pager.currentPage) {
        if (pager.currentPage != selectedTab) {
            onSelectTab(pager.currentPage)
        }
    }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        MainTopBar(
            showRecapPill = showRecapPill,
            needsAttention = needsAttention,
            onMenu = onOpenDrawer,
            onRecap = { nav(Screen.Recap) },
            onThemes = { nav(Screen.Themes) },
            onSearch = { nav(Screen.Search) },
            onSettings = { nav(Screen.Settings) },
        )
        ScrollableTabRow(
            selectedTabIndex = pager.currentPage,
            edgePadding = Dimens.ScreenHorizontal,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            divider = {},
            indicator = { positions ->
                if (pager.currentPage < positions.size) {
                    val pos = positions[pager.currentPage]
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(pos)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(Dimens.TabUnderlineWidth)
                                .height(Dimens.TabUnderlineHeight)
                                .clip(AppShapes.Pill)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            },
        ) {
            mainTabs.forEachIndexed { idx, label ->
                val isSelected = pager.currentPage == idx
                Tab(
                    selected = isSelected,
                    onClick = { scope.launch { pager.animateScrollToPage(idx) } },
                    text = {
                        Text(
                            text = label,
                            fontSize = if (isSelected) 24.sp else 20.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.onBackground.copy(alpha = Dimens.TabInactiveAlpha),
                            maxLines = 1,
                        )
                    },
                )
            }
        }
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { page ->
            when (page) {
                0 -> ForYouTab(vm, artVersion, nav)
                1 -> SongsTab(vm, ui, artVersion, dialogs)
                2 -> PlaylistsTab(vm, artVersion, dialogs, nav)
                3 -> FoldersTab(vm, artVersion, dialogs, nav)
                4 -> AlbumsTab(vm, artVersion, nav)
                else -> ArtistsTab(vm, artVersion, nav)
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
                    AlbumArt(s, artVersion, 256, Modifier.size(Dimens.CarouselArt), corner = Dimens.CornerSmall)
                    Spacer(Modifier.height(Dimens.Space6))
                    Text(
                        text = s.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = s.displayArtist(),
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
    val favSongs by vm.favSongs.collectAsState()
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

    val previewRecent = remember(recentPlayed, songs) {
        if (recentPlayed.isNotEmpty()) recentPlayed.take(3) else songs.take(3)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimens.Space8, bottom = LocalBottomContentPadding.current),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
    ) {
        // Recently Played header + 3 compact rows
        item(key = "fy_recent_hdr") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { nav(Screen.Detail("recent_played")) }
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recently Played",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.width(Dimens.Space4))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open recently played",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(previewRecent, key = { idx, s -> "fy_rec_${idx}_${s.id}" }) { idx, s ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val list = if (recentPlayed.isNotEmpty()) recentPlayed else songs
                        vm.play(list, idx)
                    }
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space6),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlbumArt(
                    song = s,
                    version = artVersion,
                    px = 140,
                    modifier = Modifier.size(Dimens.SongRowArt),
                    corner = Dimens.SongRowArtCorner,
                )
                Spacer(Modifier.width(Dimens.Space12))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = s.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = s.displayArtist(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LabeledIconButton(
                    label = "Play",
                    onClick = {
                        val list = if (recentPlayed.isNotEmpty()) recentPlayed else songs
                        vm.play(list, idx)
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play ${s.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Equal-width Shuffle and Play pills
        item(key = "fy_shuffle_play") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
            ) {
                Surface(
                    onClick = { vm.playShuffled(songs) },
                    modifier = Modifier.weight(1f).height(Dimens.SongsPillHeight),
                    shape = AppShapes.Pill,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Row(
                        Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Shuffle, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(Dimens.Space8))
                        Text("Shuffle", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    }
                }
                Surface(
                    onClick = { vm.play(songs, 0) },
                    modifier = Modifier.weight(1f).height(Dimens.SongsPillHeight),
                    shape = AppShapes.Pill,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Row(
                        Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(Dimens.Space8))
                        Text("Play", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    }
                }
            }
        }

        // Music Recap + Red "New" badge + gradient card + top 3 gold ranked songs
        item(key = "fy_recap_hdr") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { nav(Screen.Recap) }
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Music Recap",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.width(Dimens.Space8))
                Surface(
                    shape = AppShapes.Pill,
                    color = AppColors.AlertBadgeRed,
                    contentColor = AppColors.OnOverlay,
                ) {
                    Text(
                        text = "New",
                        modifier = Modifier.padding(horizontal = Dimens.Space8, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                    )
                }
                Spacer(Modifier.width(Dimens.Space4))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open monthly recap",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "fy_recap_card") {
            val monthUpper = recap.label.substringBeforeLast(" ").uppercase()
            val yearLabel = recap.label.substringAfterLast(" ")
            val recapSongs = remember(recap.topSongs) { recap.topSongs.take(3) }
            val playableTop = remember(recapSongs) { recapSongs.mapNotNull { it.song } }

            Surface(
                onClick = { nav(Screen.Recap) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space6),
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(AppColors.RecapGradientStart, AppColors.RecapGradientEnd),
                                ),
                            )
                            .padding(horizontal = Dimens.Space20, vertical = Dimens.Space20),
                    ) {
                        Text(
                            text = yearLabel,
                            modifier = Modifier.align(Alignment.TopStart),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                            color = AppColors.OnOverlay.copy(alpha = 0.22f),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dimens.Space16),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "$monthUpper ✨",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AppColors.OnOverlay,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val (recapPlayMod, triggerRecapPlay) = rememberButtonLabelAnchor("Play top songs")
                            Box(
                                modifier = Modifier.size(48.dp).then(recapPlayMod),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    onClick = {
                                        triggerRecapPlay()
                                        if (playableTop.isNotEmpty()) vm.play(playableTop, 0)
                                        else nav(Screen.Recap)
                                    },
                                    modifier = Modifier.size(44.dp),
                                    shape = AppShapes.Pill,
                                    color = AppColors.OnOverlay.copy(alpha = 0.26f),
                                    contentColor = AppColors.OnOverlay,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play monthly top songs")
                                    }
                                }
                            }
                        }
                    }

                    if (recapSongs.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.Space16, vertical = Dimens.Space12),
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space10),
                        ) {
                            recapSongs.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val s = entry.song
                                            if (s != null) vm.play(playableTop, playableTop.indexOfFirst { it.id == s.id }.coerceAtLeast(0))
                                            else nav(Screen.Recap)
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        modifier = Modifier.width(Dimens.Space24),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = AppColors.GoldRank,
                                    )
                                    AlbumArt(
                                        song = entry.song,
                                        version = artVersion,
                                        px = 128,
                                        modifier = Modifier.size(Dimens.RecapSongArt),
                                        corner = Dimens.Space10,
                                    )
                                    Spacer(Modifier.width(Dimens.Space12))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title.ifBlank { entry.song?.title ?: "Track" },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            text = cleanMetaArtist(entry.artist.ifBlank { entry.song?.displayArtist() ?: "" }),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Start listening this month to build your top 3 chart.",
                            modifier = Modifier.padding(Dimens.Space16),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Horizontal rows: Most played, Recently added, Favorites
        songSection("Most played", mostPlayed, "most_played", artVersion, vm, nav)
        songSection("Recently added", recentAdded, "recent_added", artVersion, vm, nav)
        songSection("Favorites", favSongs, "fav", artVersion, vm, nav)

        // Listening badges card
        item(key = "fy_badges_card") {
            val unlockedCount = badges.count { it.unlocked }
            Surface(
                onClick = { nav(Screen.Badges) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12),
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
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
                        Text("Listening badges", style = MaterialTheme.typography.titleMedium)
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
    }
}

// ---------------------------------------------------------------- Songs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SongsTab(vm: PlayerViewModel, ui: PlayerUi, artVersion: Int, dialogs: DialogState) {
    val songs by vm.songs.collectAsState()
    val favs by vm.favorites.collectAsState()
    val settings by vm.settings.collectAsState()
    val plays by vm.store.plays.collectAsState()

    var scanning by remember { mutableStateOf(songs.isEmpty()) }
    LaunchedEffect(songs.isEmpty()) {
        if (songs.isNotEmpty()) scanning = false
        else {
            delay(800L)
            scanning = false
        }
    }

    var showSortSheet by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var confirmDeleteTargets by remember { mutableStateOf<List<Song>?>(null) }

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

    val displayedSongs = remember(songs, settings.sortKey, settings.sortAsc, plays) {
        if (settings.sortKey == "plays") {
            val base = songs.sortedBy { plays[it.id] ?: 0L }
            if (settings.sortAsc) base else base.reversed()
        } else {
            songs
        }
    }

    val listState = rememberLazyListState()
    val selectedList = remember(displayedSongs, selectedIds) {
        displayedSongs.filter { it.id in selectedIds }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            SongList(
                songs = displayedSongs,
                current = ui.current,
                artVersion = artVersion,
                favorites = favs,
                isPlaying = ui.isPlaying,
                state = listState,
                selectionMode = selectionMode,
                selectedIds = selectedIds,
                onLongClick = { s ->
                    if (!selectionMode) {
                        selectionMode = true
                        selectedIds = setOf(s.id)
                    }
                },
                header = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ScreenHorizontal),
                    ) {
                        if (selectionMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.Space6),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LabeledIconButton(
                                    label = "Close",
                                    onClick = {
                                        selectionMode = false
                                        selectedIds = emptySet()
                                    },
                                ) {
                                    Icon(Icons.Default.Close, "Exit selection")
                                }
                                Text(
                                    text = "${selectedIds.size} selected",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                TextButton(
                                    onClick = {
                                        selectedIds = if (selectedIds.size == displayedSongs.size) {
                                            emptySet()
                                        } else {
                                            displayedSongs.map { it.id }.toSet()
                                        }
                                    },
                                ) {
                                    Icon(Icons.Default.SelectAll, null, modifier = Modifier.size(Dimens.SmallIconSize))
                                    Spacer(Modifier.width(Dimens.Space4))
                                    Text(if (selectedIds.size == displayedSongs.size) "Clear all" else "Select all")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = Dimens.Space6, bottom = Dimens.Space4),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${displayedSongs.size} Songs",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                LabeledIconButton(label = "Sort", onClick = { showSortSheet = true }) {
                                    Icon(Icons.Default.SwapVert, contentDescription = "Sort songs")
                                }
                                LabeledIconButton(
                                    label = "Select",
                                    onClick = {
                                        selectionMode = true
                                        selectedIds = emptySet()
                                    },
                                ) {
                                    Icon(Icons.Default.Checklist, contentDescription = "Select songs")
                                }
                            }
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Dimens.Space4),
                            ) {
                                val visualHeight = Dimens.SongsPillHeight * 0.60f // ~33.6dp (40% smaller height)
                                val pillWidth = (((maxWidth - Dimens.Space12) / 2f) * 0.60f).coerceAtLeast(98.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    SongsActionMiniPill(
                                        text = "Shuffle",
                                        icon = Icons.Default.Shuffle,
                                        width = pillWidth,
                                        height = visualHeight,
                                        onClick = { vm.playShuffled(displayedSongs) },
                                    )
                                    SongsActionMiniPill(
                                        text = "Play",
                                        icon = Icons.Default.PlayArrow,
                                        width = pillWidth,
                                        height = visualHeight,
                                        onClick = { vm.play(displayedSongs, 0) },
                                    )
                                }
                            }
                        }
                    }
                },
                onPlay = { idx ->
                    if (selectionMode) {
                        val id = displayedSongs[idx].id
                        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
                    } else {
                        vm.play(displayedSongs, idx)
                    }
                },
                onMore = { s ->
                    if (!selectionMode) dialogs.more(s)
                },
            )

            FastScroller(
                listState = listState,
                itemCount = displayedSongs.size,
                headerItems = 1,
                letterForIndex = { idx ->
                    val s = displayedSongs.getOrNull(idx)
                    val src = when (settings.sortKey) {
                        "artist" -> s?.displayArtist()
                        "album" -> s?.displayAlbum()
                        else -> s?.title
                    }.orEmpty().trim()
                    val first = src.firstOrNull()?.uppercaseChar()
                    if (first != null && first in 'A'..'Z') first.toString() else "#"
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = 120.dp, bottom = LocalBottomContentPadding.current, end = Dimens.Space2),
            )
        }

        if (selectionMode) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = (LocalBottomContentPadding.current - Dimens.Space16).coerceAtLeast(0.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = Dimens.Space8, vertical = Dimens.Space8),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
                ) {
                    SelectionActionBtn(
                        icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                        label = "Play next",
                        enabled = selectedList.isNotEmpty(),
                    ) {
                        selectedList.asReversed().forEach { vm.playNext(it) }
                        selectionMode = false
                        selectedIds = emptySet()
                    }
                    SelectionActionBtn(
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        label = "Add to queue",
                        enabled = selectedList.isNotEmpty(),
                    ) {
                        selectedList.forEach { vm.addToQueue(it) }
                        selectionMode = false
                        selectedIds = emptySet()
                    }
                    SelectionActionBtn(
                        icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                        label = "Playlist",
                        enabled = selectedList.isNotEmpty(),
                    ) {
                        dialogs.addTo = selectedList
                        selectionMode = false
                        selectedIds = emptySet()
                    }
                    SelectionActionBtn(
                        icon = Icons.Default.VisibilityOff,
                        label = "Hide",
                        enabled = selectedList.isNotEmpty(),
                    ) {
                        selectedList.forEach { vm.hide(it) }
                        selectionMode = false
                        selectedIds = emptySet()
                    }
                    SelectionActionBtn(
                        icon = Icons.Default.Delete,
                        label = "Delete",
                        enabled = selectedList.isNotEmpty(),
                        tint = MaterialTheme.colorScheme.error,
                    ) {
                        confirmDeleteTargets = selectedList
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            sheetState = sheetState,
            shape = AppShapes.BottomSheet,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.Space24),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space8),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Sort songs by", style = MaterialTheme.typography.titleLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (settings.sortAsc) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(Dimens.SmallIconSize),
                        )
                        Spacer(Modifier.width(Dimens.Space4))
                        Text(if (settings.sortAsc) "Asc" else "Desc", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(Dimens.Space6))
                        Switch(
                            checked = settings.sortAsc,
                            onCheckedChange = { asc -> vm.updateSettings { it.copy(sortAsc = asc) } },
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                sortChoices.forEach { (key, label) ->
                    val selected = settings.sortKey == key
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                vm.updateSettings { it.copy(sortKey = key) }
                                showSortSheet = false
                            }
                            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space10),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected, onClick = {
                            vm.updateSettings { it.copy(sortKey = key) }
                            showSortSheet = false
                        })
                        Spacer(Modifier.width(Dimens.Space10))
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    confirmDeleteTargets?.let { targets ->
        AlertDialog(
            onDismissRequest = { confirmDeleteTargets = null },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Delete ${targets.size} songs?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "These audio files will be permanently deleted from your device.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                PillButton(
                    onClick = {
                        confirmDeleteTargets = null
                        selectionMode = false
                        selectedIds = emptySet()
                        vm.requestDelete(targets)
                    },
                    text = "Delete",
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteTargets = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SelectionActionBtn(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(AppShapes.SmallCard)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = Dimens.Space12, vertical = Dimens.Space6),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) tint else tint.copy(alpha = Dimens.AlphaSecondary),
            modifier = Modifier.size(Dimens.MediumIconSize),
        )
        Spacer(Modifier.height(Dimens.Space2))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) tint else tint.copy(alpha = Dimens.AlphaSecondary),
            maxLines = 1,
        )
    }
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
        // Smart playlists FIRST
        item(key = "smart_playlists_hdr") {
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
            val meta = if (count == 0) "0 songs" else "$count ${if (count == 1) "song" else "songs"} • ${fmtTotal(list)}"
            PlaylistCard(
                title = name,
                subtitle = meta,
                songs = list,
                artVersion = artVersion,
                placeholderIcon = icon,
                customCoverKey = "smart:$kind",
                onClick = { nav(Screen.Detail(kind)) },
                trailing = {
                    LabeledIconButton(label = "More", onClick = { dialogs.smartPlaylistMenu = kind to name }) {
                        Icon(Icons.Default.MoreVert, "More")
                    }
                },
            )
        }

        // User playlists + New playlist button
        item(key = "your_playlists_hdr") {
            Spacer(Modifier.height(Dimens.Space4))
            SectionHeader("Your playlists (${playlists.size})")
        }
        item(key = "new_playlist_btn") {
            PillButton(
                onClick = { dialogs.newPlaylistWith = emptyList() },
                text = "New playlist",
                icon = Icons.Default.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space4),
            )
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
                val meta = if (count == 0) "0 songs" else "$count ${if (count == 1) "song" else "songs"} • ${fmtTotal(resolved)}"
                PlaylistCard(
                    title = p.name,
                    subtitle = meta,
                    songs = resolved,
                    artVersion = artVersion,
                    placeholderIcon = Icons.AutoMirrored.Filled.QueueMusic,
                    customCoverKey = "playlist:${p.id}",
                    onClick = { nav(Screen.Detail("playlist", p.id.toString())) },
                    trailing = {
                        LabeledIconButton(label = "More", onClick = { dialogs.playlistMenu = p }) {
                            Icon(Icons.Default.MoreVert, "More")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SongsActionMiniPill(
    text: String,
    icon: ImageVector,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .heightIn(min = 48.dp)
            .clip(AppShapes.Pill)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .width(width)
                .height(height),
            shape = AppShapes.Pill,
            color = AppColors.WhiteButtonSurface,
            contentColor = AppColors.WhiteButtonContent,
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = Dimens.Space8),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppColors.WhiteButtonContent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(Dimens.Space6))
                Text(
                    text = text,
                    color = AppColors.WhiteButtonContent,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                )
            }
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
    customCoverKey: String? = null,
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
                customCoverKey = customCoverKey,
            )
            Spacer(Modifier.width(Dimens.Space14))
            Column(Modifier.weight(1f)) {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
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
    customCoverKey: String? = null,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = {},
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
                .padding(
                    start = Dimens.Space12,
                    top = Dimens.Space12,
                    bottom = Dimens.Space12,
                    end = Dimens.RowEndPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlbumArt(
                song = art,
                version = artVersion,
                px = 128,
                modifier = Modifier.size(Dimens.SongRowArt),
                corner = Dimens.SongRowArtCorner,
                placeholderIcon = placeholderIcon,
                customCoverKey = customCoverKey,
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
            trailing()
        }
    }
}

// ---------------------------------------------------------------- Folders / Albums / Artists

@Composable
private fun FoldersTab(vm: PlayerViewModel, artVersion: Int, dialogs: DialogState, nav: (Screen) -> Unit) {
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
                subtitle = "${f.songs.size} ${if (f.songs.size == 1) "song" else "songs"} • ${f.path.ifBlank { "Internal storage" }}",
                art = f.songs.first(),
                artVersion = artVersion,
                placeholderIcon = Icons.Default.Folder,
                customCoverKey = "folder:${f.path}",
                onClick = { nav(Screen.Detail("folder", f.path)) },
                trailing = {
                    LabeledIconButton(label = "More", onClick = { dialogs.folderMenu = f }) {
                        Icon(Icons.Default.MoreVert, "More")
                    }
                },
            )
        }
    }
}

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
            val albumTitle = a.songs.firstOrNull()?.displayAlbum() ?: a.name
            val artistLabel = a.songs.firstOrNull()?.displayArtist() ?: cleanMetaArtist(a.artist)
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
                        Text(albumTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(Dimens.Space2))
                        Text(
                            text = artistLabel,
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
                        text = cleanMetaArtist(a.name),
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
