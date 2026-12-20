package com.example.mymusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel

@Composable
fun QueueScreen(vm: PlayerViewModel, ui: PlayerUi, artVersion: Int, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Queue (${ui.queue.size})", onBack) {
            TextButton(onClick = vm::clearQueue, enabled = ui.queue.isNotEmpty()) { Text("Clear") }
        }
        if (ui.queue.isEmpty()) {
            EmptyState("The queue is empty.")
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                itemsIndexed(ui.queue) { i, s ->
                    var menu by remember { mutableStateOf(false) }
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.playQueueIndex(i) }
                            .padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SongArt(s, artVersion, 128, Modifier.size(48.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (i == ui.index) MaterialTheme.colorScheme.primary else Color.Unspecified
                            )
                            Text(
                                s.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box {
                            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "More") }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(text = { Text("Move up") }, onClick = { vm.moveInQueue(i, i - 1); menu = false })
                                DropdownMenuItem(text = { Text("Move down") }, onClick = { vm.moveInQueue(i, i + 1); menu = false })
                                DropdownMenuItem(text = { Text("Remove from queue") }, onClick = { vm.removeFromQueue(i); menu = false })
                            }
                        }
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
    onBack: () -> Unit,
) {
    var q by remember { mutableStateOf("") }
    val songs by vm.songs.collectAsState()
    val albums by vm.albums.collectAsState()
    val artists by vm.artists.collectAsState()
    val playlists by vm.playlists.collectAsState()
    val favs by vm.favorites.collectAsState()
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    val term = q.trim()
    val ms = if (term.isEmpty()) emptyList() else songs.filter {
        it.title.contains(term, true) || it.artist.contains(term, true) || it.album.contains(term, true)
    }.take(60)
    val ma = if (term.isEmpty()) emptyList() else albums.filter { it.name.contains(term, true) }.take(10)
    val mr = if (term.isEmpty()) emptyList() else artists.filter { it.name.contains(term, true) }.take(10)
    val mp = if (term.isEmpty()) emptyList() else playlists.filter { it.name.contains(term, true) }.take(10)

    Column(Modifier.fillMaxSize()) {
        TopBar("Search", onBack)
        OutlinedTextField(
            value = q, onValueChange = { q = it }, singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Songs, albums, artists, playlists") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).focusRequester(focus)
        )
        if (term.isNotEmpty() && ms.isEmpty() && ma.isEmpty() && mr.isEmpty() && mp.isEmpty()) {
            EmptyState("No results for “$term”.")
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
            if (mr.isNotEmpty()) {
                item { SectionTitle("Artists") }
                items(mr, key = { "ar_" + it.name }) { a ->
                    SimpleRow(a.name, "${a.songs.size} songs") { nav(Screen.Detail("artist", a.name)) }
                }
            }
            if (ma.isNotEmpty()) {
                item { SectionTitle("Albums") }
                items(ma, key = { "al_" + it.id }) { a ->
                    SimpleRow(a.name, a.artist) { nav(Screen.Detail("album", a.id.toString())) }
                }
            }
            if (mp.isNotEmpty()) {
                item { SectionTitle("Playlists") }
                items(mp, key = { "pl_" + it.id }) { p ->
                    SimpleRow(p.name, "${p.songIds.size} songs") { nav(Screen.Detail("playlist", p.id.toString())) }
                }
            }
            if (ms.isNotEmpty()) {
                item { SectionTitle("Songs") }
                itemsIndexed(ms, key = { _, s -> "s_" + s.id }) { i, s ->
                    SongRow(s, s.id == ui.current?.id, artVersion, s.id in favs, { vm.play(ms, i) }, { dialogs.more(s) })
                }
            }
        }
    }
}

@Composable
private fun SimpleRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
        Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
