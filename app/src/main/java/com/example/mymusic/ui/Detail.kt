package com.example.mymusic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song

private class DetailData(val title: String, val songs: List<Song>, val playlistId: Long? = null)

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

    val data: DetailData = when (kind) {
        "album" -> albums.firstOrNull { it.id.toString() == key }?.let { DetailData(it.name, it.songs) }
        "artist" -> artists.firstOrNull { it.name == key }?.let { DetailData(it.name, it.songs) }
        "folder" -> folders.firstOrNull { it.path == key }?.let { DetailData(it.name, it.songs) }
        "genre" -> genres.firstOrNull { it.name == key }?.let { DetailData(it.name, it.songs) }
        "playlist" -> playlists.firstOrNull { it.id.toString() == key }?.let { p ->
            val byId = songs.associateBy { it.id }
            DetailData(p.name, p.songIds.mapNotNull { byId[it] }, p.id)
        }
        "fav" -> DetailData("Favorites", fav)
        "recent_added" -> DetailData("Recently added", recentAdded)
        "most_played" -> DetailData("Most played", mostPlayed)
        "recent_played" -> DetailData("Recently played", recentPlayed)
        else -> null
    } ?: DetailData("Not found", emptyList())

    Column(Modifier.fillMaxSize()) {
        TopBar(data.title, onBack)
        if (data.songs.isEmpty()) {
            EmptyState("Nothing here yet.")
        } else {
            SongList(
                songs = data.songs, current = ui.current, artVersion = artVersion, favorites = favs,
                header = {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        SongArt(data.songs.first(), artVersion, 256, Modifier.size(96.dp), corner = 12.dp)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("${data.songs.size} songs • ${fmtTotal(data.songs)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.size(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { vm.play(data.songs, 0) }) {
                                    Icon(Icons.Default.PlayArrow, null); Text("Play")
                                }
                                OutlinedButton(onClick = { vm.playShuffled(data.songs) }) {
                                    Icon(Icons.Default.Shuffle, null)
                                }
                            }
                        }
                    }
                },
                onPlay = { vm.play(data.songs, it) },
                onMore = { dialogs.more(it, data.playlistId) }
            )
        }
    }
}
