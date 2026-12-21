package com.example.mymusic.ui

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mymusic.FolderItem
import com.example.mymusic.Playlist
import com.example.mymusic.Song

sealed interface Screen {
    data object Home : Screen
    /** kind: album | artist | folder | genre | playlist | fav | recent_added | most_played | recent_played */
    data class Detail(val kind: String, val key: String = "") : Screen
    data object Search : Screen
    data object Queue : Screen
    data object Settings : Screen
    data object Themes : Screen
    data object Recap : Screen
    data object Badges : Screen
    data object Transfer : Screen
    data object BatteryHelp : Screen
    data object Widgets : Screen
    data object About : Screen
}

sealed interface CropTarget {
    data class SongCover(val song: Song) : CropTarget
    data class CollectionCover(val coverKey: String, val title: String) : CropTarget
}

/** Which dialogs are open. Shared by every screen so a song or collection menu works anywhere. */
class DialogState {
    var menuSong by mutableStateOf<Song?>(null)
    var menuPlaylistId by mutableStateOf<Long?>(null)
    var addTo by mutableStateOf<List<Song>?>(null)
    var newPlaylistWith by mutableStateOf<List<Song>?>(null)
    var playlistMenu by mutableStateOf<Playlist?>(null)
    var smartPlaylistMenu by mutableStateOf<Pair<String, String>?>(null) // (kind, title)
    var folderMenu by mutableStateOf<FolderItem?>(null)
    var renamePlaylist by mutableStateOf<Playlist?>(null)
    var info by mutableStateOf<Song?>(null)
    var tagEdit by mutableStateOf<Song?>(null)
    var cropTarget by mutableStateOf<CropTarget?>(null)
    var cropImageUri by mutableStateOf<Uri?>(null)
    var pickRequest by mutableIntStateOf(0)
    var ringtonePrompt by mutableStateOf<Song?>(null)
    var ringtoneTrigger by mutableStateOf<Pair<Song, Int>?>(null)
    private var ringtoneSeq = 0

    fun more(song: Song, playlistId: Long? = null) { menuSong = song; menuPlaylistId = playlistId }
    fun startCover(song: Song) {
        cropTarget = CropTarget.SongCover(song)
        cropImageUri = null
        pickRequest++
    }
    fun startCollectionCover(coverKey: String, title: String) {
        cropTarget = CropTarget.CollectionCover(coverKey, title)
        cropImageUri = null
        pickRequest++
    }
    fun triggerRingtone(song: Song) { ringtoneTrigger = song to (++ringtoneSeq) }
}
