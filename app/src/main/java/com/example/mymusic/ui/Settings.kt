package com.example.mymusic.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerStyle
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.R

@Composable
internal fun SettingsGroupCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenHorizontal),
        shape = AppShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    showChevron: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.MediumIconSize),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(Dimens.Space14))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SettingsScreen(vm: PlayerViewModel, nav: (Screen) -> Unit, onBack: (() -> Unit)? = null) {
    val settings by vm.settings.collectAsState()
    val hidden by vm.hiddenSongs.collectAsState()
    val folders by vm.folderChoices.collectAsState()
    var minSec by remember(settings.minDurationSec) { mutableFloatStateOf(settings.minDurationSec.toFloat()) }
    var showFolders by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }
    var showThemeDropdown by remember { mutableStateOf(false) }
    val activeTheme = remember(settings.themeId) { resolvePalette(settings.themeId) }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Settings", onBack, largeTitle = onBack == null)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SectionHeader("Appearance")
            SettingsGroupCard {
                Box(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showThemeDropdown = true }
                            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (activeTheme.dark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.MediumIconSize),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(Dimens.Space14))
                        Column(Modifier.weight(1f)) {
                            Text("Theme", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${activeTheme.name} • ${if (activeTheme.dark) "Dark" else "Light"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(AppShapes.Pill)
                                .background(activeTheme.background)
                                .border(Dimens.BorderHairline, MaterialTheme.colorScheme.outline, AppShapes.Pill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Spacer(
                                Modifier
                                    .size(10.dp)
                                    .clip(AppShapes.Pill)
                                    .background(activeTheme.primary),
                            )
                        }
                        Spacer(Modifier.width(Dimens.Space6))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Choose theme",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(
                        expanded = showThemeDropdown,
                        onDismissRequest = { showThemeDropdown = false },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Text(
                            text = "Dark",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = Dimens.Space16, vertical = Dimens.Space6),
                        )
                        DarkPalettes.forEach { pal ->
                            ThemeDropdownItem(
                                palette = pal,
                                selected = activeTheme.id == pal.id,
                                onSelect = {
                                    vm.updateSettings { it.copy(themeId = pal.id) }
                                    showThemeDropdown = false
                                },
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = Dimens.Space4),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        Text(
                            text = "Light",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = Dimens.Space16, vertical = Dimens.Space6),
                        )
                        LightPalettes.forEach { pal ->
                            ThemeDropdownItem(
                                palette = pal,
                                selected = activeTheme.id == pal.id,
                                onSelect = {
                                    vm.updateSettings { it.copy(themeId = pal.id) }
                                    showThemeDropdown = false
                                },
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                val activePlayerStyle = PlayerStyle.fromKey(settings.playerStyle)
                SettingRow(
                    title = "Player style",
                    subtitle = "${activePlayerStyle.label} • Vinyl, Sunset Ring, Frosted Light",
                    icon = Icons.Default.Album,
                    showChevron = true,
                ) { nav(Screen.Themes) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    title = "Themes & backgrounds",
                    subtitle = "${activeTheme.name} • Colors, player backdrop, custom image",
                    icon = Icons.Default.Palette,
                    showChevron = true,
                ) { nav(Screen.Themes) }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader("Library")
            SettingsGroupCard {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Minimum song length", style = MaterialTheme.typography.bodyLarge)
                        Text("${minSec.toInt()} s", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = "Hide audio clips shorter than ${minSec.toInt()} seconds",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AppSlider(
                        value = minSec,
                        onValueChange = { minSec = it },
                        onValueChangeFinished = { vm.setMinDuration(minSec.toInt()) },
                        valueRange = 0f..120f,
                        label = "Minimum song length",
                        formatValue = { "${it.toInt()} s" },
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    title = "Excluded folders",
                    subtitle = "${settings.excludedFolders.size} excluded",
                    icon = Icons.Default.FolderOff,
                    showChevron = true,
                ) { showFolders = true }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    title = "Hidden songs",
                    subtitle = "${hidden.size} hidden",
                    icon = Icons.Default.VisibilityOff,
                    showChevron = true,
                ) { showHidden = true }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    title = "Refresh library",
                    subtitle = "Re-read the songs stored on your phone",
                    icon = Icons.Default.Refresh,
                ) { vm.loadLibrary() }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader("Transfer & backup")
            SettingsGroupCard {
                SettingRow(
                    title = "Phone-to-phone transfer",
                    subtitle = "Send or receive songs and playlists via QR code or PIN",
                    icon = Icons.Default.QrCode2,
                    showChevron = true,
                ) { nav(Screen.Transfer) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(Dimens.ScreenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space10),
                ) {
                    Text(
                        text = "Saves your playlists, favorites, play counts, hidden songs and settings to a file.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                    ) {
                        PillButton(
                            onClick = { exporter.launch("mymusic-backup.json") },
                            modifier = Modifier.weight(1f),
                            text = "Back up",
                            icon = Icons.Default.Backup,
                        )
                        PillButton(
                            onClick = { importer.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f),
                            text = "Restore",
                            icon = Icons.Default.Restore,
                            outlined = true,
                        )
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader(stringResource(R.string.about_title))
            SettingsGroupCard {
                val ctx = LocalContext.current
                val clipboard = LocalClipboardManager.current
                val versionName = remember(ctx) { readAppVersionName(ctx) }
                val githubUrl = stringResource(R.string.about_github_url)
                val copiedMsg = stringResource(R.string.about_link_copied)

                // 1. App row: 40dp logo, bold "MyMusic", and build versionName
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(AppShapes.Pill)
                            .background(AppColors.LogoCircleBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_brand_logo),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(28.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Spacer(Modifier.width(Dimens.Space14))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = stringResource(R.string.about_version_format, versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 2. Short verified description
                Text(
                    text = stringResource(R.string.about_card_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 3. "Created by Hardik Nokam" (bold, with person icon)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.MediumIconSize),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(Dimens.Space14))
                    Text(
                        text = stringResource(R.string.created_by_credit),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 4. Tappable GitHub row with link icon and clipboard fallback
                GitHubLinkRow {
                    openUrlOrCopy(ctx, clipboard, githubUrl, copiedMsg, vm::notify)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 5. "What's inside" row opening full-screen About screen
                SettingRow(
                    title = stringResource(R.string.about_whats_inside),
                    subtitle = stringResource(R.string.about_whats_inside_subtitle),
                    icon = Icons.Default.Info,
                    showChevron = true,
                ) { nav(Screen.About) }
            }
            Spacer(Modifier.height(LocalBottomContentPadding.current))
        }
    }

    if (showFolders) {
        AlertDialog(
            onDismissRequest = { showFolders = false },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Excluded folders", style = MaterialTheme.typography.titleLarge) },
            text = {
                if (folders.isEmpty()) {
                    Text("No folders detected.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        folders.forEach { f ->
                            val excluded = f.path in settings.excludedFolders
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(AppShapes.SmallCard)
                                    .clickable {
                                        vm.updateSettings { s ->
                                            s.copy(excludedFolders = if (excluded) s.excludedFolders - f.path else s.excludedFolders + f.path)
                                        }
                                    }
                                    .padding(vertical = Dimens.Space4),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(excluded, null)
                                Column(Modifier.padding(start = Dimens.Space8)) {
                                    Text(f.name, maxLines = 1, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "${f.songs.size} songs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFolders = false }) { Text("Done") } },
        )
    }

    if (showHidden) {
        AlertDialog(
            onDismissRequest = { showHidden = false },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Hidden songs", style = MaterialTheme.typography.titleLarge) },
            text = {
                if (hidden.isEmpty()) Text("No hidden songs.", style = MaterialTheme.typography.bodyMedium)
                else Column(Modifier.verticalScroll(rememberScrollState())) {
                    hidden.forEach { s ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(s.title, Modifier.weight(1f), maxLines = 1, style = MaterialTheme.typography.bodyLarge)
                            TextButton(onClick = { vm.unhide(s) }) { Text("Unhide") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHidden = false }) { Text("Done") } },
        )
    }
}

@Composable
private fun ThemeDropdownItem(
    palette: Palette,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Text(
                text = palette.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(AppShapes.Pill)
                    .background(palette.background)
                    .border(
                        width = if (selected) 2.dp else Dimens.BorderHairline,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = AppShapes.Pill,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Spacer(
                    Modifier
                        .size(10.dp)
                        .clip(AppShapes.Pill)
                        .background(palette.primary),
                )
            }
        },
        trailingIcon = {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(Dimens.SmallIconSize),
                )
            }
        },
        onClick = onSelect,
    )
}

@Composable
fun ThemesScreen(vm: PlayerViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()
    var dim by remember(settings.dim) { mutableFloatStateOf(settings.dim) }
    val activeTheme = remember(settings.themeId) { resolvePalette(settings.themeId) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.setCustomBackground(uri)
    }
    val pickImage = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    )

    Column(Modifier.fillMaxSize()) {
        TopBar("Themes & backgrounds", onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = LocalBottomContentPadding.current),
        ) {
            SectionHeader("Colors")
            SettingsGroupCard {
                Column(
                    Modifier.padding(Dimens.ScreenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    listOf("Dark" to DarkPalettes, "Light" to LightPalettes).forEachIndexed { grpIdx, (groupTitle, list) ->
                        if (grpIdx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Text(
                            text = groupTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        list.chunked(3).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                                row.forEach { pal ->
                                    val selected = activeTheme.id == pal.id
                                    Column(
                                        Modifier.weight(1f).clickable { vm.updateSettings { it.copy(themeId = pal.id) } },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Row(
                                            Modifier
                                                .size(Dimens.ThemeSwatchSize)
                                                .clip(AppShapes.Pill)
                                                .background(pal.background)
                                                .border(
                                                    width = if (selected) Dimens.BorderSelected else Dimens.BorderHairline,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                    shape = AppShapes.Pill,
                                                ),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Spacer(
                                                Modifier
                                                    .size(Dimens.ThemeSwatchInner)
                                                    .clip(AppShapes.Pill)
                                                    .background(pal.primary),
                                            )
                                        }
                                        Spacer(Modifier.height(Dimens.Space4))
                                        Text(
                                            text = pal.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = TextAlign.Center,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                        )
                                    }
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader("Player style")
            SettingsGroupCard {
                val activeStyle = PlayerStyle.fromKey(settings.playerStyle)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(Dimens.ScreenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    PlayerStyle.entries.forEach { style ->
                        val selected = activeStyle == style
                        FilterChip(
                            selected = selected,
                            onClick = { vm.updateSettings { it.copy(playerStyle = style.key) } },
                            label = { Text(style.label) },
                            shape = AppShapes.Pill,
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader("Player background")
            SettingsGroupCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(Dimens.ScreenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    listOf("plain" to "Plain", "blur" to "Blurred cover", "image" to "My image").forEach { (id, label) ->
                        val selected = settings.playerBg == id
                        FilterChip(
                            selected = selected,
                            onClick = { vm.updateSettings { it.copy(playerBg = id) } },
                            label = { Text(label) },
                            shape = AppShapes.Pill,
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader("App background")
            SettingsGroupCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(Dimens.ScreenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    listOf("none" to "None", "image" to "My image").forEach { (id, label) ->
                        val selected = settings.appBg == id
                        FilterChip(
                            selected = selected,
                            onClick = { vm.updateSettings { it.copy(appBg = id) } },
                            label = { Text(label) },
                            shape = AppShapes.Pill,
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Space8))
            SectionHeader("Custom image")
            SettingsGroupCard {
                Column(Modifier.padding(Dimens.ScreenHorizontal)) {
                    PillButton(
                        onClick = { pickImage() },
                        text = if (settings.bgVersion == 0) "Choose an image" else "Change image",
                        outlined = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(Dimens.Space12))
                    val overlayLabel = if (activeTheme.dark) "Darken image" else "Soften image"
                    Text("$overlayLabel: ${(dim * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                    AppSlider(
                        value = dim,
                        onValueChange = { dim = it },
                        onValueChangeFinished = { vm.updateSettings { it.copy(dim = dim) } },
                        valueRange = Dimens.MinBackdropDim..Dimens.MaxBackdropDim,
                        label = overlayLabel,
                        formatValue = { "${(it * 100).toInt()}%" },
                    )
                    Text(
                        text = "This image is only used inside this app. Covers you save into songs are separate.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
