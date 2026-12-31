package com.example.mymusic.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mymusic.EqEngine
import com.example.mymusic.PlayerStyle
import com.example.mymusic.PlayerViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private data class NavEntry(val screen: Screen, val depth: Int)

private const val UI_PREFS = "mymusic_ui_prefs"
private const val KEY_LAST_TAB = "last_main_tab"

private fun Screen.serialize(): String = when (this) {
    Screen.Home -> "home"
    is Screen.Detail -> "detail\n$kind\n$key"
    Screen.Search -> "search"
    Screen.Queue -> "queue"
    Screen.Settings -> "settings"
    Screen.Themes -> "themes"
    Screen.Recap -> "recap"
    Screen.Badges -> "badges"
    Screen.Transfer -> "transfer"
    Screen.BatteryHelp -> "battery_help"
    Screen.Widgets -> "widgets"
    Screen.About -> "about"
}

private fun deserializeScreen(raw: String): Screen {
    val parts = raw.split('\n', limit = 3)
    return when (parts.firstOrNull()) {
        "detail" -> Screen.Detail(parts.getOrElse(1) { "" }, parts.getOrElse(2) { "" })
        "search" -> Screen.Search
        "queue" -> Screen.Queue
        "settings" -> Screen.Settings
        "themes" -> Screen.Themes
        "recap" -> Screen.Recap
        "badges" -> Screen.Badges
        "transfer" -> Screen.Transfer
        "battery_help" -> Screen.BatteryHelp
        "widgets" -> Screen.Widgets
        "about" -> Screen.About
        else -> Screen.Home
    }
}

private fun checkNeedsAttention(ctx: Context): Boolean {
    val audioPerm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE
    val hasStorage = ContextCompat.checkSelfPermission(ctx, audioPerm) == PackageManager.PERMISSION_GRANTED
    val pm = ctx.getSystemService(PowerManager::class.java)
    val ignoringBattery = pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
    return !hasStorage || !ignoringBattery
}

