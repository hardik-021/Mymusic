package com.example.mymusic.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mymusic.PlayerViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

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
    LaunchedEffect(granted) { if (granted) vm.loadLibrary() }

    MyMusicTheme(settings) {
        val darkTheme = isDarkPalette(settings)
        val contentColor = if (settings.appBg == "image") Color.White else MaterialTheme.colorScheme.onBackground
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                if (settings.appBg == "image") {
                    val bg by rememberCustomBg(settings.bgVersion)
                    bg?.let {
                        Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = settings.dim)))
                    }
                }
                if (granted) {
                    Main(vm, darkTheme, openNowPlaying)
                } else {
                    SystemBarsEffect(darkTheme)
                    Column(
                        Modifier.fillMaxSize().systemBarsPadding().padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("MyMusic needs access to your audio files.", textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = {
                            val wanted = buildList {
                                add(audioPerm)
                                if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            permLauncher.launch(wanted.toTypedArray())
                        }) { Text("Allow") }
                    }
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
    val stack = remember { mutableStateListOf<Screen>(Screen.Home) }
    var showNow by remember { mutableStateOf(false) }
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

    val nowPlayingDark = showNow && ui.current != null && (darkTheme || settings.playerBg != "plain")
    SystemBarsEffect(darkTheme || nowPlayingDark)

    // Navigating always closes the full-screen player first.
    val navigate: (Screen) -> Unit = { showNow = false; stack.add(it) }
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

    BackHandler(enabled = showNow) { showNow = false }
    BackHandler(enabled = !showNow && stack.size > 1) { pop() }

    // System dialog: "Allow MyMusic to modify these files?"
    val writeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        vm.onWriteResult(it.resultCode == Activity.RESULT_OK)
    }
    LaunchedEffect(Unit) { vm.writeRequests.collect { writeLauncher.launch(IntentSenderRequest.Builder(it).build()) } }
    LaunchedEffect(Unit) { vm.status.collect { snack.showSnackbar(it) } }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snack) },
            bottomBar = {
                ui.current?.let { MiniPlayer(it, ui, artVersion, vm) { showNow = true } }
            }
        ) { pad ->
            Box(
                Modifier.padding(pad).then(if (ui.current == null) Modifier.navigationBarsPadding() else Modifier)
            ) {
                when (val s = stack.last()) {
                    Screen.Home -> HomeScreen(vm, ui, artVersion, dialogs, navigate)
                    is Screen.Detail -> DetailScreen(vm, ui, artVersion, dialogs, s.kind, s.key, pop)
                    Screen.Search -> SearchScreen(vm, ui, artVersion, dialogs, navigate, pop)
                    Screen.Queue -> QueueScreen(vm, ui, artVersion, pop)
                    Screen.Settings -> SettingsScreen(vm, navigate, pop)
                    Screen.Themes -> ThemesScreen(vm, pop)
                    Screen.Recap -> RecapScreen(vm, artVersion, navigate, pop)
                    Screen.Badges -> BadgesScreen(vm, pop)
                    Screen.Transfer -> TransferScreen(vm, pop)
                }
            }
        }

        ui.current?.let { song ->
            if (showNow) {
                NowPlaying(song, ui, artVersion, settings, vm, dialogs, onQueue = { navigate(Screen.Queue) }, onClose = { showNow = false })
            }
        }

        DialogsHost(vm, dialogs, navigate)

        busy?.let { msg ->
            Surface(Modifier.fillMaxSize(), color = Color.Black.copy(alpha = 0.55f)) {
                Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(msg, color = Color.White)
                }
            }
        }
    }
}
