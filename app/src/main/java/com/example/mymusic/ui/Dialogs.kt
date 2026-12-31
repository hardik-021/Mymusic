package com.example.mymusic.ui

import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import com.example.mymusic.TagEdit
import com.example.mymusic.TagWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class MenuAction(val icon: ImageVector, val label: String, val run: () -> Unit)

/** Renders every dialog and bottom sheet that can be opened from any screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogsHost(vm: PlayerViewModel, dialogs: DialogState, nav: (Screen) -> Unit) {
    val ctx = LocalContext.current
    val playlists by vm.playlists.collectAsState()
    val favs by vm.favorites.collectAsState()
    val songs by vm.songs.collectAsState()
    val artVersion by vm.artVersion.collectAsState()

    // --- image picker for song / folder / playlist cover ---
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) dialogs.cropImageUri = uri else dialogs.cropTarget = null
    }
    LaunchedEffect(dialogs.pickRequest) {
        if (dialogs.pickRequest > 0) picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // --- WRITE_SETTINGS permission flow for "Set as ringtone" ---
    var pendingRingtone by remember { mutableStateOf<Song?>(null) }
    var awaitingRingtone by remember { mutableStateOf<Song?>(null) }
    var ringtoneDone by remember { mutableStateOf<Song?>(null) }
    LaunchedEffect(Unit) {
        vm.status.collect { msg ->
            val target = awaitingRingtone
            if (target != null && msg == "Ringtone set to ${target.title}") {
                awaitingRingtone = null
                ringtoneDone = target
            } else if (target != null && msg.startsWith("Couldn't set")) {
                awaitingRingtone = null
            }
        }
    }
    val writeSettingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val target = pendingRingtone
        pendingRingtone = null
        if (target != null) {
            if (Settings.System.canWrite(ctx)) {
                awaitingRingtone = target
                vm.setAsRingtone(target)
            } else {
                vm.notify("Permission not granted — ringtone unchanged")
            }
        }
    }
    LaunchedEffect(dialogs.ringtoneTrigger) {
        val song = dialogs.ringtoneTrigger?.first ?: return@LaunchedEffect
        if (Settings.System.canWrite(ctx)) {
            awaitingRingtone = song
            vm.setAsRingtone(song)
        } else {
            dialogs.ringtonePrompt = song
        }
    }

    // --- song actions bottom sheet ---
    dialogs.menuSong?.let { song ->
        val close = { dialogs.menuSong = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val actions = buildList {
            add(MenuAction(Icons.Default.PlayArrow, "Play next") { vm.playNext(song) })
            add(MenuAction(Icons.AutoMirrored.Filled.QueueMusic, "Add to queue") { vm.addToQueue(song) })
            add(MenuAction(Icons.AutoMirrored.Filled.PlaylistAdd, "Add to playlist") { dialogs.addTo = listOf(song) })
            if (song.id in favs) add(MenuAction(Icons.Default.FavoriteBorder, "Remove from favorites") { vm.toggleFavorite(song.id) })
            else add(MenuAction(Icons.Default.Favorite, "Add to favorites") { vm.toggleFavorite(song.id) })
            dialogs.menuPlaylistId?.let { pid ->
                add(MenuAction(Icons.Default.RemoveCircleOutline, "Remove from this playlist") { vm.removeFromPlaylist(pid, song) })
            }
            add(MenuAction(Icons.Default.Album, "Go to album") { nav(Screen.Detail("album", song.albumId.toString())) })
            add(MenuAction(Icons.Default.Person, "Go to artist") { nav(Screen.Detail("artist", song.artist)) })
            add(MenuAction(Icons.Default.Image, "Change cover") { dialogs.startCover(song) })
            add(MenuAction(Icons.Default.Edit, "Edit tags") { dialogs.tagEdit = song })
            add(MenuAction(Icons.Default.NotificationsActive, "Set as ringtone") {
                dialogs.triggerRingtone(song)
            })
            add(MenuAction(Icons.Default.Info, "Song info") { dialogs.info = song })
            add(MenuAction(Icons.Default.Share, "Share") {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "audio/*"
                    putExtra(Intent.EXTRA_STREAM, song.uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                ctx.startActivity(Intent.createChooser(send, "Share song").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            })
            add(MenuAction(Icons.Default.VisibilityOff, "Hide song") { vm.hide(song) })
            add(MenuAction(Icons.Default.Delete, "Delete from device") { vm.requestDelete(listOf(song)) })
        }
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
                        .padding(
                            start = Dimens.ScreenHorizontal,
                            end = Dimens.Space8,
                            bottom = Dimens.Space12,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AlbumArt(song, artVersion, 128, Modifier.size(Dimens.MiniPlayerArt), corner = Dimens.CornerSmall)
                    Spacer(Modifier.width(Dimens.Space12))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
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
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = Dimens.Space8),
                ) {
                    actions.forEach { a ->
                        SheetActionRow(icon = a.icon, label = a.label) { close(); a.run() }
                    }
                }
            }
        }
    }

    dialogs.ringtonePrompt?.let { target ->
        AlertDialog(
            onDismissRequest = { dialogs.ringtonePrompt = null },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            icon = {
                Box(
                    modifier = Modifier
                        .size(Dimens.BadgeIconBox)
                        .clip(AppShapes.Pill)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            title = {
                Text(
                    text = "Allow modifying system settings",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space10)) {
                    Text(
                        text = "Android requires the \"Modify system settings\" permission so MyMusic can update your phone's default ringtone.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Surface(
                        shape = AppShapes.SmallCard,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(Dimens.Space10),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AlbumArt(target, artVersion, 96, Modifier.size(Dimens.MiniPlayerArt), corner = Dimens.CornerSmall)
                            Spacer(Modifier.width(Dimens.Space10))
                            Column(Modifier.weight(1f)) {
                                Text(target.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                                Text(target.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Text(
                        text = "To set \"${target.title}\" as your phone ringtone, tap \"Open settings\" and turn on the toggle on the next screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                PillButton(
                    onClick = {
                        pendingRingtone = target
                        dialogs.ringtonePrompt = null
                        val manageIntent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                        val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                        runCatching { writeSettingsLauncher.launch(manageIntent) }
                            .onFailure {
                                runCatching { writeSettingsLauncher.launch(fallbackIntent) }
                                    .onFailure {
                                        pendingRingtone = null
                                        vm.notify("Open Android Settings to allow modifying system settings.")
                                    }
                            }
                    },
                    text = "Open settings",
                )
            },
            dismissButton = {
                TextButton(onClick = { dialogs.ringtonePrompt = null }) { Text("Cancel") }
            },
        )
    }

    ringtoneDone?.let { target ->
        AlertDialog(
            onDismissRequest = { ringtoneDone = null },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            icon = {
                Box(
                    modifier = Modifier
                        .size(Dimens.BadgeIconBox)
                        .clip(AppShapes.Pill)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            title = { Text("Ringtone updated", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "\"${target.title}\" is now set as your phone ringtone.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                PillButton(onClick = { ringtoneDone = null }, text = "Done")
            },
        )
    }

    // --- add to playlist (rounded bottom sheet) ---
    dialogs.addTo?.let { list ->
        val close = { dialogs.addTo = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val songsById = remember(songs) { songs.associateBy { it.id } }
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
                    Column(Modifier.weight(1f)) {
                        Text("Add to playlist", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${list.size} ${if (list.size == 1) "song" else "songs"} selected",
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
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = Dimens.Space8),
                ) {
                    SheetActionRow(icon = Icons.Default.Add, label = "New playlist", accented = true) {
                        dialogs.newPlaylistWith = list
                        close()
                    }
                    playlists.forEach { p ->
                        val resolved = p.songIds.mapNotNull { songsById[it] }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.addToPlaylist(p.id, list); close() }
                                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space10),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PlaylistCollageArt(
                                songs = resolved,
                                version = artVersion,
                                px = 128,
                                modifier = Modifier.size(Dimens.MiniPlayerArt),
                                corner = Dimens.CornerSmall,
                                placeholderIcon = Icons.AutoMirrored.Filled.QueueMusic,
                                customCoverKey = "playlist:${p.id}",
                            )
                            Spacer(Modifier.width(Dimens.Space12))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "${resolved.size} ${if (resolved.size == 1) "song" else "songs"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    dialogs.newPlaylistWith?.let { initial ->
        PromptDialog("New playlist", "", "Create", { dialogs.newPlaylistWith = null }) { name -> vm.createPlaylist(name, initial) }
    }

    // --- playlist menu / rename / delete (rounded bottom sheet) ---
    // --- user playlist menu (rounded bottom sheet) ---
    dialogs.playlistMenu?.let { p ->
        val close = { dialogs.playlistMenu = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val resolved = remember(p.songIds, songs) {
            val byId = songs.associateBy { it.id }
            p.songIds.mapNotNull { byId[it] }
        }
        val coverKey = "playlist:${p.id}"
        val hasCustomCover = remember(coverKey, artVersion) { ArtLoader.hasCollectionCover(ctx, coverKey) }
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
                    PlaylistCollageArt(
                        songs = resolved,
                        version = artVersion,
                        px = 128,
                        modifier = Modifier.size(Dimens.MiniPlayerArt),
                        corner = Dimens.CornerSmall,
                        placeholderIcon = Icons.AutoMirrored.Filled.QueueMusic,
                        customCoverKey = coverKey,
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = p.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${resolved.size} ${if (resolved.size == 1) "song" else "songs"}",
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
                    SheetActionRow(icon = Icons.Default.Image, label = "Change cover") {
                        dialogs.startCollectionCover(coverKey, p.name)
                        close()
                    }
                    if (hasCustomCover) {
                        SheetActionRow(icon = Icons.Default.RemoveCircleOutline, label = "Remove cover") {
                            vm.removeCollectionCover(coverKey)
                            close()
                        }
                    }
                    SheetActionRow(icon = Icons.Default.Edit, label = "Rename") {
                        dialogs.renamePlaylist = p
                        close()
                    }
                    SheetActionRow(icon = Icons.Default.Delete, label = "Delete playlist", destructive = true) {
                        vm.deletePlaylist(p.id)
                        close()
                    }
                }
            }
        }
    }

    // --- smart playlist menu (Change cover / Remove cover) ---
    dialogs.smartPlaylistMenu?.let { (kind, title) ->
        val close = { dialogs.smartPlaylistMenu = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val coverKey = "smart:$kind"
        val hasCustomCover = remember(coverKey, artVersion) { ArtLoader.hasCollectionCover(ctx, coverKey) }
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
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Dimens.MediumIconSize),
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = close) { Text("Close") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.Space8),
                ) {
                    SheetActionRow(icon = Icons.Default.Image, label = "Change cover") {
                        dialogs.startCollectionCover(coverKey, title)
                        close()
                    }
                    if (hasCustomCover) {
                        SheetActionRow(icon = Icons.Default.RemoveCircleOutline, label = "Remove cover") {
                            vm.removeCollectionCover(coverKey)
                            close()
                        }
                    }
                }
            }
        }
    }

    // --- folder menu (Change cover / Remove cover) ---
    dialogs.folderMenu?.let { f ->
        val close = { dialogs.folderMenu = null }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val coverKey = "folder:${f.path}"
        val hasCustomCover = remember(coverKey, artVersion) { ArtLoader.hasCollectionCover(ctx, coverKey) }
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
                    AlbumArt(
                        song = f.songs.firstOrNull(),
                        version = artVersion,
                        px = 128,
                        modifier = Modifier.size(Dimens.MiniPlayerArt),
                        corner = Dimens.CornerSmall,
                        placeholderIcon = Icons.Default.Folder,
                        customCoverKey = coverKey,
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = f.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${f.songs.size} ${if (f.songs.size == 1) "song" else "songs"}",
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
                    SheetActionRow(icon = Icons.Default.Image, label = "Change cover") {
                        dialogs.startCollectionCover(coverKey, f.name)
                        close()
                    }
                    if (hasCustomCover) {
                        SheetActionRow(icon = Icons.Default.RemoveCircleOutline, label = "Remove cover") {
                            vm.removeCollectionCover(coverKey)
                            close()
                        }
                    }
                }
            }
        }
    }
    dialogs.renamePlaylist?.let { p ->
        PromptDialog("Rename playlist", p.name, "Save", { dialogs.renamePlaylist = null }) { name -> vm.renamePlaylist(p.id, name) }
    }

    // --- song info ---
    dialogs.info?.let { song ->
        var rows by remember(song.id) { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
        LaunchedEffect(song.id) { rows = withContext(Dispatchers.IO) { buildInfo(ctx, song) } }
        AlertDialog(
            onDismissRequest = { dialogs.info = null },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Song info", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Surface(
                        shape = AppShapes.SmallCard,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(Dimens.Space12)) {
                            rows.forEach { (k, v) ->
                                Text(k, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(v, Modifier.padding(bottom = Dimens.Space8), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { dialogs.info = null }) { Text("Close") } },
        )
    }

    // --- tag editor ---
    dialogs.tagEdit?.let { song ->
        var info by remember(song.id) { mutableStateOf<com.example.mymusic.TagInfo?>(null) }
        LaunchedEffect(song.id) { info = withContext(Dispatchers.IO) { TagWriter.readTags(ctx, song) } }
        val loaded = info
        if (loaded == null) {
            AlertDialog(
                onDismissRequest = { dialogs.tagEdit = null },
                shape = AppShapes.Card,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                title = { Text("Edit tags", style = MaterialTheme.typography.titleLarge) },
                text = { LoadingState(compact = true, message = "Loading…") },
                confirmButton = {},
            )
        } else {
            var title by remember(song.id, loaded) { mutableStateOf(loaded.title) }
            var artist by remember(song.id, loaded) { mutableStateOf(loaded.artist) }
            var album by remember(song.id, loaded) { mutableStateOf(loaded.album) }
            var albumArtist by remember(song.id, loaded) { mutableStateOf(loaded.albumArtist) }
            var genre by remember(song.id, loaded) { mutableStateOf(loaded.genre) }
            var year by remember(song.id, loaded) { mutableStateOf(loaded.year) }
            var track by remember(song.id, loaded) { mutableStateOf(loaded.track) }
            AlertDialog(
                onDismissRequest = { dialogs.tagEdit = null },
                shape = AppShapes.Card,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                title = { Text("Edit tags", style = MaterialTheme.typography.titleLarge) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                        Field("Title", title) { title = it }
                        Field("Artist", artist) { artist = it }
                        Field("Album", album) { album = it }
                        Field("Album artist", albumArtist) { albumArtist = it }
                        Field("Genre", genre) { genre = it }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                            Box(Modifier.weight(1f)) { Field("Year", year) { year = it } }
                            Box(Modifier.weight(1f)) { Field("Track number", track) { track = it } }
                        }
                        Surface(
                            shape = AppShapes.SmallCard,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Saved into the audio file itself. Other apps will see the changes after they rescan.",
                                modifier = Modifier.padding(Dimens.Space10),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                confirmButton = {
                    PillButton(
                        onClick = {
                            vm.editTags(song, TagEdit(title, artist, album, albumArtist, genre, year, track.substringBefore('/')))
                            dialogs.tagEdit = null
                        },
                        text = "Save",
                    )
                },
                dismissButton = { TextButton(onClick = { dialogs.tagEdit = null }) { Text("Cancel") } },
            )
        }
    }

    // --- manual square crop screen (after picking an image) ---
    val cropTarget = dialogs.cropTarget
    val cropImage = dialogs.cropImageUri
    if (cropTarget != null && cropImage != null) {
        val cropTitle = when (cropTarget) {
            is CropTarget.SongCover -> "Crop song cover"
            is CropTarget.CollectionCover -> "Crop ${cropTarget.title} cover"
        }
        ImageCropScreen(
            imageUri = cropImage,
            title = cropTitle,
            onCancel = {
                dialogs.cropTarget = null
                dialogs.cropImageUri = null
            },
            onSave = { jpeg ->
                dialogs.cropTarget = null
                dialogs.cropImageUri = null
                when (cropTarget) {
                    is CropTarget.SongCover -> vm.saveCroppedSongCover(cropTarget.song, jpeg)
                    is CropTarget.CollectionCover -> vm.saveCollectionCover(cropTarget.coverKey, jpeg)
                }
            },
        )
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = true, shape = AppShapes.SmallCard, modifier = Modifier.fillMaxWidth())
}

private fun buildInfo(ctx: android.content.Context, song: Song): List<Pair<String, String>> {
    val out = ArrayList<Pair<String, String>>()
    out += "Title" to song.title
    out += "Artist" to song.artist
    out += "Album" to song.album
    out += "File name" to song.displayName
    out += "Length" to fmtTime(song.durationMs)
    ctx.contentResolver.query(
        song.uri,
        arrayOf(MediaStore.Audio.Media.SIZE, MediaStore.Audio.Media.MIME_TYPE, MediaStore.Audio.Media.DATA),
        null, null, null,
    )?.use { c ->
        if (c.moveToFirst()) {
            out += "Size" to "%.1f MB".format(c.getLong(0) / 1_048_576.0)
            out += "Format" to (c.getString(1) ?: "unknown")
            out += "Path" to (c.getString(2) ?: song.folder)
        }
    }
    val r = MediaMetadataRetriever()
    try {
        r.setDataSource(ctx, song.uri)
        r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull()?.let {
            if (it > 0) out += "Bitrate" to "${it / 1000} kbps"
        }
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toLongOrNull()?.let {
                if (it > 0) out += "Sample rate" to "%.1f kHz".format(it / 1000.0)
            }
        }
    } catch (_: Exception) {
    } finally {
        runCatching { r.release() }
    }
    if (song.dateAdded > 0L) {
        val df = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM)
        out += "Date added" to df.format(java.util.Date(song.dateAdded * 1000L))
    }
    return out
}