@Composable
fun App(
    vm: PlayerViewModel,
    openNowPlaying: StateFlow<Int> = MutableStateFlow(0),
    showColdIntroInitial: Boolean = false,
    splashExited: StateFlow<Boolean> = MutableStateFlow(true),
) {
    val ctx = LocalContext.current
    val settings by vm.settings.collectAsState()
    var showColdIntro by remember { mutableStateOf(showColdIntroInitial && !isReduceMotionEnabled(ctx)) }
    val hasSplashExited by splashExited.collectAsState()
    val audioPerm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, audioPerm) == PackageManager.PERMISSION_GRANTED)
    }
    var needsAttention by remember { mutableStateOf(checkNeedsAttention(ctx)) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = it[audioPerm] == true
        needsAttention = checkNeedsAttention(ctx)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, audioPerm) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = ContextCompat.checkSelfPermission(ctx, audioPerm) == PackageManager.PERMISSION_GRANTED
                needsAttention = checkNeedsAttention(ctx)
            } else if (event == Lifecycle.Event.ON_STOP) {
                vm.saveSnapshotNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(granted) { if (granted) vm.loadLibrary() }

    MyMusicTheme(settings) {
        val darkTheme = isDarkPalette(settings)
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                if (settings.appBg == "image") {
                    val bg by rememberCustomBg(settings.bgVersion)
                    bg?.let {
                        Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(customBackgroundOverlayColor(settings)),
                        )
                    }
                }
                if (granted) {
                    Main(vm, darkTheme, showColdIntro, needsAttention, openNowPlaying)
                } else {
                    SystemBarsEffect(darkTheme || showColdIntro)
                    NoPermissionState(
                        onRequestPermission = {
                            val wanted = buildList {
                                add(audioPerm)
                                if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            permLauncher.launch(wanted.toTypedArray())
                        },
                        onOpenSettings = {
                            ctx.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", ctx.packageName, null),
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        },
                    )
                }

                AnimatedVisibility(
                    visible = showColdIntro,
                    enter = EnterTransition.None,
                    exit = fadeOut(tween(250)),
                ) {
                    ColdStartIntro(
                        splashExited = hasSplashExited,
                        onFinish = { showColdIntro = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun Main(
    vm: PlayerViewModel,
    darkTheme: Boolean,
    forceDarkBars: Boolean,
    needsAttention: Boolean,
    openNowPlaying: StateFlow<Int>,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ui by vm.ui.collectAsState()
    val artVersion by vm.artVersion.collectAsState()
    val busy by vm.busy.collectAsState()
    val settings by vm.settings.collectAsState()
    val sleepState by vm.sleepState.collectAsState()
    val sleep = if (sleepState.active) sleepState.remainingMs else null
    val recap by vm.currentMonthRecap.collectAsState()
    val history by vm.history.collectAsState()
    val monthlyTimeMs by vm.monthlyTimeMs.collectAsState()

    val snack = remember { SnackbarHostState() }
    val dialogs = remember { DialogState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    val stack = rememberSaveable(
        saver = listSaver(
            save = { list -> list.map { it.serialize() } },
            restore = { saved ->
                mutableStateListOf<Screen>().apply {
                    addAll(saved.map(::deserializeScreen).ifEmpty { listOf(Screen.Home) })
                }
            },
        ),
    ) { mutableStateListOf<Screen>(Screen.Home) }

    val uiPrefs = remember { ctx.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }
    var selectedTab by rememberSaveable {
        mutableIntStateOf(uiPrefs.getInt(KEY_LAST_TAB, 0).coerceIn(0, mainTabs.lastIndex))
    }
    val tabHistory = remember { mutableStateListOf(selectedTab) }
    fun selectTab(tabIndex: Int) {
        val clamped = tabIndex.coerceIn(0, mainTabs.lastIndex)
        if (selectedTab != clamped) {
            selectedTab = clamped
            uiPrefs.edit().putInt(KEY_LAST_TAB, clamped).apply()
            if (tabHistory.lastOrNull() != clamped) {
                tabHistory.add(clamped)
                if (tabHistory.size > 20) tabHistory.removeAt(0)
            }
        }
    }

    var showNow by rememberSaveable { mutableStateOf(false) }
    var nowPlayingThemePickerOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showNow) {
        if (!showNow) nowPlayingThemePickerOpen = false
    }
    var showEqSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var eqPresetLabel by remember { mutableStateOf(readUiEqPreset(ctx)) }

    val openNowCount by openNowPlaying.collectAsState()
    var handledOpenCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        vm.ensureConnected()
    }
    LaunchedEffect(openNowCount, ui.current) {
        if (openNowCount > handledOpenCount && ui.current != null) {
            handledOpenCount = openNowCount
            showNow = true
        }
    }
    LaunchedEffect(showEqSheet, drawerState.isOpen) {
        eqPresetLabel = readUiEqPreset(ctx)
    }

    val activePlayerStyle = PlayerStyle.fromKey(settings.playerStyle)
    val hasNowPlayingCustomBg = settings.playerBg == "image" && settings.bgVersion > 0
    val isCropping = dialogs.cropTarget != null && dialogs.cropImageUri != null
    val useDarkSystemBars = when {
        forceDarkBars || isCropping -> true
        showNow && ui.current != null ->
            nowPlayingThemePickerOpen || activePlayerStyle != PlayerStyle.LIGHT || hasNowPlayingCustomBg
        else -> darkTheme
    }
    SystemBarsEffect(useDarkSystemBars)

    val current = stack.last()
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showMiniPlayer = ui.queue.isNotEmpty() && ui.current != null && !showNow && !isImeVisible

    val navigate: (Screen) -> Unit = { target ->
        showNow = false
        if (stack.last() != target) stack.add(target)
    }
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

    // Back button closes drawer first, then Now Playing, then screen stack, then tab history.
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && showNow) {
        showNow = false
    }
    BackHandler(enabled = !drawerState.isOpen && !showNow && (stack.size > 1 || tabHistory.size > 1)) {
        if (stack.size > 1) {
            pop()
        } else if (tabHistory.size > 1) {
            tabHistory.removeAt(tabHistory.lastIndex)
            val prevTab = tabHistory.last()
            selectedTab = prevTab
            uiPrefs.edit().putInt(KEY_LAST_TAB, prevTab).apply()
        }
    }

    // System dialog: "Allow MyMusic to modify these files?"
    val writeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        vm.onWriteResult(it.resultCode == Activity.RESULT_OK)
    }
    LaunchedEffect(Unit) { vm.writeRequests.collect { writeLauncher.launch(IntentSenderRequest.Builder(it).build()) } }
    LaunchedEffect(Unit) { vm.status.collect { snack.showSnackbar(it) } }

    val hasRecap = recap.totalPlays > 0 || history.isNotEmpty() || monthlyTimeMs.values.any { it > 0L }
    val monthName = recap.label.substringBeforeLast(" ").ifBlank { "This month" }

    val density = LocalDensity.current
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val estimatedMiniHeight = if (showMiniPlayer) Dimens.MiniPlayerHeight + Dimens.Space8 + navBarBottomInset else navBarBottomInset
    var measuredMiniPx by remember { mutableIntStateOf(0) }
    val bottomClearance = if (showMiniPlayer) {
        val hDp = if (measuredMiniPx > 0) with(density) { measuredMiniPx.toDp() } else estimatedMiniHeight
        maxOf(hDp, estimatedMiniHeight) + Dimens.Space16
    } else {
        navBarBottomInset + Dimens.Space16
    }

    val labelController = remember { ButtonLabelController() }

    CompositionLocalProvider(LocalButtonLabelController provides labelController) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !showNow && stack.size == 1,
            drawerContent = {
                AppSideDrawerSheet(
                    settings = settings,
                    monthName = monthName,
                    hasRecap = hasRecap,
                    needsAttention = needsAttention,
                    eqPreset = eqPresetLabel,
                    sleepState = sleepState,
                    onLibrary = {
                        scope.launch { drawerState.close() }
                        if (stack.size > 1) {
                            stack.clear()
                            stack.add(Screen.Home)
                        }
                    },
                    onSettings = { scope.launch { drawerState.close() }; navigate(Screen.Settings) },
                    onRecap = { scope.launch { drawerState.close() }; navigate(Screen.Recap) },
                    onEqualizer = { scope.launch { drawerState.close() }; showEqSheet = true },
                    onSleepTimer = { scope.launch { drawerState.close() }; showSleepSheet = true },
                    onBatteryHelp = { scope.launch { drawerState.close() }; navigate(Screen.BatteryHelp) },
                    onThemes = { scope.launch { drawerState.close() }; navigate(Screen.Themes) },
                    onWidgets = { scope.launch { drawerState.close() }; navigate(Screen.Widgets) },
                    onTransfer = { scope.launch { drawerState.close() }; navigate(Screen.Transfer) },
                    onBadges = { scope.launch { drawerState.close() }; navigate(Screen.Badges) },
                    onBackupRestore = { scope.launch { drawerState.close() }; showBackupSheet = true },
                    onAbout = { scope.launch { drawerState.close() }; navigate(Screen.About) },
                )
            },
        ) {
            Box(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalBottomContentPadding provides bottomClearance) {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                ) { pad ->
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .padding(pad)
                        .then(if (!showMiniPlayer) Modifier.imePadding() else Modifier)
                    AnimatedContent(
                        targetState = NavEntry(current, stack.size),
                        modifier = contentModifier,
                        transitionSpec = {
                            val push = targetState.depth > initialState.depth
                            val popBack = targetState.depth < initialState.depth
                            when {
                                push -> (slideInHorizontally(tween(240)) { it / 4 } + fadeIn(tween(240))) togetherWith
                                    (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(180)))
                                popBack -> (slideInHorizontally(tween(240)) { -it / 4 } + fadeIn(tween(240))) togetherWith
                                    (slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(180)))
                                else -> fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                            }
                        },
                        label = "screenTransition",
                    ) { entry ->
                        val backAction: (() -> Unit)? = if (entry.depth > 1) pop else null
                        when (val s = entry.screen) {
                            Screen.Home -> MainTabsScreen(
                                vm = vm,
                                ui = ui,
                                artVersion = artVersion,
                                dialogs = dialogs,
                                selectedTab = selectedTab,
                                onSelectTab = ::selectTab,
                                showRecapPill = hasRecap,
                                needsAttention = needsAttention,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                nav = navigate,
                            )
                            is Screen.Detail -> DetailScreen(vm, ui, artVersion, dialogs, s.kind, s.key, pop)
                            Screen.Search -> SearchScreen(vm, ui, artVersion, dialogs, navigate, backAction)
                            Screen.Queue -> QueueScreen(vm, ui, artVersion, pop)
                            Screen.Settings -> SettingsScreen(vm, navigate, backAction)
                            Screen.Themes -> ThemesScreen(vm, pop)
                            Screen.Recap -> RecapScreen(vm, artVersion, navigate, pop)
                            Screen.Badges -> BadgesScreen(vm, pop)
                            Screen.Transfer -> TransferScreen(vm, backAction)
                            Screen.BatteryHelp -> BatteryHelpScreen(pop)
                            Screen.Widgets -> WidgetsScreen(vm, pop)
                            Screen.About -> AboutScreen(pop, vm::notify)
                        }
                    }
                }
            }

            // Floating glass pill mini player
            AnimatedVisibility(
                visible = showMiniPlayer,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                enter = slideInVertically(tween(220)) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(160)),
            ) {
                ui.current?.let { song ->
                    Box(Modifier.onSizeChanged { measuredMiniPx = it.height }) {
                        MiniPlayer(
                            song = song,
                            ui = ui,
                            artVersion = artVersion,
                            vm = vm,
                            onOpen = { showNow = true },
                            onQueue = { navigate(Screen.Queue) },
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showNow && ui.current != null,
                enter = slideInVertically(tween(260)) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(240)) { it } + fadeOut(tween(180)),
            ) {
                ui.current?.let { song ->
                    NowPlaying(
                        song = song,
                        ui = ui,
                        artVersion = artVersion,
                        settings = settings,
                        vm = vm,
                        dialogs = dialogs,
                        onQueue = { navigate(Screen.Queue) },
                        onGoToAlbum = { albumId ->
                            showNow = false
                            navigate(Screen.Detail("album", albumId.toString()))
                        },
                        onHideSong = { target ->
                            vm.hide(target, quiet = true)
                            val idx = ui.index
                            if (ui.queue.size > 1 && idx in ui.queue.indices) {
                                vm.removeFromQueue(idx)
                            } else {
                                showNow = false
                                vm.clearQueue()
                            }
                            scope.launch {
                                val res = snack.showSnackbar(
                                    message = "Hidden \"${target.title}\"",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Long,
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    vm.unhide(target)
                                }
                            }
                        },
                        onOpenSettings = {
                            showNow = false
                            navigate(Screen.Settings)
                        },
                        onThemePickerVisibleChange = { nowPlayingThemePickerOpen = it },
                        onClose = { showNow = false },
                    )
                }
            }

            if (showEqSheet) {
                EqualizerDialog(
                    onStateChanged = { _, label ->
                        if (label != null) {
                            ctx.getSharedPreferences("eq_ui", Context.MODE_PRIVATE).edit().putString("preset_label", label).apply()
                            eqPresetLabel = label
                        }
                    },
                    onDismiss = {
                        eqPresetLabel = readUiEqPreset(ctx)
                        showEqSheet = false
                    },
                )
            }

            if (showSleepSheet) {
                SleepTimerSheet(
                    sleepState = sleepState,
                    onStartDuration = { ms -> vm.startSleepTimerDuration(ms); showSleepSheet = false },
                    onStartSongEnd = { vm.startSleepTimerEndOfSong(); showSleepSheet = false },
                    onStopTimer = { vm.cancelSleepTimer(); showSleepSheet = false },
                    onDismiss = { showSleepSheet = false },
                )
            }

            if (showBackupSheet) {
                BackupRestoreSheet(vm = vm, onDismiss = { showBackupSheet = false })
            }

            DialogsHost(vm, dialogs, navigate)

            // Glassmorphism notices anchored near the top so play controls stay uncovered
            GlassNoticeHost(
                hostState = snack,
                inNowPlaying = showNow && ui.current != null,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // 1-second glassmorphism button name labels above tapped icon-only buttons
            ButtonLabelOverlay(labelController)

            busy?.let { msg ->
                LoadingState(message = msg, scrim = true)
            }
        }
    }
    }
}
