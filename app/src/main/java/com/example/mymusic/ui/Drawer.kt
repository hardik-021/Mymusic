package com.example.mymusic.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusic.MusicWidgetProvider
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.R
import com.example.mymusic.SleepTimerState
import com.example.mymusic.Settings as AppSettings

@Composable
fun AppSideDrawerSheet(
    settings: AppSettings,
    monthName: String,
    hasRecap: Boolean,
    needsAttention: Boolean,
    eqPreset: String,
    sleepState: SleepTimerState,
    onLibrary: () -> Unit,
    onSettings: () -> Unit,
    onRecap: () -> Unit,
    onEqualizer: () -> Unit,
    onSleepTimer: () -> Unit,
    onBatteryHelp: () -> Unit,
    onThemes: () -> Unit,
    onWidgets: () -> Unit,
    onTransfer: () -> Unit,
    onBadges: () -> Unit,
    onBackupRestore: () -> Unit,
    onAbout: () -> Unit,
) {
    BoxWithConstraints {
        val drawerWidth = maxWidth * Dimens.DrawerWidthFraction
        ModalDrawerSheet(
            modifier = Modifier.width(drawerWidth).fillMaxHeight(),
            drawerContainerColor = MaterialTheme.colorScheme.surface,
            drawerContentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Box(Modifier.fillMaxSize()) {
                if (settings.appBg == "image") {
                    val bg by rememberCustomBg(settings.bgVersion)
                    bg?.let {
                        Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(Modifier.fillMaxSize().background(customBackgroundOverlayColor(settings)))
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = Dimens.Space16),
                ) {
                    // Header: logo + "MyMusic"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.Space20, vertical = Dimens.Space12),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "MyMusic",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(AppShapes.Pill)
                                .background(AppColors.LogoCircleBackground),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_brand_logo),
                                contentDescription = "MyMusic logo",
                                modifier = Modifier.size(34.dp),
                                contentScale = ContentScale.Fit,
                            )
                        }
                    }

                    // Gradient Music Recap card
                    Surface(
                        onClick = onRecap,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.Space16, vertical = Dimens.Space10),
                        shape = AppShapes.SmallCard,
                        color = Color.Transparent,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(AppColors.RecapGradientStart, AppColors.RecapGradientEnd),
                                    ),
                                )
                                .padding(horizontal = Dimens.Space16, vertical = Dimens.Space14),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Music Recap ✨",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AppColors.OnOverlay,
                                )
                                Spacer(Modifier.height(Dimens.Space4))
                                Text(
                                    text = if (hasRecap) "Get your $monthName recap now!" else "Play music to unlock your $monthName recap",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AppColors.OnOverlay.copy(alpha = 0.88f),
                                )
                            }
                            Spacer(Modifier.width(Dimens.Space10))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(AppShapes.Pill)
                                    .background(AppColors.OnOverlay.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open recap",
                                    tint = AppColors.OnOverlay,
                                    modifier = Modifier.size(Dimens.SmallIconSize),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(Dimens.Space6))

                    DrawerMenuRow(
                        icon = Icons.Default.LibraryMusic,
                        label = "Library",
                        onClick = onLibrary,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        showAlertDot = needsAttention,
                        onClick = onSettings,
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = Dimens.Space20, vertical = Dimens.Space8),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    DrawerMenuRow(
                        icon = Icons.Default.Equalizer,
                        label = "Equalizer",
                        trailingText = eqPreset,
                        onClick = onEqualizer,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Bedtime,
                        label = "Sleep timer",
                        trailingText = when {
                            !sleepState.active -> null
                            sleepState.stopAtSongEnd -> sleepState.remainingMs?.let { "Song end • ${fmtTime(it)}" } ?: "Song end"
                            else -> sleepState.remainingMs?.let(::fmtTime) ?: "On"
                        },
                        onClick = onSleepTimer,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Shield,
                        label = "Music stops playing?",
                        onClick = onBatteryHelp,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Checkroom,
                        label = "Skin theme",
                        customIcon = { SkinThemeIcon(Modifier.size(Dimens.BannerIconSize)) },
                        onClick = onThemes,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Widgets,
                        label = "Widgets",
                        onClick = onWidgets,
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = Dimens.Space20, vertical = Dimens.Space8),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    DrawerMenuRow(
                        icon = Icons.Default.QrCode2,
                        label = "Phone-to-phone transfer",
                        onClick = onTransfer,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.EmojiEvents,
                        label = "Listening badges",
                        onClick = onBadges,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Backup,
                        label = "Backup and restore",
                        onClick = onBackupRestore,
                    )
                    DrawerMenuRow(
                        icon = Icons.Default.Info,
                        label = stringResource(R.string.about_title),
                        onClick = onAbout,
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    label: String,
    trailingText: String? = null,
    showAlertDot: Boolean = false,
    customIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.Space20, vertical = Dimens.Space14),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (customIcon != null) {
            customIcon()
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Dimens.BannerIconSize),
            )
        }
        Spacer(Modifier.width(Dimens.Space16))
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(Dimens.Space8))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showAlertDot) {
            Spacer(Modifier.width(Dimens.Space8))
            Box(
                modifier = Modifier
                    .size(Dimens.BadgeDotSize)
                    .clip(AppShapes.Pill)
                    .background(AppColors.AlertBadgeRed),
            )
        }
    }
}

