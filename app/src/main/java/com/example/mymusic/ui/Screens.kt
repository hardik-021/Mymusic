package com.example.mymusic.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.example.mymusic.PlayerViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private data class NavEntry(val screen: Screen, val depth: Int)

private fun Screen.serialize(): String = when (this) {
    Screen.Home -> "home"
    Screen.Library -> "library"
    is Screen.Detail -> "detail\n$kind\n$key"
    Screen.Search -> "search"
    Screen.Queue -> "queue"
    Screen.Settings -> "settings"
    Screen.Themes -> "themes"
    Screen.Recap -> "recap"
    Screen.Badges -> "badges"
    Screen.Transfer -> "transfer"
}

private fun deserializeScreen(raw: String): Screen {
    val parts = raw.split('\n', limit = 3)
    return when (parts.firstOrNull()) {
        "library" -> Screen.Library
        "detail" -> Screen.Detail(parts.getOrElse(1) { "" }, parts.getOrElse(2) { "" })
        "search" -> Screen.Search
        "queue" -> Screen.Queue
        "settings" -> Screen.Settings
        "themes" -> Screen.Themes
        "recap" -> Screen.Recap
        "badges" -> Screen.Badges
        "transfer" -> Screen.Transfer
        else -> Screen.Home
    }
}

private fun Screen.tabOrder(): Int = when (this) {
    Screen.Home -> 0
    Screen.Library -> 1
    Screen.Search -> 2
    Screen.Transfer -> 3
    Screen.Settings -> 4
    else -> 10
}

@Composable
fun App(vm: PlayerViewModel, openNowPlaying: StateFlow<Int> = MutableStateFlow(0)) {
    val ctx = LocalContext.current
    val settings by vm.settings.collectAsState()
    val audioPerm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, audioPerm) == PackageManager.PERMISSION_GRANTED)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = it[audioPerm] == true
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, audioPerm) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = ContextCompat.checkSelfPermission(ctx, audioPerm) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(granted) { if (granted) vm.loadLibrary() }

    MyMusicTheme(settings) {
        val darkTheme = isDarkPalette(settings)
        val contentColor = if (settings.appBg == "image") AppColors.OnOverlay else MaterialTheme.colorScheme.onBackground
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                if (settings.appBg == "image") {
                    val bg by rememberCustomBg(settings.bgVersion)
                    bg?.let {
                        Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(Modifier.fillMaxSize().background(AppColors.Scrim.copy(alpha = settings.dim)))
                    }
                }
                if (granted) {
                    Main(vm, darkTheme, openNowPlaying)
                } else {
                    SystemBarsEffect(darkTheme)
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
            }
        }
    }
}

