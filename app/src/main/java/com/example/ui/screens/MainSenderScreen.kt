package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsBluetooth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.bluetooth.ConnectionStatus
import com.example.ui.components.BluetoothStatusCard
import com.example.ui.components.CounterDisplay
import com.example.ui.components.DeviceSelectionDialog
import com.example.ui.components.FullKeyboardTab
import com.example.ui.components.TransmissionLogCard
import com.example.ui.theme.GeoPrimary
import com.example.ui.theme.GeoTextMuted
import com.example.ui.theme.GeoTextPrimary
import com.example.ui.theme.GeoTextSecondary
import com.example.ui.viewmodel.SenderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainSenderScreen(
    viewModel: SenderViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Bluetooth Permissions request
    val requiredPermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    var hasAllPermissions by remember {
        mutableStateOf(
            requiredPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasAllPermissions = results.values.all { it }
        if (hasAllPermissions) {
            viewModel.refreshDevices()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasAllPermissions) {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearInfoMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Keyboard,
                                contentDescription = null,
                                tint = GeoPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "BLE Keyboard",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = GeoTextPrimary
                            )
                        }
                        Text(
                            text = "BLE HID 0x1812 • 8-BYTE KEYCODES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 9.5.sp
                            ),
                            color = GeoTextMuted
                        )
                    }

                    // Top Bar Right: Status Pill & Bluetooth Dialog Trigger
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = when (uiState.connectionStatus) {
                                is ConnectionStatus.Connected -> Color(0xFFDCFCE7)
                                is ConnectionStatus.Advertising -> Color(0xFFDBEAFE)
                                is ConnectionStatus.Scanning -> Color(0xFFF3E8FF)
                                is ConnectionStatus.Connecting -> Color(0xFFFEF3C7)
                                is ConnectionStatus.Error -> Color(0xFFFEE2E2)
                                ConnectionStatus.Disconnected -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                when (uiState.connectionStatus) {
                                    is ConnectionStatus.Connected -> Color(0xFF4ADE80)
                                    is ConnectionStatus.Advertising -> Color(0xFF60A5FA)
                                    is ConnectionStatus.Scanning -> Color(0xFFA855F7)
                                    is ConnectionStatus.Connecting -> Color(0xFFFBBF24)
                                    is ConnectionStatus.Error -> Color(0xFFF87171)
                                    ConnectionStatus.Disconnected -> MaterialTheme.colorScheme.outline
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (uiState.connectionStatus) {
                                                is ConnectionStatus.Connected -> Color(0xFF16A34A)
                                                is ConnectionStatus.Advertising -> Color(0xFF2563EB)
                                                is ConnectionStatus.Scanning -> Color(0xFF9333EA)
                                                is ConnectionStatus.Connecting -> Color(0xFFD97706)
                                                is ConnectionStatus.Error -> Color(0xFFDC2626)
                                                ConnectionStatus.Disconnected -> Color(0xFF94A3B8)
                                            }
                                        )
                                )
                                Text(
                                    text = when (uiState.connectionStatus) {
                                        is ConnectionStatus.Connected -> "Đã kết nối"
                                        is ConnectionStatus.Advertising -> "Đang phát HID"
                                        is ConnectionStatus.Scanning -> "Đang quét BLE"
                                        is ConnectionStatus.Connecting -> "Đang kết nối..."
                                        is ConnectionStatus.Error -> "Lỗi"
                                        ConnectionStatus.Disconnected -> "Chưa kết nối"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = when (uiState.connectionStatus) {
                                        is ConnectionStatus.Connected -> Color(0xFF15803D)
                                        is ConnectionStatus.Advertising -> Color(0xFF1D4ED8)
                                        is ConnectionStatus.Scanning -> Color(0xFF7E22CE)
                                        is ConnectionStatus.Connecting -> Color(0xFFB45309)
                                        is ConnectionStatus.Error -> Color(0xFFB91C1C)
                                        ConnectionStatus.Disconnected -> GeoTextSecondary
                                    }
                                )
                            }
                        }

                        // Bluetooth Picker Button
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(38.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (!hasAllPermissions) {
                                        permissionLauncher.launch(requiredPermissions)
                                    } else {
                                        viewModel.openDeviceDialog()
                                    }
                                },
                                modifier = Modifier.testTag("open_bluetooth_dialog_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.connectionStatus is ConnectionStatus.Connected) {
                                        Icons.Default.BluetoothConnected
                                    } else {
                                        Icons.Default.Bluetooth
                                    },
                                    contentDescription = "Bluetooth Devices",
                                    tint = if (uiState.connectionStatus is ConnectionStatus.Connected) {
                                        GeoPrimary
                                    } else {
                                        GeoTextSecondary
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // 3 Main Tabs: Bàn phím số & Auto, Bàn phím đầy đủ QWERTY, Quản lý kết nối
                TabRow(
                    selectedTabIndex = uiState.selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = GeoPrimary,
                    indicator = { tabPositions ->
                        if (uiState.selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTabIndex]),
                                color = GeoPrimary
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = uiState.selectedTabIndex == 0,
                        onClick = { viewModel.setSelectedTab(0) },
                        modifier = Modifier.testTag("tab_numeric_keypad"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Dialpad, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bàn Phím Số", fontWeight = if (uiState.selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                    Tab(
                        selected = uiState.selectedTabIndex == 1,
                        onClick = { viewModel.setSelectedTab(1) },
                        modifier = Modifier.testTag("tab_full_keyboard"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Phím Đầy Đủ & Ký Tự", fontWeight = if (uiState.selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                    Tab(
                        selected = uiState.selectedTabIndex == 2,
                        onClick = { viewModel.setSelectedTab(2) },
                        modifier = Modifier.testTag("tab_bluetooth_settings"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SettingsBluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kết Nối", fontWeight = if (uiState.selectedTabIndex == 2) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GIAO THỨC CHUẨN BLE HID 0x1812",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = GeoTextMuted
                        )
                        Text(
                            text = "Report 8-byte • Keycode 0x1E-0x27, 0x04-0x1D, 0x28 (Enter)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = GeoTextPrimary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(20.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(GeoPrimary)
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Permission warning if not granted
                        if (!hasAllPermissions) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Cần quyền Bluetooth & Định vị",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = "Ứng dụng cần quyền Bluetooth để quét BLE, đo RSSI và phát dịch vụ bàn phím HID (0x1812).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { permissionLauncher.launch(requiredPermissions) },
                                        shape = RoundedCornerShape(100.dp)
                                    ) {
                                        Text("Cấp quyền")
                                    }
                                }
                            }
                        }

                        when (uiState.selectedTabIndex) {
                            // TAB 0: BÀN PHÍM SỐ & TỰ ĐỘNG (0000 - 9999)
                            0 -> {
                                CounterDisplay(
                                    currentNumber = uiState.currentNumber,
                                    isSending = uiState.isSending,
                                    isCompleted = uiState.isCompleted,
                                    onToggleSending = { viewModel.setSending(it) },
                                    onReset = { viewModel.resetCounter() },
                                    onInputDigit = { digit -> viewModel.inputDigit(digit) },
                                    onBackspace = { viewModel.backspaceDigit() },
                                    onClearKeypad = { viewModel.clearKeypad() },
                                    onSendNow = { viewModel.sendCurrent4DigitsNow() },
                                    onSendSingleKey = { key, label -> viewModel.sendSingleKeyCode(key, label) },
                                    onAdjust = { delta -> viewModel.adjustNumber(delta) }
                                )

                                TransmissionLogCard(
                                    logs = uiState.logs,
                                    totalPacketsSent = uiState.totalPacketsSent,
                                    packetsPerSecond = uiState.packetsPerSecond,
                                    elapsedMillis = uiState.elapsedMillis,
                                    lastSentKeyCode = uiState.lastSentKeyCode,
                                    appendEnter = uiState.appendEnter,
                                    onToggleAppendEnter = { viewModel.toggleAppendEnter(it) },
                                    onClearLogs = { viewModel.clearLogs() },
                                    delayMs = uiState.delayMs,
                                    onSelectDelayMs = { viewModel.setDelayMs(it) }
                                )
                            }

                            // TAB 1: BÀN PHÍM ĐẦY ĐỦ QWERTY, SỐ, KÝ TỰ & CHỨC NĂNG
                            1 -> {
                                FullKeyboardTab(
                                    uiState = uiState,
                                    viewModel = viewModel
                                )

                                TransmissionLogCard(
                                    logs = uiState.logs,
                                    totalPacketsSent = uiState.totalPacketsSent,
                                    packetsPerSecond = uiState.packetsPerSecond,
                                    elapsedMillis = uiState.elapsedMillis,
                                    lastSentKeyCode = uiState.lastSentKeyCode,
                                    appendEnter = uiState.appendEnter,
                                    onToggleAppendEnter = { viewModel.toggleAppendEnter(it) },
                                    onClearLogs = { viewModel.clearLogs() },
                                    delayMs = uiState.delayMs,
                                    onSelectDelayMs = { viewModel.setDelayMs(it) }
                                )
                            }

                            // TAB 2: QUẢN LÝ KẾT NỐI BLUETOOTH & THIẾT BỊ
                            2 -> {
                                BluetoothStatusCard(
                                    status = uiState.connectionStatus,
                                    localDeviceName = uiState.localDeviceName,
                                    onStartBroadcasting = {
                                        if (!hasAllPermissions) {
                                            permissionLauncher.launch(requiredPermissions)
                                        } else {
                                            viewModel.startBleHidKeyboard()
                                        }
                                    },
                                    onStopBroadcasting = {
                                        viewModel.stopBleHidKeyboard()
                                    },
                                    onOpenDevicePicker = {
                                        if (!hasAllPermissions) {
                                            permissionLauncher.launch(requiredPermissions)
                                        } else {
                                            viewModel.openDeviceDialog()
                                        }
                                    },
                                    onDisconnect = { viewModel.disconnect() }
                                )

                                TransmissionLogCard(
                                    logs = uiState.logs,
                                    totalPacketsSent = uiState.totalPacketsSent,
                                    packetsPerSecond = uiState.packetsPerSecond,
                                    elapsedMillis = uiState.elapsedMillis,
                                    lastSentKeyCode = uiState.lastSentKeyCode,
                                    appendEnter = uiState.appendEnter,
                                    onToggleAppendEnter = { viewModel.toggleAppendEnter(it) },
                                    onClearLogs = { viewModel.clearLogs() },
                                    delayMs = uiState.delayMs,
                                    onSelectDelayMs = { viewModel.setDelayMs(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Device Picker Dialog with BLE & RSSI
    if (uiState.showDeviceDialog) {
        DeviceSelectionDialog(
            pairedDevices = uiState.pairedDevices,
            discoveredDevices = uiState.discoveredDevices,
            isScanning = uiState.isScanning,
            onSelectDevice = { device -> viewModel.connectToDevice(device) },
            onStartScan = { viewModel.startBleScan() },
            onRefreshPaired = { viewModel.refreshDevices() },
            onStartBroadcasting = { viewModel.startBleHidKeyboard() },
            onDismiss = { viewModel.closeDeviceDialog() }
        )
    }
}
