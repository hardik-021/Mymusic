package com.example.mymusic.ui

import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import com.example.mymusic.TagEdit
import com.example.mymusic.TagWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class MenuAction(val icon: ImageVector, val label: String, val run: () -> Unit)

/** Renders every dialog that can be opened from any screen. */
@Composable
fun DialogsHost(vm: PlayerViewModel, dialogs: DialogState, nav: (Screen) -> Unit) {
    val ctx = LocalContext.current
    val playlists by vm.playlists.collectAsState()
    val favs by vm.favorites.collectAsState()
    val songs by vm.songs.collectAsState()

    // --- image picker for "Set cover" ---
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) dialogs.coverImage = uri else dialogs.coverFor = null
    }
    LaunchedEffect(dialogs.pickRequest) {
        if (dialogs.pickRequest > 0) picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // --- WRITE_SETTINGS permission flow for "Set as ringtone" ---
    var pendingRingtone by remember { mutableStateOf<Song?>(null) }
    val writeSettingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val target = pendingRingtone
        pendingRingtone = null
        if (target != null) {
            if (Settings.System.canWrite(ctx)) vm.setAsRingtone(target)
            else vm.notify("Permission not granted — ringtone unchanged")
        }
    }

    // --- song menu ---
    dialogs.menuSong?.let { song ->
        val close = { dialogs.menuSong = null }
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
                if (Settings.System.canWrite(ctx)) vm.setAsRingtone(song)
                else dialogs.ringtonePrompt = song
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
        AlertDialog(
            onDismissRequest = { close() },
            title = { Text(song.title, maxLines = 1) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    actions.forEach { a ->
                        Row(
                            Modifier.fillMaxWidth().clickable { close(); a.run() }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(a.icon, null)
                            Spacer(Modifier.width(16.dp))
                            Text(a.label)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { close() }) { Text("Close") } }
        )
    }

    dialogs.ringtonePrompt?.let { target ->
        AlertDialog(
            onDismissRequest = { dialogs.ringtonePrompt = null },
            title = { Text("Allow modifying system settings") },
            text = {
                Text("To set \"${target.title}\" as your phone ringtone, allow MyMusic to modify system settings on the next screen.")
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingRingtone = target
                    dialogs.ringtonePrompt = null
                    writeSettingsLauncher.launch(
                        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                    )
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.ringtonePrompt = null }) { Text("Cancel") }
            },
        )
    }

    // --- add to playlist ---
    dialogs.addTo?.let { list ->
        AlertDialog(
            onDismissRequest = { dialogs.addTo = null },
            title = { Text("Add to playlist") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TextButton(onClick = { dialogs.newPlaylistWith = list; dialogs.addTo = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("＋ New playlist")
                    }
                    playlists.forEach { p ->
                        TextButton(onClick = { vm.addToPlaylist(p.id, list); dialogs.addTo = null }, modifier = Modifier.fillMaxWidth()) {
                            Text(p.name, maxLines = 1)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { dialogs.addTo = null }) { Text("Cancel") } }
        )
    }

    dialogs.newPlaylistWith?.let { initial ->
        PromptDialog("New playlist", "", "Create", { dialogs.newPlaylistWith = null }) { name -> vm.createPlaylist(name, initial) }
    }

    // --- playlist menu / rename ---
    dialogs.playlistMenu?.let { p ->
        AlertDialog(
            onDismissRequest = { dialogs.playlistMenu = null },
            title = { Text(p.name, maxLines = 1) },
            text = {
                Column {
                    TextButton(onClick = { dialogs.renamePlaylist = p; dialogs.playlistMenu = null }, modifier = Modifier.fillMaxWidth()) { Text("Rename") }
                    TextButton(onClick = { vm.deletePlaylist(p.id); dialogs.playlistMenu = null }, modifier = Modifier.fillMaxWidth()) { Text("Delete playlist") }
                }
            },
            confirmButton = { TextButton(onClick = { dialogs.playlistMenu = null }) { Text("Close") } }
        )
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
            title = { Text("Song info") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    rows.forEach { (k, v) ->
                        Text(k, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(v, Modifier.padding(bottom = 8.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { dialogs.info = null }) { Text("Close") } }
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
                title = { Text("Edit tags") },
                text = { CircularProgressIndicator() },
                confirmButton = {}
            )
        } else {
            var title by remember { mutableStateOf(loaded.title) }
            var artist by remember { mutableStateOf(loaded.artist) }
            var album by remember { mutableStateOf(loaded.album) }
            var albumArtist by remember { mutableStateOf(loaded.albumArtist) }
            var genre by remember { mutableStateOf(loaded.genre) }
            var year by remember { mutableStateOf(loaded.year) }
            var track by remember { mutableStateOf(loaded.track) }
            AlertDialog(
                onDismissRequest = { dialogs.tagEdit = null },
                title = { Text("Edit tags") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Field("Title", title) { title = it }
                        Field("Artist", artist) { artist = it }
                        Field("Album", album) { album = it }
                        Field("Album artist", albumArtist) { albumArtist = it }
                        Field("Genre", genre) { genre = it }
                        Field("Year", year) { year = it }
                        Field("Track number", track) { track = it }
                        Text(
                            "Saved into the audio file itself. Other apps will see the changes after they rescan.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        vm.editTags(song, TagEdit(title, artist, album, albumArtist, genre, year, track.substringBefore('/')))
                        dialogs.tagEdit = null
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { dialogs.tagEdit = null }) { Text("Cancel") } }
            )
        }
    }

    // --- cover scope dialog (after the image was picked) ---
    val coverSong = dialogs.coverFor
    val coverImage = dialogs.coverImage
    if (coverSong != null && coverImage != null) {
        val albumSongs = remember(coverSong.albumId, songs) { songs.filter { it.albumId == coverSong.albumId } }
        var wholeAlbum by remember { mutableStateOf(false) }
        var square by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { dialogs.coverFor = null; dialogs.coverImage = null },
            title = { Text("Save cover into the file") },
            text = {
                Column {
                    Text(
                        "The image is written into the audio file's own tags, so other music apps will show it too. " +
                            "This modifies your music files. A backup is kept while writing and restored if anything fails.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth().clickable { wholeAlbum = false }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(!wholeAlbum, { wholeAlbum = false }); Text("This song only")
                    }
                    if (albumSongs.size > 1) {
                        Row(Modifier.fillMaxWidth().clickable { wholeAlbum = true }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(wholeAlbum, { wholeAlbum = true }); Text("All ${albumSongs.size} songs on this album")
                        }
                    }
                    Row(Modifier.fillMaxWidth().clickable { square = !square }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(square, { square = it }); Text("Crop to square")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.embedArtwork(coverImage, if (wholeAlbum) albumSongs else listOf(coverSong), square)
                    dialogs.coverFor = null; dialogs.coverImage = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { dialogs.coverFor = null; dialogs.coverImage = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())
}

private fun buildInfo(ctx: android.content.Context, song: Song): List<Pair<String, String>> {
    val out = ArrayList<Pair<String, String>>()
    out += "Title" to song.title
    out += "Artist" to song.artist
    out += "Album" to song.album
    out += "Length" to fmtTime(song.durationMs)
    ctx.contentResolver.query(
        song.uri,
        arrayOf(MediaStore.Audio.Media.SIZE, MediaStore.Audio.Media.MIME_TYPE, MediaStore.Audio.Media.DATA),
        null, null, null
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
        r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull()?.let { out += "Bitrate" to "${it / 1000} kbps" }
    } catch (e: Exception) {
    } finally {
        runCatching { r.release() }
    }
    return out
}
