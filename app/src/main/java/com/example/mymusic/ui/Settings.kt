package com.example.mymusic.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerViewModel

@Composable
private fun SettingRow(title: String, subtitle: String? = null, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsScreen(vm: PlayerViewModel, nav: (Screen) -> Unit, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val hidden by vm.hiddenSongs.collectAsState()
    val folders by vm.folderChoices.collectAsState()
    var minSec by remember(settings.minDurationSec) { mutableFloatStateOf(settings.minDurationSec.toFloat()) }
    var showFolders by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Settings", onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            SectionTitle("Appearance")
            SettingRow("Themes & backgrounds", "Colors, player style, custom background") { nav(Screen.Themes) }

            SectionTitle("Library")
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text("Hide songs shorter than ${minSec.toInt()} seconds", style = MaterialTheme.typography.bodyLarge)
                Slider(
                    value = minSec, onValueChange = { minSec = it },
                    onValueChangeFinished = { vm.setMinDuration(minSec.toInt()) },
                    valueRange = 0f..120f
                )
            }
            SettingRow("Excluded folders", "${settings.excludedFolders.size} excluded") { showFolders = true }
            SettingRow("Hidden songs", "${hidden.size} hidden") { showHidden = true }
            SettingRow("Refresh library", "Re-read the songs on your phone") { vm.loadLibrary() }

            SectionTitle("Transfer & backup")
            SettingRow("Phone-to-phone transfer", "Send or receive songs and playlists via QR code or PIN") {
                nav(Screen.Transfer)
            }
            Text(
                "Saves your playlists, favorites, play counts, hidden songs and settings to a file.",
                Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { exporter.launch("mymusic-backup.json") }, modifier = Modifier.weight(1f)) { Text("Back up") }
                OutlinedButton(onClick = { importer.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.weight(1f)) { Text("Restore") }
            }

            SectionTitle("About")
            Text(
                "MyMusic 1.0 — a personal, ad-free player. Cover art and tags you edit are saved inside your audio files.",
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showFolders) {
        AlertDialog(
            onDismissRequest = { showFolders = false },
            title = { Text("Excluded folders") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    folders.forEach { f ->
                        val excluded = f.path in settings.excludedFolders
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                vm.updateSettings { s ->
                                    s.copy(excludedFolders = if (excluded) s.excludedFolders - f.path else s.excludedFolders + f.path)
                                }
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(excluded, null)
                            Column(Modifier.padding(start = 8.dp, top = 6.dp, bottom = 6.dp)) {
                                Text(f.name, maxLines = 1)
                                Text("${f.songs.size} songs", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFolders = false }) { Text("Done") } }
        )
    }

    if (showHidden) {
        AlertDialog(
            onDismissRequest = { showHidden = false },
            title = { Text("Hidden songs") },
            text = {
                if (hidden.isEmpty()) Text("No hidden songs.")
                else Column(Modifier.verticalScroll(rememberScrollState())) {
                    hidden.forEach { s ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(s.title, Modifier.weight(1f), maxLines = 1)
                            TextButton(onClick = { vm.unhide(s) }) { Text("Unhide") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHidden = false }) { Text("Done") } }
        )
    }
}

@Composable
fun ThemesScreen(vm: PlayerViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    var dim by remember(settings.dim) { mutableFloatStateOf(settings.dim) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.setCustomBackground(uri)
    }
    val pickImage = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    Column(Modifier.fillMaxSize()) {
        TopBar("Themes & backgrounds", onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            SectionTitle("Colors")
            val choices = listOf("system" to "System") + Palettes.map { it.id to it.name }
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                choices.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (id, name) ->
                            val pal = Palettes.firstOrNull { it.id == id }
                            val selected = settings.themeId == id
                            Column(
                                Modifier.weight(1f).clickable { vm.updateSettings { it.copy(themeId = id) } },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    Modifier.size(56.dp).clip(CircleShape)
                                        .background(pal?.background ?: MaterialTheme.colorScheme.surfaceVariant)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(Modifier.size(24.dp).clip(CircleShape).background(pal?.primary ?: MaterialTheme.colorScheme.primary))
                                }
                                Text(name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            SectionTitle("Player style")
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.playerStyle == "cover", { vm.updateSettings { it.copy(playerStyle = "cover") } }, { Text("Cover") })
                FilterChip(settings.playerStyle == "vinyl", { vm.updateSettings { it.copy(playerStyle = "vinyl") } }, { Text("Vinyl record") })
            }

            SectionTitle("Player background")
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.playerBg == "plain", { vm.updateSettings { it.copy(playerBg = "plain") } }, { Text("Plain") })
                FilterChip(settings.playerBg == "blur", { vm.updateSettings { it.copy(playerBg = "blur") } }, { Text("Blurred cover") })
                FilterChip(settings.playerBg == "image", { vm.updateSettings { it.copy(playerBg = "image") } }, { Text("My image") })
            }

            SectionTitle("App background")
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.appBg == "none", { vm.updateSettings { it.copy(appBg = "none") } }, { Text("None") })
                FilterChip(settings.appBg == "image", { vm.updateSettings { it.copy(appBg = "image") } }, { Text("My image") })
            }

            SectionTitle("Custom image")
            Column(Modifier.padding(horizontal = 16.dp)) {
                OutlinedButton(onClick = { pickImage() }) {
                    Text(if (settings.bgVersion == 0) "Choose an image" else "Change image")
                }
                Spacer(Modifier.height(12.dp))
                Text("Darken image: ${(dim * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = dim, onValueChange = { dim = it },
                    onValueChangeFinished = { vm.updateSettings { it.copy(dim = dim) } },
                    valueRange = 0.2f..0.85f
                )
                Text(
                    "This image is only used inside this app. Covers you save into songs are separate.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
