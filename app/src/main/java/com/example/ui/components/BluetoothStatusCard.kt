package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bluetooth.ConnectionStatus
import com.example.ui.theme.GeoBluetoothContainer
import com.example.ui.theme.GeoBluetoothPrimary
import com.example.ui.theme.GeoOutlineVariant
import com.example.ui.theme.GeoPrimary
import com.example.ui.theme.GeoSuccess
import com.example.ui.theme.GeoTextMuted
import com.example.ui.theme.GeoTextPrimary
import com.example.ui.theme.GeoTextSecondary

@Composable
fun BluetoothStatusCard(
    status: ConnectionStatus,
    localDeviceName: String,
    onStartBroadcasting: () -> Unit,
    onStopBroadcasting: () -> Unit,
    onOpenDevicePicker: () -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val isConnected = status is ConnectionStatus.Connected
    val isAdvertising = status is ConnectionStatus.Advertising
    val isScanning = status is ConnectionStatus.Scanning
    val isConnecting = status is ConnectionStatus.Connecting
    val isError = status is ConnectionStatus.Error

    val cardBgColor = when {
        isConnected -> Color(0xFFF0FDF4)
        isAdvertising -> Color(0xFFEFF6FF)
        isScanning -> Color(0xFFFAF5FF)
        isError -> Color(0xFFFEF2F2)
        else -> GeoBluetoothContainer
    }

    val borderColor = when {
        isConnected -> Color(0xFF86EFAC)
        isAdvertising -> Color(0xFF93C5FD)
        isScanning -> Color(0xFFD8B4FE)
        isError -> Color(0xFFFCA5A5)
        else -> GeoOutlineVariant
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bluetooth_status_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Status Badge & HID Service Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = when {
                        isConnected -> Color(0xFFDCFCE7)
                        isAdvertising -> Color(0xFFDBEAFE)
                        isScanning -> Color(0xFFF3E8FF)
                        isConnecting -> Color(0xFFFEF3C7)
                        isError -> Color(0xFFFEE2E2)
                        else -> Color(0xFFE2E8F0)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isConnected -> Color(0xFF4ADE80)
                            isAdvertising -> Color(0xFF60A5FA)
                            isScanning -> Color(0xFFA855F7)
                            isConnecting -> Color(0xFFFBBF24)
                            isError -> Color(0xFFF87171)
                            else -> Color(0xFFCBD5E1)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .then(if (isAdvertising || isScanning) Modifier.scale(pulseScale) else Modifier)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isConnected -> Color(0xFF16A34A)
                                        isAdvertising -> Color(0xFF2563EB)
                                        isScanning -> Color(0xFF9333EA)
                                        isConnecting -> Color(0xFFD97706)
                                        isError -> Color(0xFFDC2626)
                                        else -> Color(0xFF64748B)
                                    }
                                )
                        )
                        Text(
                            text = when (status) {
                                is ConnectionStatus.Connected -> "ĐÃ KẾT NỐI BLE HID"
                                is ConnectionStatus.Advertising -> "ĐANG PHÁT BLE KEYBOARD"
                                is ConnectionStatus.Scanning -> "ĐANG QUÉT THIẾT BỊ BLE"
                                is ConnectionStatus.Connecting -> "ĐANG KẾT NỐI..."
                                is ConnectionStatus.Error -> "LỖI KẾT NỐI"
                                ConnectionStatus.Disconnected -> "CHƯA KẾT NỐI"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                fontSize = 11.sp
                            ),
                            color = when {
                                isConnected -> Color(0xFF15803D)
                                isAdvertising -> Color(0xFF1D4ED8)
                                isScanning -> Color(0xFF7E22CE)
                                isConnecting -> Color(0xFFB45309)
                                isError -> Color(0xFFB91C1C)
                                else -> Color(0xFF475569)
                            }
                        )
                    }
                }

                // HID Service 0x1812 Tag
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GeoOutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Keyboard,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = GeoPrimary
                        )
                        Text(
                            text = "HID 0x1812",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GeoPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isConnected -> GeoSuccess
                                isAdvertising -> GeoBluetoothPrimary
                                isScanning -> Color(0xFF9333EA)
                                isConnecting -> Color(0xFFF59E0B)
                                isError -> MaterialTheme.colorScheme.error
                                else -> Color(0xFF656B82)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isConnected -> Icon(
                            imageVector = Icons.Default.BluetoothConnected,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                        isAdvertising -> Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(26.dp)
                                .scale(pulseScale)
                        )
                        isScanning -> Icon(
                            imageVector = Icons.Default.BluetoothSearching,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        isConnecting -> CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                        )
                        isError -> Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    when (status) {
                        is ConnectionStatus.Connected -> {
                            Text(
                                text = status.deviceName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GeoTextPrimary
                            )
                            Text(
                                text = "MAC: ${status.address} • Dịch vụ HID (0x1812) sẵn sàng gửi keycode",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF15803D),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        is ConnectionStatus.Advertising -> {
                            Text(
                                text = "Tên phát: $localDeviceName",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GeoTextPrimary
                            )
                            Text(
                                text = "Đã mở cổng HID (0x1812). Thiết bị khác kết nối vào sẽ nhận diện là bàn phím",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF1D4ED8),
                                fontSize = 11.5.sp
                            )
                        }
                        is ConnectionStatus.Scanning -> {
                            Text(
                                text = "Đang quét các thiết bị BLE xung quanh...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7E22CE)
                            )
                            Text(
                                text = "Hiển thị tên, địa chỉ MAC và độ mạnh tín hiệu RSSI",
                                style = MaterialTheme.typography.bodySmall,
                                color = GeoTextSecondary
                            )
                        }
                        is ConnectionStatus.Connecting -> {
                            Text(
                                text = "Đang kết nối tới ${status.deviceName}...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GeoTextPrimary
                            )
                            Text(
                                text = "Thiết lập kênh BLE GATT / HID...",
                                style = MaterialTheme.typography.bodySmall,
                                color = GeoTextSecondary
                            )
                        }
                        is ConnectionStatus.Error -> {
                            Text(
                                text = "Lỗi kết nối",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = status.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = GeoTextSecondary
                            )
                        }
                        ConnectionStatus.Disconnected -> {
                            Text(
                                text = "Chưa kết nối thiết bị",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GeoTextPrimary
                            )
                            Text(
                                text = "Phát 'BLE Keyboard' (0x1812) hoặc Quét BLE xung quanh",
                                style = MaterialTheme.typography.bodySmall,
                                color = GeoTextSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            when {
                isConnected -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDisconnect,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFFDC2626)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("disconnect_button")
                        ) {
                            Text(
                                text = "NGẮT KẾT NỐI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Button(
                            onClick = onOpenDevicePicker,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GeoBluetoothPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_device_button")
                        ) {
                            Text(
                                text = "ĐỔI THIẾT BỊ",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                isAdvertising -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStopBroadcasting,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEF4444),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stop_broadcast_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DỪNG PHÁT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenDevicePicker,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = GeoBluetoothPrimary
                            ),
                            border = BorderStroke(1.dp, GeoBluetoothPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_device_button")
                        ) {
                            Text(
                                text = "QUÉT BLE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartBroadcasting,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GeoBluetoothPrimary,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("broadcast_server_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PHÁT BLE KEYBOARD",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenDevicePicker,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = GeoTextPrimary
                            ),
                            border = BorderStroke(1.dp, GeoOutlineVariant),
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("select_device_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.BluetoothSearching,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = GeoPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "QUÉT BLE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
