package com.tavernroulette.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tavernroulette.app.domain.model.AppLanguage
import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.GameMode
import com.tavernroulette.app.domain.model.PlayerAvatar
import com.tavernroulette.app.domain.model.TableState
import com.tavernroulette.app.network.CameraQrScanner
import com.tavernroulette.app.network.DiscoveredTable
import com.tavernroulette.app.network.QrCodeGenerator
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PassAndPlaySetupScreen(
    strings: TavernStrings,
    tableState: TableState,
    onBack: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onAddPlayer: (String, PlayerAvatar, DrinkIntensity) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onStartGame: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf(PlayerAvatar.BARTENDER) }
    var selectedIntensity by remember { mutableStateOf(DrinkIntensity.PARTY) }

    Scaffold(
        containerColor = TavernColors.DeepMahogany,
        topBar = {
            TopAppBar(
                title = { Text(strings.passAndPlay, color = TavernColors.NeonAmber) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TavernColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TavernColors.TableWoodDark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(strings.gameModeLabel, style = MaterialTheme.typography.titleMedium, color = TavernColors.NeonAmberGlow)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameMode.entries.forEach { mode ->
                    FilterChip(
                        selected = tableState.gameMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(strings.modeName(mode)) }
                    )
                }
            }

            Text(strings.playersTitle, style = MaterialTheme.typography.titleMedium, color = TavernColors.NeonAmberGlow)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.playerNameHint) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddPlayer(nameInput, selectedAvatar, selectedIntensity)
                        nameInput = ""
                    },
                    enabled = nameInput.isNotBlank() && tableState.players.size < 8,
                    colors = ButtonDefaults.buttonColors(containerColor = TavernColors.NeonAmber, contentColor = TavernColors.DeepMahogany)
                ) {
                    Icon(Icons.Default.Add, contentDescription = strings.addPlayer)
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DrinkIntensity.entries.forEach { intensity ->
                    FilterChip(
                        selected = selectedIntensity == intensity,
                        onClick = { selectedIntensity = intensity },
                        label = { Text(strings.intensityName(intensity)) }
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlayerAvatar.entries.forEach { av ->
                    FilterChip(
                        selected = selectedAvatar == av,
                        onClick = { selectedAvatar = av },
                        label = { Text(if (strings.lang == AppLanguage.HEBREW) av.labelHe else av.labelEn) }
                    )
                }
            }

            tableState.players.forEach { player ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TavernColors.CardSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(player.name, fontWeight = FontWeight.Bold, color = TavernColors.TextPrimary)
                            Text(
                                text = "${if (strings.lang == AppLanguage.HEBREW) player.avatar.labelHe else player.avatar.labelEn} • ${strings.intensityName(player.intensity)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TavernColors.TextSecondary
                            )
                        }
                        if (tableState.players.size > 2) {
                            IconButton(onClick = { onRemovePlayer(player.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = TavernColors.NeonCrimsonBright)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onStartGame,
                enabled = tableState.players.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TavernColors.NeonEmerald, contentColor = TavernColors.DeepMahogany)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.startParty, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostTableScreen(
    strings: TavernStrings,
    tableState: TableState,
    qrPayload: String?,
    onBack: () -> Unit,
    onStartHost: (String, PlayerAvatar, DrinkIntensity) -> Unit,
    onStartGame: () -> Unit
) {
    var hostName by remember { mutableStateOf("Host") }
    LaunchedEffect(Unit) {
        if (qrPayload == null) {
            onStartHost(hostName, PlayerAvatar.BARTENDER, DrinkIntensity.PARTY)
        }
    }

    val qrBitmap = remember(qrPayload) {
        qrPayload?.let { QrCodeGenerator.generateQrBitmap(it, 480) }
    }

    Scaffold(
        containerColor = TavernColors.DeepMahogany,
        topBar = {
            TopAppBar(
                title = { Text(strings.hostTable, color = TavernColors.NeonAmber) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TavernColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TavernColors.TableWoodDark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "${strings.roomCodeLabel}: ${tableState.roomCode}",
                style = MaterialTheme.typography.headlineMedium,
                color = TavernColors.NeonAmberGlow
            )

            if (qrBitmap != null) {
                Box(
                    modifier = Modifier
                        .background(Color.White, MaterialTheme.shapes.medium)
                        .padding(12.dp)
                ) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = "Room QR Code",
                        modifier = Modifier.size(210.dp)
                    )
                }
            }

            if (qrPayload != null) {
                Text(
                    text = qrPayload,
                    style = MaterialTheme.typography.bodySmall,
                    color = TavernColors.TextSecondary
                )
            }

            Text(
                text = "${strings.connectedPlayers} (${tableState.players.size}/8)",
                style = MaterialTheme.typography.titleMedium,
                color = TavernColors.TextPrimary
            )

            tableState.players.forEach { p ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TavernColors.CardSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (p.isHost) "${p.name} (Host)" else p.name,
                        modifier = Modifier.padding(12.dp),
                        color = TavernColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = onStartGame,
                enabled = tableState.players.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TavernColors.NeonEmerald, contentColor = TavernColors.DeepMahogany)
            ) {
                Text(strings.startParty, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinTableScreen(
    strings: TavernStrings,
    discoveredTables: List<DiscoveredTable>,
    isConnected: Boolean,
    networkError: String?,
    onBack: () -> Unit,
    onJoin: (wsUrl: String, playerName: String, PlayerAvatar, DrinkIntensity) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    var playerName by remember { mutableStateOf("Player") }
    var manualIp by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf("8765") }
    var manualRoom by remember { mutableStateOf("") }
    var scannedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        containerColor = TavernColors.DeepMahogany,
        topBar = {
            TopAppBar(
                title = { Text(strings.joinTable, color = TavernColors.NeonAmber) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TavernColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TavernColors.TableWoodDark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = playerName,
                onValueChange = { playerName = it },
                label = { Text(strings.playerNameHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (isConnected) {
                Card(colors = CardDefaults.cardColors(containerColor = TavernColors.NeonEmerald.copy(alpha = 0.2f))) {
                    Text(
                        text = strings.waitingForHost,
                        modifier = Modifier.padding(16.dp),
                        color = TavernColors.NeonEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(strings.scanQrHint, color = TavernColors.TextSecondary)
                if (hasCameraPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        CameraQrScanner(
                            onQrDetected = { qrUrl ->
                                if (!scannedOnce) {
                                    scannedOnce = true
                                    onJoin(qrUrl, playerName, PlayerAvatar.PIRATE, DrinkIntensity.PARTY)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                if (discoveredTables.isNotEmpty()) {
                    discoveredTables.forEach { table ->
                        Button(
                            onClick = { onJoin(table.wsUrl, playerName, PlayerAvatar.COWBOY, DrinkIntensity.PARTY) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = TavernColors.NeonAmber, contentColor = TavernColors.DeepMahogany)
                        ) {
                            Text("${table.roomCode} (${table.hostIp}:${table.port})")
                        }
                    }
                }

                Text(strings.manualJoinTitle, style = MaterialTheme.typography.titleSmall, color = TavernColors.NeonAmberGlow)
                OutlinedTextField(
                    value = manualIp,
                    onValueChange = { manualIp = it },
                    label = { Text(strings.ipAddressHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = manualPort,
                        onValueChange = { manualPort = it },
                        label = { Text(strings.portHint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = manualRoom,
                        onValueChange = { manualRoom = it.take(4) },
                        label = { Text(strings.roomCodeLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        val url = "ws://${manualIp.trim()}:${manualPort.trim()}/ws?room=${manualRoom.trim()}"
                        onJoin(url, playerName, PlayerAvatar.ROCKSTAR, DrinkIntensity.PARTY)
                    },
                    enabled = manualIp.isNotBlank() && manualRoom.length == 4,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.connect)
                }
            }

            if (networkError != null) {
                Text(networkError, color = TavernColors.NeonCrimsonBright)
            }
        }
    }
}
