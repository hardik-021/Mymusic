package com.example.mymusic.ui

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.TransferEngine
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TransferScreen(vm: PlayerViewModel, onBack: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    val songs by vm.songs.collectAsState()
    val playlists by vm.playlists.collectAsState()
    val favorites by vm.favorites.collectAsState()
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf("send") } // send | receive

    // Sender state
    var includeAudio by remember { mutableStateOf(true) }
    var sender by remember { mutableStateOf<TransferEngine.SenderServer?>(null) }
    var senderIp by remember { mutableStateOf("") }
    var senderPort by remember { mutableIntStateOf(0) }
    var senderPin by remember { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var sendStatus by remember { mutableStateOf("Ready to share your library over Wi-Fi") }

    // Receiver state
    var hostInput by remember { mutableStateOf("") }
    var portInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var receiveBusy by remember { mutableStateOf(false) }
    var receiveStatus by remember { mutableStateOf("Scan the sender's QR code or enter address and PIN") }

    fun stopSender() {
        sender?.close()
        sender = null
        qrBitmap = null
    }

    fun startSender() {
        stopSender()
        val mainHandler = Handler(Looper.getMainLooper())
        val srv = TransferEngine.SenderServer(
            ctx = ctx.applicationContext,
            songs = songs,
            playlists = playlists,
            favorites = favorites,
            includeAudio = includeAudio,
            onStatus = { msg -> mainHandler.post { sendStatus = msg } },
        )
        srv.start()
        val ip = TransferEngine.findLocalIp()
        val payload = TransferEngine.buildQrPayload(ip, srv.port, srv.pin)
        sender = srv
        senderIp = ip
        senderPort = srv.port
        senderPin = srv.pin
        sendStatus = "Waiting for receiver on $ip:${srv.port}…"
        scope.launch {
            qrBitmap = withContext(Dispatchers.Default) { TransferEngine.generateQrBitmap(payload, 512) }
        }
    }

    fun startReceive(host: String, port: Int, pin: String) {
        if (receiveBusy) return
        if (host.isBlank() || port !in 1..65535 || pin.isBlank()) {
            receiveStatus = "Enter a valid host IP, port, and 6-digit PIN"
            return
        }
        receiveBusy = true
        receiveStatus = "Connecting…"
        val mainHandler = Handler(Looper.getMainLooper())
        scope.launch {
            val res = TransferEngine.receiveFrom(
                ctx = ctx.applicationContext,
                host = host,
                port = port,
                pin = pin,
                existingSongs = songs,
                store = vm.store,
                onProgress = { msg -> mainHandler.post { receiveStatus = msg } },
            )
            receiveBusy = false
            res.onSuccess { s ->
                vm.loadLibrary()
                receiveStatus = buildString {
                    append("Transfer complete! ")
                    append("${s.songsImported} imported")
                    if (s.songsSkipped > 0) append(", ${s.songsSkipped} already on phone")
                    if (s.playlistsMerged > 0) append(", ${s.playlistsMerged} playlists synced")
                    if (s.favoritesAdded > 0) append(", ${s.favoritesAdded} favorites added")
                }
            }.onFailure { err ->
                receiveStatus = "Failed: ${err.message ?: err.javaClass.simpleName}"
            }
        }
    }

    fun launchCodeScanner() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
        val scanner = GmsBarcodeScanning.getClient(ctx, options)
        receiveStatus = "Opening Google code scanner…"
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val raw = barcode.rawValue.orEmpty()
                val parsed = TransferEngine.parseQrPayload(raw)
                if (parsed != null) {
                    hostInput = parsed.host
                    portInput = parsed.port.toString()
                    pinInput = parsed.pin
                    startReceive(parsed.host, parsed.port, parsed.pin)
                } else {
                    receiveStatus = "Scanned QR isn't a MyMusic transfer code"
                }
            }
            .addOnCanceledListener {
                receiveStatus = "QR scan cancelled"
            }
            .addOnFailureListener { err ->
                receiveStatus = "Scanner unavailable (${err.message ?: "use address and PIN below"})"
            }
    }

    DisposableEffect(Unit) {
        onDispose { stopSender() }
    }

    LaunchedEffect(mode) {
        if (mode == "send" && sender == null && songs.isNotEmpty()) {
            startSender()
        } else if (mode == "receive") {
            stopSender()
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Transfer", onBack, largeTitle = onBack == null)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space6),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space14),
        ) {
            val chipColors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            ) {
                FilterChip(
                    selected = mode == "send",
                    onClick = { mode = "send" },
                    label = { Text("Send music", style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.QrCode2, null, Modifier.size(Dimens.SmallIconSize)) },
                    shape = AppShapes.Pill,
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = mode == "send",
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
                FilterChip(
                    selected = mode == "receive",
                    onClick = { mode = "receive" },
                    label = { Text("Receive music", style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.QrCodeScanner, null, Modifier.size(Dimens.SmallIconSize)) },
                    shape = AppShapes.Pill,
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = mode == "receive",
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }

            if (mode == "send") {
                Surface(
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = Dimens.CardPaddingCompact, vertical = Dimens.Space12),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Include audio files", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (includeAudio) "${songs.size} songs, ${playlists.size} playlists, favorites"
                                else "Playlists & favorites only (match existing files)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = includeAudio,
                            onCheckedChange = {
                                includeAudio = it
                                startSender()
                            },
                        )
                    }
                }

                if (sender != null) {
                    Surface(
                        shape = AppShapes.Card,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(Dimens.CardPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                        ) {
                            Text(
                                text = "Scan on receiving phone",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            qrBitmap?.let { bmp ->
                                Box(
                                    Modifier
                                        .size(Dimens.QrCodeSize)
                                        .clip(AppShapes.SmallCard)
                                        .background(AppColors.QrBackground)
                                        .padding(Dimens.QrInnerPadding),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(bmp.asImageBitmap(), "Transfer QR code", Modifier.fillMaxSize())
                                }
                            } ?: LoadingState(compact = true)

                            Text(
                                text = "PIN: $senderPin",
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "Address: $senderIp:$senderPort",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TransferStatusBanner(text = sendStatus)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                            ) {
                                PillButton(
                                    onClick = { startSender() },
                                    text = "New PIN",
                                    outlined = true,
                                    modifier = Modifier.weight(1f),
                                )
                                PillButton(
                                    onClick = { stopSender(); sendStatus = "Sharing stopped" },
                                    text = "Stop",
                                    outlined = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = AppShapes.Card,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(Dimens.CardPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                        ) {
                            Text(sendStatus, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                            PillButton(onClick = { startSender() }, text = "Start sharing")
                        }
                    }
                }
            } else {
                Surface(
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.padding(Dimens.CardPaddingMedium),
                        verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(Dimens.BadgeIconBox)
                                    .clip(AppShapes.Pill)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    modifier = Modifier.size(Dimens.BadgeIconSize),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.width(Dimens.Space12))
                            Column {
                                Text("Pair with QR code", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Uses Google code scanner to pair automatically over Wi-Fi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        PillButton(
                            onClick = { launchCodeScanner() },
                            modifier = Modifier.fillMaxWidth(),
                            text = "Scan QR code",
                            icon = Icons.Default.QrCodeScanner,
                            enabled = !receiveBusy,
                        )
                    }
                }

                Surface(
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.padding(Dimens.CardPaddingMedium),
                        verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                    ) {
                        Text(
                            text = "Enter connection details manually",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space10)) {
                            OutlinedTextField(
                                value = hostInput,
                                onValueChange = { hostInput = it },
                                label = { Text("Host IP") },
                                placeholder = { Text("192.168.1.10") },
                                singleLine = true,
                                shape = AppShapes.SmallCard,
                                modifier = Modifier.weight(1.5f),
                            )
                            OutlinedTextField(
                                value = portInput,
                                onValueChange = { portInput = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Port") },
                                placeholder = { Text("49152") },
                                singleLine = true,
                                shape = AppShapes.SmallCard,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { pinInput = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = { Text("6-digit PIN") },
                            placeholder = { Text("123456") },
                            singleLine = true,
                            shape = AppShapes.SmallCard,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        PillButton(
                            onClick = { startReceive(hostInput, portInput.toIntOrNull() ?: 0, pinInput) },
                            modifier = Modifier.fillMaxWidth(),
                            text = if (receiveBusy) "Transferring…" else "Connect & receive",
                            icon = if (receiveBusy) null else Icons.Default.SwapHoriz,
                            enabled = !receiveBusy && hostInput.isNotBlank() && portInput.isNotBlank() && pinInput.isNotBlank(),
                        )
                    }
                }

                TransferStatusBanner(text = receiveStatus)
            }
            Spacer(Modifier.height(LocalBottomContentPadding.current))
        }
    }
}

@Composable
private fun TransferStatusBanner(text: String) {
    val isError = text.startsWith("Failed", ignoreCase = true) ||
        text.startsWith("Enter a valid", ignoreCase = true) ||
        text.startsWith("Scanner unavailable", ignoreCase = true) ||
        text.startsWith("Scanned QR isn't", ignoreCase = true)
    val isSuccess = text.startsWith("Transfer complete", ignoreCase = true)
    val containerColor = when {
        isError -> MaterialTheme.colorScheme.errorContainer
        isSuccess -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        isError -> MaterialTheme.colorScheme.onErrorContainer
        isSuccess -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when {
        isError -> Icons.Default.ErrorOutline
        isSuccess -> Icons.Default.CheckCircle
        else -> Icons.Default.Info
    }
    Surface(
        shape = AppShapes.SmallCard,
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SmallCardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, modifier = Modifier.size(Dimens.MediumIconSize))
            Spacer(Modifier.width(Dimens.Space10))
            Text(text = text, style = MaterialTheme.typography.bodySmall)
        }
    }
}