@Composable
fun BatteryHelpScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val pm = ctx.getSystemService(PowerManager::class.java)
    var ignoring by remember { mutableStateOf(pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, pm) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                ignoring = pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Music stops playing?", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12)
                .padding(bottom = LocalBottomContentPadding.current),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space14),
        ) {
            Surface(
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(Dimens.CardPadding), verticalArrangement = Arrangement.spacedBy(Dimens.Space10)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        Icon(
                            imageVector = if (ignoring) Icons.Default.CheckCircle else Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (ignoring) MaterialTheme.colorScheme.primary else AppColors.AlertBadgeRed,
                            modifier = Modifier.size(Dimens.BannerIconSize),
                        )
                        Column {
                            Text(
                                text = if (ignoring) "Unrestricted background playback enabled" else "Battery optimization is active",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (ignoring) "Android will not pause MyMusic while the screen is off."
                                else "Some phones pause background music to save battery.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = "Allowing MyMusic to run without battery restrictions prevents Android from closing playback when the screen locks or after a few minutes in the background.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PillButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            val fallback = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", ctx.packageName, null),
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { ctx.startActivity(intent) }.onFailure { ctx.startActivity(fallback) }
                        },
                        text = "Open battery optimization settings",
                        icon = Icons.Default.Settings,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetsScreen(vm: PlayerViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val ui by vm.ui.collectAsState()
    val artVersion by vm.artVersion.collectAsState()
    val mgr = AppWidgetManager.getInstance(ctx)
    val canPin = mgr.isRequestPinAppWidgetSupported

    Column(Modifier.fillMaxSize()) {
        TopBar("Widgets", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12)
                .padding(bottom = LocalBottomContentPadding.current),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space14),
        ) {
            Surface(
                shape = AppShapes.Card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(Dimens.CardPadding), verticalArrangement = Arrangement.spacedBy(Dimens.Space14)) {
                    Text("Player Widget", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Control playback, skip tracks, and see the current song cover straight from your home screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    // Widget visual preview matching 4x2 Circular layout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppShapes.Card)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0D6A71), Color(0xFF225C5F), Color(0xFF556058)),
                                ),
                            )
                            .padding(Dimens.Space16),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AlbumArt(
                                song = ui.current,
                                version = artVersion,
                                px = 192,
                                modifier = Modifier.size(76.dp),
                                corner = Dimens.CircleClipRadius,
                            )
                            Spacer(Modifier.width(Dimens.Space14))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = ui.current?.title ?: "MyMusic Player",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                                Text(
                                    text = ui.current?.displayArtist() ?: "Ready to play",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Spacer(Modifier.height(Dimens.Space8))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(AppShapes.Pill)
                                        .background(Color.White.copy(alpha = 0.30f)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.35f)
                                            .fillMaxHeight()
                                            .clip(AppShapes.Pill)
                                            .background(Color.White),
                                    )
                                }
                                Spacer(Modifier.height(Dimens.Space10))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.SkipPrevious, null, tint = Color.White)
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(AppShapes.Pill)
                                            .background(Color(0xFFF5820D)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (ui.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Icon(Icons.Default.SkipNext, null, tint = Color.White)
                                }
                            }
                        }
                    }

                    PillButton(
                        onClick = {
                            if (canPin) {
                                val provider = ComponentName(ctx, MusicWidgetProvider::class.java)
                                val ok = mgr.requestPinAppWidget(provider, null, null)
                                if (!ok) vm.notify("Your launcher declined automatic widget pinning — add it from the home screen widget picker.")
                            } else {
                                vm.notify("Long-press your home screen and open Widgets to add the MyMusic widget.")
                            }
                        },
                        text = "Add to home screen",
                        icon = Icons.AutoMirrored.Filled.AddToHomeScreen,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreSheet(
    vm: PlayerViewModel,
    onDismiss: () -> Unit,
) {
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri)
        onDismiss()
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri)
        onDismiss()
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.BottomSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.Space24),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Backup and restore", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onDismiss) { Text("Close") }
            }
            Text(
                text = "Save or restore your playlists, favorites, play counts, hidden songs, and settings as a JSON file.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PillButton(
                onClick = { exporter.launch("mymusic-backup.json") },
                text = "Back up",
                icon = Icons.Default.Backup,
                modifier = Modifier.fillMaxWidth(),
            )
            PillButton(
                onClick = { importer.launch(arrayOf("application/json", "*/*")) },
                text = "Restore",
                icon = Icons.Default.Restore,
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
