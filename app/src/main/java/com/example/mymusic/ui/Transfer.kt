package com.example.mymusic.ui

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.TransferEngine
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TransferScreen(vm: PlayerViewModel, onBack: () -> Unit) {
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
        TopBar("Phone-to-phone transfer", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == "send",
                    onClick = { mode = "send" },
                    label = { Text("Send music") },
                    leadingIcon = { Icon(Icons.Default.QrCode2, null, Modifier.size(18.dp)) },
                )
                FilterChip(
                    selected = mode == "receive",
                    onClick = { mode = "receive" },
                    label = { Text("Receive music") },
                    leadingIcon = { Icon(Icons.Default.QrCodeScanner, null, Modifier.size(18.dp)) },
                )
            }

            if (mode == "send") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Include audio files", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (includeAudio) "${songs.size} songs, ${playlists.size} playlists, favorites"
                                else "Playlists & favorites only (match existing files)",
                                style = MaterialTheme.typography.bodySmall,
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
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                "Scan on receiving phone",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            qrBitmap?.let { bmp ->
                                Box(
                                    Modifier
                                        .size(216.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White)
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(bmp.asImageBitmap(), "Transfer QR code", Modifier.fillMaxSize())
                                }
                            } ?: CircularProgressIndicator()

                            Text(
                                "PIN: $senderPin",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Address: $senderIp:$senderPort",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                            Text(
                                sendStatus,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(onClick = { startSender() }) { Text("New PIN") }
                                OutlinedButton(onClick = { stopSender(); sendStatus = "Sharing stopped" }) { Text("Stop") }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(sendStatus, textAlign = TextAlign.Center)
                            Button(onClick = { startSender() }) { Text("Start sharing") }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Pair with QR code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Uses Google code scanner to pair automatically over Wi-Fi",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                        Button(
                            onClick = { launchCodeScanner() },
                            enabled = !receiveBusy,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.QrCodeScanner, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Scan QR code")
                        }
                    }
                }

                Text("Or enter connection details manually", style = MaterialTheme.typography.titleSmall, color = LocalContentColor.current.copy(alpha = 0.85f))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hostInput,
                        onValueChange = { hostInput = it },
                        label = { Text("Host IP") },
                        placeholder = { Text("192.168.1.10") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f),
                    )
                    OutlinedTextField(
                        value = portInput,
                        onValueChange = { portInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Port") },
                        placeholder = { Text("49152") },
                        singleLine = true,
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = { startReceive(hostInput, portInput.toIntOrNull() ?: 0, pinInput) },
                    enabled = !receiveBusy && hostInput.isNotBlank() && portInput.isNotBlank() && pinInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (receiveBusy) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Icon(Icons.Default.SwapHoriz, null)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (receiveBusy) "Transferring…" else "Connect & receive")
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(receiveStatus, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
