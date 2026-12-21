package com.example.mymusic.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import org.json.JSONArray

private const val SEARCH_PREFS = "search_history"
private const val KEY_RECENT = "recent_queries"
private const val MAX_RECENT = 8

private enum class SearchFilter(val label: String) {
    All("All"),
    Songs("Songs"),
    Albums("Albums"),
    Artists("Artists"),
}

private fun loadRecentSearches(ctx: Context): List<String> {
    val raw = ctx.getSharedPreferences(SEARCH_PREFS, Context.MODE_PRIVATE).getString(KEY_RECENT, null)
        ?: return emptyList()
    return runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }.getOrDefault(emptyList())
}

private fun saveRecentSearches(ctx: Context, items: List<String>) {
    val arr = JSONArray()
    items.take(MAX_RECENT).forEach { arr.put(it) }
    ctx.getSharedPreferences(SEARCH_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_RECENT, arr.toString())
        .apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(vm: PlayerViewModel, ui: PlayerUi, artVersion: Int, onBack: () -> Unit) {
    var menuIndex by remember { mutableStateOf<Int?>(null) }
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var expectedIdx by remember { mutableStateOf<Int?>(null) }
    var rowHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val defaultRowPx = with(density) { 74.dp.toPx() }
    val listState = rememberLazyListState()

    val keyedQueue = remember(ui.queue) {
        val counts = HashMap<Long, Int>()
        ui.queue.map { s ->
            val occ = counts.getOrDefault(s.id, 0)
            counts[s.id] = occ + 1
            "${s.id}:$occ" to s
        }
    }
    val currentKeyedQueue by rememberUpdatedState(keyedQueue)
    val currentQueueSize by rememberUpdatedState(ui.queue.size)

    Column(Modifier.fillMaxSize()) {
        TopBar("Queue (${ui.queue.size})", onBack) {
            TextButton(
                onClick = vm::clearQueue,
                enabled = ui.queue.isNotEmpty(),
            ) {
                Text(
                    text = "Clear queue",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ui.queue.isNotEmpty()) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Dimens.AlphaSecondary),
                )
            }
        }
        if (ui.queue.isEmpty()) {
            EmptyState(
                text = "Your queue is empty.\nPlay a song, album, or playlist to fill it up.",
                icon = Icons.AutoMirrored.Filled.QueueMusic,
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Dimens.ScreenHorizontal,
                    end = Dimens.ScreenHorizontal,
                    top = Dimens.Space4,
                    bottom = LocalBottomContentPadding.current,
                ),
                verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
            ) {
                item(key = "queue_hdr", contentType = "header") {
                    SectionHeader(
                        title = "Playing next (${ui.queue.size})",
                        horizontalPadding = Dimens.ElevationNone,
                    )
                }
                itemsIndexed(
                    items = keyedQueue,
                    key = { _, pair -> pair.first },
                    contentType = { _, _ -> "queue_song" },
                ) { i, (rowKey, s) ->
                    val isCurrent = i == ui.index
                    val isDragging = draggingKey == rowKey
                    val liveIndex by rememberUpdatedState(i)
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                vm.removeFromQueue(liveIndex)
                                true
                            } else {
                                false
                            }
                        },
                    )
                    val itemModifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) dragOffsetY else 0f
                            val scale = if (isDragging) 1.02f else 1f
                            scaleX = scale
                            scaleY = scale
                            shadowElevation = if (isDragging) 14f else 0f
                        }
                        .onSizeChanged { size ->
                            if (size.height > 0 && rowHeightPx == 0) rowHeightPx = size.height
                        }

                    SwipeToDismissBox(
                        state = dismissState,
                        modifier = itemModifier,
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = true,
                        backgroundContent = {
                            val showRemove = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart ||
                                dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(AppShapes.SmallCard)
                                    .background(
                                        if (showRemove) MaterialTheme.colorScheme.errorContainer
                                        else Color.Transparent,
                                    )
                                    .padding(horizontal = Dimens.Space20),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                if (showRemove) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove",
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                        Spacer(Modifier.width(Dimens.Space6))
                                        Text(
                                            text = "Remove",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                }
                            }
                        },
                    ) {
                        Surface(
                            shape = AppShapes.SmallCard,
                            color = if (isCurrent) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                width = if (isCurrent) Dimens.Space2 else Dimens.BorderHairline,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            SongRow(
                                song = s,
                                playing = isCurrent,
                                isAudioPlaying = isCurrent && ui.isPlaying,
                                artVersion = artVersion,
                                subtitle = if (isCurrent) "Now playing • ${s.artist}" else s.artist,
                                onClick = { vm.playQueueIndex(liveIndex) },
                                onMore = { menuIndex = liveIndex },
                                trailing = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LabeledIconButton(label = "More", onClick = { menuIndex = liveIndex }) {
                                            Icon(Icons.Default.MoreVert, "More")
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(Dimens.DragHandleTouchSize)
                                                .pointerInput(rowKey) {
                                                    detectVerticalDragGestures(
                                                        onDragStart = {
                                                            draggingKey = rowKey
                                                            dragOffsetY = 0f
                                                            expectedIdx = null
                                                        },
                                                        onDragEnd = {
                                                            draggingKey = null
                                                            dragOffsetY = 0f
                                                            expectedIdx = null
                                                        },
                                                        onDragCancel = {
                                                            draggingKey = null
                                                            dragOffsetY = 0f
                                                            expectedIdx = null
                                                        },
                                                        onVerticalDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragOffsetY += dragAmount
                                                            val step = (if (rowHeightPx > 0) rowHeightPx.toFloat() else defaultRowPx)
                                                                .coerceAtLeast(1f)
                                                            val curIdx = currentKeyedQueue.indexOfFirst { it.first == rowKey }
                                                            if (curIdx >= 0) {
                                                                if (expectedIdx != null && curIdx == expectedIdx) {
                                                                    expectedIdx = null
                                                                }
                                                                if (expectedIdx == null) {
                                                                    if (dragOffsetY >= step * 0.65f && curIdx < currentQueueSize - 1) {
                                                                        val next = curIdx + 1
                                                                        expectedIdx = next
                                                                        dragOffsetY -= step
                                                                        vm.moveInQueue(curIdx, next)
                                                                    } else if (dragOffsetY <= -step * 0.65f && curIdx > 0) {
                                                                        val next = curIdx - 1
                                                                        expectedIdx = next
                                                                        dragOffsetY += step
                                                                        vm.moveInQueue(curIdx, next)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    )
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DragHandle,
                                                contentDescription = "Drag to reorder",
                                                tint = if (isDragging) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    val activeIdx = menuIndex?.takeIf { it in ui.queue.indices }
    if (activeIdx != null) {
        val song = ui.queue[activeIdx]
        val close = { menuIndex = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val canMoveUp = activeIdx > 0
        val canMoveDown = activeIdx < ui.queue.lastIndex
        ModalBottomSheet(
            onDismissRequest = close,
            sheetState = sheetState,
            shape = AppShapes.BottomSheet,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = Dimens.ScreenHorizontal, end = Dimens.Space8, bottom = Dimens.Space12),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AlbumArt(song, artVersion, 128, Modifier.size(Dimens.MiniPlayerArt), corner = Dimens.CornerSmall)
                    Spacer(Modifier.width(Dimens.Space12))
                    Column(Modifier.weight(1f)) {
                        Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = song.artist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = close) { Text("Close") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.Space8),
                ) {
                    SheetActionRow(icon = Icons.Default.ArrowUpward, label = "Move up", enabled = canMoveUp) {
                        vm.moveInQueue(activeIdx, activeIdx - 1)
                        close()
                    }
                    SheetActionRow(icon = Icons.Default.ArrowDownward, label = "Move down", enabled = canMoveDown) {
                        vm.moveInQueue(activeIdx, activeIdx + 1)
                        close()
                    }
                    SheetActionRow(icon = Icons.Default.RemoveCircleOutline, label = "Remove from queue", destructive = true) {
                        vm.removeFromQueue(activeIdx)
                        close()
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    vm: PlayerViewModel,
    ui: PlayerUi,
    artVersion: Int,
    dialogs: DialogState,
    nav: (Screen) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val ctx = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    var q by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SearchFilter.All) }
    var recent by remember { mutableStateOf(loadRecentSearches(ctx)) }

    val songs by vm.songs.collectAsState()
    val albums by vm.albums.collectAsState()
    val artists by vm.artists.collectAsState()
    val playlists by vm.playlists.collectAsState()
    val favs by vm.favorites.collectAsState()
    val songsById = remember(songs) { songs.associateBy { it.id } }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    fun recordRecent(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        val updated = (listOf(trimmed) + recent.filterNot { it.equals(trimmed, ignoreCase = true) }).take(MAX_RECENT)
        recent = updated
        saveRecentSearches(ctx, updated)
    }

    fun removeRecent(item: String) {
        val updated = recent.filterNot { it == item }
        recent = updated
        saveRecentSearches(ctx, updated)
    }

    fun clearRecents() {
        recent = emptyList()
        saveRecentSearches(ctx, emptyList())
    }

    val term = q.trim()
    val allSongs = if (term.isEmpty()) emptyList() else songs.filter {
        it.title.contains(term, true) || it.artist.contains(term, true) || it.album.contains(term, true)
    }.take(60)
    val allAlbums = if (term.isEmpty()) emptyList() else albums.filter {
        it.name.contains(term, true) || it.artist.contains(term, true)
    }.take(20)
    val allArtists = if (term.isEmpty()) emptyList() else artists.filter {
        it.name.contains(term, true)
    }.take(20)
    val allPlaylists = if (term.isEmpty()) emptyList() else playlists.filter {
        it.name.contains(term, true)
    }.take(10)

    val ms = if (filter == SearchFilter.All || filter == SearchFilter.Songs) allSongs else emptyList()
    val ma = if (filter == SearchFilter.All || filter == SearchFilter.Albums) allAlbums else emptyList()
    val mr = if (filter == SearchFilter.All || filter == SearchFilter.Artists) allArtists else emptyList()
    val mp = if (filter == SearchFilter.All) allPlaylists else emptyList()
    val hasResults = ms.isNotEmpty() || ma.isNotEmpty() || mr.isNotEmpty() || mp.isNotEmpty()

    Column(Modifier.fillMaxSize()) {
        TopBar("Search", onBack, largeTitle = onBack == null)
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
            singleLine = true,
            shape = AppShapes.Pill,
            leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon = {
                if (q.isNotEmpty()) {
                    LabeledIconButton(label = "Clear", onClick = { q = "" }) {
                        Icon(Icons.Default.Close, "Clear search")
                    }
                }
            },
            placeholder = {
                Text(
                    text = "Search songs, albums, artists…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    recordRecent(q)
                    keyboard?.hide()
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space6)
                .focusRequester(focus),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space4),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
        ) {
            SearchFilter.entries.forEach { f ->
                val selected = filter == f
                FilterChip(
                    selected = selected,
                    onClick = { filter = f },
                    shape = AppShapes.Pill,
                    label = { Text(f.label, style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }
        }
        when {
            term.isEmpty() -> {
                if (recent.isEmpty()) {
                    EmptyState(
                        text = "Search songs, albums, artists, and playlists\nstored on your device.",
                        icon = Icons.Default.Search,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = LocalBottomContentPadding.current),
                    ) {
                        item(key = "recent_hdr") {
                            SectionHeader(
                                title = "Recent searches",
                                actionLabel = "Clear",
                                onAction = ::clearRecents,
                            )
                        }
                        items(recent, key = { "rec_$it" }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        q = item
                                        recordRecent(item)
                                        keyboard?.hide()
                                    }
                                    .padding(
                                        start = Dimens.ScreenHorizontal,
                                        end = Dimens.Space8,
                                        top = Dimens.Space4,
                                        bottom = Dimens.Space4,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(Dimens.MediumIconSize),
                                )
                                Spacer(Modifier.width(Dimens.Space14))
                                Text(
                                    text = item,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                LabeledIconButton(label = "Remove", onClick = { removeRecent(item) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove recent search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(Dimens.SmallIconSize),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            !hasResults -> {
                val hint = if (filter == SearchFilter.All) "Try a different keyword."
                else "Try another keyword or switch filter to All."
                EmptyState(
                    text = "No results for “$term”.\n$hint",
                    icon = Icons.Default.SearchOff,
                    actionLabel = if (filter != SearchFilter.All) "Show all" else "Clear search",
                    onAction = {
                        if (filter != SearchFilter.All) filter = SearchFilter.All else q = ""
                    },
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = LocalBottomContentPadding.current),
                ) {
                    if (mr.isNotEmpty()) {
                        item(key = "hdr_artists") { SectionHeader("Artists (${mr.size})") }
                        items(mr, key = { "ar_" + it.name }) { a ->
                            SearchResultRow(
                                title = a.name,
                                subtitle = "${a.songs.size} ${if (a.songs.size == 1) "song" else "songs"}",
                                art = a.songs.firstOrNull(),
                                artVersion = artVersion,
                                corner = Dimens.CircleClipRadius,
                                placeholderIcon = Icons.Default.Person,
                                onClick = {
                                    recordRecent(term)
                                    nav(Screen.Detail("artist", a.name))
                                },
                            )
                        }
                    }
                    if (ma.isNotEmpty()) {
                        item(key = "hdr_albums") { SectionHeader("Albums (${ma.size})") }
                        items(ma, key = { "al_" + it.id }) { a ->
                            SearchResultRow(
                                title = a.name,
                                subtitle = a.artist,
                                art = a.songs.firstOrNull(),
                                artVersion = artVersion,
                                corner = Dimens.CornerSmall,
                                placeholderIcon = Icons.Default.Album,
                                onClick = {
                                    recordRecent(term)
                                    nav(Screen.Detail("album", a.id.toString()))
                                },
                            )
                        }
                    }
                    if (mp.isNotEmpty()) {
                        item(key = "hdr_playlists") { SectionHeader("Playlists (${mp.size})") }
                        items(mp, key = { "pl_" + it.id }) { p ->
                            val resolved = p.songIds.mapNotNull { songsById[it] }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        recordRecent(term)
                                        nav(Screen.Detail("playlist", p.id.toString()))
                                    }
                                    .padding(horizontal = Dimens.RowHorizontal, vertical = Dimens.Space8),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PlaylistCollageArt(
                                    songs = resolved,
                                    version = artVersion,
                                    px = 128,
                                    modifier = Modifier.size(Dimens.SearchThumbSize),
                                    corner = Dimens.CornerSmall,
                                    placeholderIcon = Icons.AutoMirrored.Filled.QueueMusic,
                                )
                                Spacer(Modifier.width(Dimens.Space12))
                                Column(Modifier.weight(1f)) {
                                    Text(p.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "${resolved.size} ${if (resolved.size == 1) "song" else "songs"}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    if (ms.isNotEmpty()) {
                        item(key = "hdr_songs") { SectionHeader("Songs (${ms.size})") }
                        itemsIndexed(ms, key = { _, s -> "s_" + s.id }) { i, s ->
                            val isCurrent = s.id == ui.current?.id
                            SongRow(
                                song = s,
                                playing = isCurrent,
                                isAudioPlaying = isCurrent && ui.isPlaying,
                                artVersion = artVersion,
                                favorite = s.id in favs,
                                onClick = {
                                    recordRecent(term)
                                    vm.play(ms, i)
                                },
                                onMore = { dialogs.more(s) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    title: String,
    subtitle: String,
    art: Song?,
    artVersion: Int,
    corner: androidx.compose.ui.unit.Dp,
    placeholderIcon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.RowHorizontal, vertical = Dimens.Space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlbumArt(
            song = art,
            version = artVersion,
            px = 128,
            modifier = Modifier.size(Dimens.SearchThumbSize),
            corner = corner,
            placeholderIcon = placeholderIcon,
        )
        Spacer(Modifier.width(Dimens.Space12))
        Column(Modifier.weight(1f)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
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