@Composable
private fun Main(vm: PlayerViewModel, darkTheme: Boolean, openNowPlaying: StateFlow<Int>) {
    val ui by vm.ui.collectAsState()
    val artVersion by vm.artVersion.collectAsState()
    val busy by vm.busy.collectAsState()
    val settings by vm.settings.collectAsState()
    val snack = remember { SnackbarHostState() }
    val dialogs = remember { DialogState() }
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
    var showNow by rememberSaveable { mutableStateOf(false) }
    var libraryTab by rememberSaveable { mutableIntStateOf(0) }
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

    val nowPlayingDark = showNow && ui.current != null && (darkTheme || (settings.playerBg == "image" && settings.bgVersion > 0))
    SystemBarsEffect(darkTheme || nowPlayingDark)

    val current = stack.last()
    val isRoot = stack.size == 1
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showBottomNav = isRoot && !showNow && !isImeVisible
    val showMiniPlayer = ui.current != null && !showNow && !isImeVisible

    // Navigating always closes the full-screen player first.
    val selectRoot: (Screen) -> Unit = { target ->
        showNow = false
        if (stack.size != 1 || stack.first() != target) {
            stack.clear()
            stack.add(target)
        }
    }
    val navigate: (Screen) -> Unit = { target ->
        showNow = false
        if (stack.last() != target) stack.add(target)
    }
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

    BackHandler(enabled = showNow) { showNow = false }
    BackHandler(enabled = !showNow && (stack.size > 1 || stack.first() != Screen.Home)) {
        if (stack.size > 1) {
            pop()
        } else {
            stack.clear()
            stack.add(Screen.Home)
        }
    }

    // System dialog: "Allow MyMusic to modify these files?"
    val writeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        vm.onWriteResult(it.resultCode == Activity.RESULT_OK)
    }
    LaunchedEffect(Unit) { vm.writeRequests.collect { writeLauncher.launch(IntentSenderRequest.Builder(it).build()) } }
    LaunchedEffect(Unit) { vm.status.collect { snack.showSnackbar(it) } }

    val density = LocalDensity.current
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val estimatedDockHeight = when {
        showMiniPlayer && showBottomNav ->
            Dimens.BottomNavHeight + Dimens.MiniPlayerHeight + Dimens.BottomDockGap + Dimens.BottomDockPadding + Dimens.Space4 + navBarBottomInset
        showBottomNav ->
            Dimens.BottomNavHeight + Dimens.BottomDockPadding + Dimens.Space4 + navBarBottomInset
        showMiniPlayer ->
            Dimens.MiniPlayerHeight + Dimens.BottomDockPadding + Dimens.Space4 + navBarBottomInset
        else -> navBarBottomInset
    }
    var measuredDockHeightPx by remember { mutableIntStateOf(0) }
    val dockClearance = if (showMiniPlayer || showBottomNav) {
        val dockDp = if (measuredDockHeightPx > 0) with(density) { measuredDockHeightPx.toDp() } else estimatedDockHeight
        maxOf(dockDp, estimatedDockHeight) + Dimens.Space16
    } else {
        navBarBottomInset + Dimens.Space16
    }

    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalBottomContentPadding provides dockClearance) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snack,
                        modifier = Modifier.padding(bottom = (dockClearance - Dimens.Space8).coerceAtLeast(Dimens.Space8)),
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = AppShapes.SmallCard,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            actionColor = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            ) { pad ->
                val contentModifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .then(
                        if (!showMiniPlayer && !showBottomNav) Modifier.imePadding()
                        else Modifier,
                    )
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
                            else -> {
                                val dir = if (targetState.screen.tabOrder() >= initialState.screen.tabOrder()) 1 else -1
                                (slideInHorizontally(tween(220)) { dir * it / 8 } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(200)) { -dir * it / 8 } + fadeOut(tween(160)))
                            }
                        }
                    },
                    label = "screenTransition",
                ) { entry ->
                    val backAction: (() -> Unit)? = if (entry.depth > 1) pop else null
                    when (val s = entry.screen) {
                        Screen.Home -> HomeScreen(vm, artVersion, navigate)
                        Screen.Library -> LibraryScreen(
                            vm = vm,
                            ui = ui,
                            artVersion = artVersion,
                            dialogs = dialogs,
                            initialTab = libraryTab,
                            onTabChange = { libraryTab = it },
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
                    }
                }
            }
        }

        if (showMiniPlayer || showBottomNav) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { measuredDockHeightPx = it.height }
                    .navigationBarsPadding()
                    .padding(
                        start = Dimens.ScreenHorizontal,
                        end = Dimens.ScreenHorizontal,
                        top = Dimens.Space4,
                        bottom = Dimens.BottomDockPadding,
                    ),
                verticalArrangement = Arrangement.spacedBy(Dimens.BottomDockGap),
            ) {
                AnimatedVisibility(
                    visible = showMiniPlayer,
                    enter = slideInVertically(tween(220)) { it } + fadeIn(tween(200)),
                    exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(160)),
                ) {
                    ui.current?.let { MiniPlayer(it, ui, artVersion, vm, onOpen = { showNow = true }) }
                }
                AnimatedVisibility(
                    visible = showBottomNav,
                    enter = slideInVertically(tween(220)) { it } + fadeIn(tween(200)),
                    exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(160)),
                ) {
                    FloatingBottomNav(current = current, onSelect = selectRoot)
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
                    onClose = { showNow = false },
                )
            }
        }

        DialogsHost(vm, dialogs, navigate)

        busy?.let { msg ->
            LoadingState(message = msg, scrim = true)
        }
    }
}
