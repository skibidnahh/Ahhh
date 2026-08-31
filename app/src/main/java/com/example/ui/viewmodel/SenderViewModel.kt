package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.bluetooth.BluetoothDeviceInfo
import com.example.data.bluetooth.BluetoothService
import com.example.data.bluetooth.ConnectionStatus
import com.example.data.bluetooth.HidKeyCodes
import com.example.data.bluetooth.TransmitLog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

data class SenderUiState(
    val currentNumber: Int = 0,
    val isSending: Boolean = false,
    val totalPacketsSent: Int = 0,
    val connectionStatus: ConnectionStatus = ConnectionStatus.Disconnected,
    val isAdvertising: Boolean = false,
    val localDeviceName: String = "BLE Keyboard",
    val pairedDevices: List<BluetoothDeviceInfo> = emptyList(),
    val discoveredDevices: List<BluetoothDeviceInfo> = emptyList(),
    val isScanning: Boolean = false,
    val logs: List<TransmitLog> = emptyList(),
    val isCompleted: Boolean = false,
    val elapsedMillis: Long = 0L,
    val packetsPerSecond: Double = 0.0,
    val appendEnter: Boolean = true,
    val showDeviceDialog: Boolean = false,
    val infoMessage: String? = null,
    val lastSentKeyCode: String = "0x28 (Enter)",
    val selectedTabIndex: Int = 0, // 0: Bàn phím số & Auto, 1: Bàn phím đầy đủ QWERTY & Ký tự, 2: Kết nối & Thiết bị
    val textToSend: String = "",
    val isShiftActive: Boolean = false,
    val isCtrlActive: Boolean = false,
    val isAltActive: Boolean = false,
    val isGuiActive: Boolean = false,
    val delayMs: Long = 300L
)

class SenderViewModel(application: Application) : AndroidViewModel(application) {

    private val bluetoothService = BluetoothService(application.applicationContext)

    private val _uiState = MutableStateFlow(SenderUiState())
    val uiState: StateFlow<SenderUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var transmissionStartTime: Long = 0L
    private var accumulatedElapsedMillis: Long = 0L

    val isBluetoothSupported: Boolean
        get() = bluetoothService.isBluetoothSupported

    val isBluetoothEnabled: Boolean
        get() = bluetoothService.isBluetoothEnabled

    init {
        viewModelScope.launch {
            bluetoothService.connectionStatus.collect { status ->
                _uiState.update { it.copy(connectionStatus = status) }
            }
        }
        viewModelScope.launch {
            bluetoothService.pairedDevices.collect { paired ->
                _uiState.update { it.copy(pairedDevices = paired) }
            }
        }
        viewModelScope.launch {
            bluetoothService.discoveredDevices.collect { discovered ->
                _uiState.update { it.copy(discoveredDevices = discovered) }
            }
        }
        viewModelScope.launch {
            bluetoothService.isScanning.collect { scanning ->
                _uiState.update { it.copy(isScanning = scanning) }
            }
        }
        viewModelScope.launch {
            bluetoothService.isAdvertising.collect { advertising ->
                _uiState.update { it.copy(isAdvertising = advertising) }
            }
        }
        viewModelScope.launch {
            bluetoothService.messages.collect { msg ->
                _uiState.update { it.copy(infoMessage = msg) }
            }
        }
        updateLocalDeviceName()
    }

    fun setSelectedTab(index: Int) {
        _uiState.update { it.copy(selectedTabIndex = index) }
    }

    fun setTextToSend(text: String) {
        _uiState.update { it.copy(textToSend = text) }
    }

    fun toggleShift() {
        _uiState.update { it.copy(isShiftActive = !it.isShiftActive) }
    }

    fun toggleCtrl() {
        _uiState.update { it.copy(isCtrlActive = !it.isCtrlActive) }
    }

    fun toggleAlt() {
        _uiState.update { it.copy(isAltActive = !it.isAltActive) }
    }

    fun toggleGui() {
        _uiState.update { it.copy(isGuiActive = !it.isGuiActive) }
    }

    fun updateLocalDeviceName() {
        val name = bluetoothService.getLocalDeviceName()
        _uiState.update { it.copy(localDeviceName = name) }
    }

    /**
     * Start BLE HID Keyboard Server & Advertising (UUID 0x1812)
     * Named 'BLE Keyboard' so remote devices discover and connect as keyboard.
     */
    fun startBleHidKeyboard() {
        bluetoothService.startBleHidServer()
        updateLocalDeviceName()
    }

    fun stopBleHidKeyboard() {
        bluetoothService.stopBleHidServer()
    }

    fun startBleScan() {
        bluetoothService.startBleScan()
    }

    fun stopBleScan() {
        bluetoothService.stopScan()
    }

    fun refreshDevices() {
        bluetoothService.loadPairedDevices()
        bluetoothService.startBleScan()
    }

    /**
     * Format integer into 4-digit zero-padded string (e.g. 0 -> "0000", 5 -> "0005")
     */
    fun formatNumber(num: Int): String {
        return String.format(Locale.US, "%04d", num.coerceIn(0, 9999))
    }

    fun setNumber(num: Int) {
        val clamped = num.coerceIn(0, 9999)
        _uiState.update { it.copy(currentNumber = clamped, isCompleted = clamped >= 9999) }
    }

    /**
     * Keypad digit input (0-9). Shifts existing digits to the left for 4 digits display.
     */
    fun inputDigit(digit: Int) {
        if (digit !in 0..9) return
        val current = _uiState.value.currentNumber
        val newNumber = ((current * 10) + digit) % 10000
        setNumber(newNumber)
    }

    fun backspaceDigit() {
        val current = _uiState.value.currentNumber
        val newNumber = current / 10
        setNumber(newNumber)
    }

    fun clearKeypad() {
        setNumber(0)
    }

    fun adjustNumber(delta: Int) {
        val current = _uiState.value.currentNumber
        val newNumber = (current + delta).coerceIn(0, 9999)
        setNumber(newNumber)
    }

    /**
     * Send the 4-digit number as standard HID 8-byte keycodes (0x1E-0x27 for numbers, 0x28 for Enter)
     * Includes Key Press and Key Release for each character.
     */
    fun sendCurrent4DigitsNow() {
        val currentNum = _uiState.value.currentNumber
        val formattedStr = formatNumber(currentNum)
        val withEnter = _uiState.value.appendEnter
        val isConnected = _uiState.value.connectionStatus is ConnectionStatus.Connected

        viewModelScope.launch {
            val keyCodesHexList = mutableListOf<String>()
            for (ch in formattedStr) {
                val code = HidKeyCodes.getKeyCodeForChar(ch)
                keyCodesHexList.add("0x%02X".format(Locale.US, code))
            }
            if (withEnter) {
                keyCodesHexList.add("0x28 (Enter)")
            }

            val keyCodesSummary = keyCodesHexList.joinToString(", ")
            val lastKey = formattedStr.lastOrNull()?.let { HidKeyCodes.getKeyCodeForChar(it) } ?: HidKeyCodes.KEY_0
            val sampleReportHex = HidKeyCodes.formatReportHex(HidKeyCodes.createPressReport(lastKey))

            var sendOk = false
            if (isConnected) {
                sendOk = bluetoothService.sendNumberAsKeycodes(formattedStr, withEnter, delayMs = _uiState.value.delayMs)
            } else {
                // Simulation mode
                sendOk = true
            }

            val newLog = TransmitLog(
                timestamp = System.currentTimeMillis(),
                data = formattedStr,
                keyCodesHex = keyCodesSummary,
                reportHex = sampleReportHex,
                isSuccess = sendOk,
                note = if (isConnected) {
                    if (sendOk) "Đã gửi BLE HID 8-byte report" else "Lỗi gửi keycode"
                } else {
                    "Mô phỏng BLE HID (Chưa kết nối)"
                }
            )

            val totalSent = _uiState.value.totalPacketsSent + 1
            _uiState.update { state ->
                val updatedLogs = (listOf(newLog) + state.logs).take(100)
                state.copy(
                    totalPacketsSent = totalSent,
                    logs = updatedLogs,
                    lastSentKeyCode = keyCodesSummary
                )
            }
        }
    }

    /**
     * Send a single keycode (e.g. Enter 0x28, Backspace 0x2A, Escape 0x29) with optional modifiers
     */
    fun sendSingleKeyCode(keyCode: Byte, label: String, overrideModifier: Byte? = null) {
        val isConnected = _uiState.value.connectionStatus is ConnectionStatus.Connected

        var modifier: Byte = 0x00
        if (overrideModifier != null) {
            modifier = overrideModifier
        } else {
            if (_uiState.value.isCtrlActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LCTRL.toInt()).toByte()
            if (_uiState.value.isShiftActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LSHIFT.toInt()).toByte()
            if (_uiState.value.isAltActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LALT.toInt()).toByte()
            if (_uiState.value.isGuiActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LGUI.toInt()).toByte()
        }

        val hexStr = HidKeyCodes.getKeyCodeName(keyCode, modifier)
        val reportHex = HidKeyCodes.formatReportHex(HidKeyCodes.createPressReport(keyCode, modifier))

        viewModelScope.launch {
            var sendOk = false
            if (isConnected) {
                sendOk = bluetoothService.sendHidKeyPressAndRelease(keyCode, modifier)
            } else {
                sendOk = true
            }

            val newLog = TransmitLog(
                timestamp = System.currentTimeMillis(),
                data = label,
                keyCodesHex = hexStr,
                reportHex = reportHex,
                isSuccess = sendOk,
                note = if (isConnected) {
                    if (sendOk) "Mã phím HID: $label" else "Lỗi gửi keycode"
                } else {
                    "Mô phỏng phím: $label"
                }
            )

            val totalSent = _uiState.value.totalPacketsSent + 1
            _uiState.update { state ->
                val updatedLogs = (listOf(newLog) + state.logs).take(100)
                state.copy(
                    totalPacketsSent = totalSent,
                    logs = updatedLogs,
                    lastSentKeyCode = hexStr
                )
            }
        }
    }

    /**
     * Send a character key press (handles automatic shift for uppercase and symbols like !, @, #, $, etc.)
     */
    fun sendCharKey(char: Char) {
        val mapping = HidKeyCodes.mapCharToHid(char)
        if (mapping.keyCode == HidKeyCodes.KEY_NONE) return

        var modifier = mapping.modifier
        if (_uiState.value.isShiftActive && modifier == HidKeyCodes.MOD_NONE) {
            modifier = HidKeyCodes.MOD_LSHIFT
        }
        if (_uiState.value.isCtrlActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LCTRL.toInt()).toByte()
        if (_uiState.value.isAltActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LALT.toInt()).toByte()
        if (_uiState.value.isGuiActive) modifier = (modifier.toInt() or HidKeyCodes.MOD_LGUI.toInt()).toByte()

        sendSingleKeyCode(mapping.keyCode, char.toString(), modifier)
    }

    /**
     * Send any typed string from text input field via HID keycodes
     */
    fun sendCustomString(text: String, withEnter: Boolean = false) {
        if (text.isEmpty()) return
        val isConnected = _uiState.value.connectionStatus is ConnectionStatus.Connected

        viewModelScope.launch {
            var sendOk = false
            if (isConnected) {
                sendOk = bluetoothService.sendStringAsKeycodes(text, withEnter, delayMs = _uiState.value.delayMs)
            } else {
                sendOk = true
            }

            val keyCodesSummary = text.take(10).map { "0x%02X".format(Locale.US, HidKeyCodes.getKeyCodeForChar(it)) }.joinToString(" ") +
                    if (text.length > 10) "..." else "" + if (withEnter) " + 0x28" else ""
            val sampleReport = HidKeyCodes.formatReportHex(HidKeyCodes.createPressReport(HidKeyCodes.getKeyCodeForChar(text.first())))

            val newLog = TransmitLog(
                timestamp = System.currentTimeMillis(),
                data = "\"$text\"" + if (withEnter) " + [Enter]" else "",
                keyCodesHex = keyCodesSummary,
                reportHex = sampleReport,
                isSuccess = sendOk,
                note = if (isConnected) {
                    if (sendOk) "Đã gửi chuỗi HID (${text.length} ký tự)" else "Lỗi gửi chuỗi"
                } else {
                    "Mô phỏng chuỗi (${text.length} ký tự)"
                }
            )

            val totalSent = _uiState.value.totalPacketsSent + text.length + if (withEnter) 1 else 0
            _uiState.update { state ->
                val updatedLogs = (listOf(newLog) + state.logs).take(100)
                state.copy(
                    totalPacketsSent = totalSent,
                    logs = updatedLogs,
                    lastSentKeyCode = "String: \"${text.take(8)}\"",
                    textToSend = ""
                )
            }
        }
    }

    /**
     * Auto Transmission Mode:
     * Iterates from 0000 to 9999 with exact 100ms interval timer.
     * Can be toggled ON/OFF and Reset.
     */
    fun setSending(enabled: Boolean) {
        if (enabled) {
            if (_uiState.value.currentNumber >= 9999) {
                _uiState.update { it.copy(currentNumber = 0, isCompleted = false) }
            }
            startAutoTimer()
        } else {
            stopAutoTimer()
        }
    }

    private fun startAutoTimer() {
        if (timerJob?.isActive == true) return

        transmissionStartTime = System.currentTimeMillis()

        _uiState.update {
            it.copy(
                isSending = true,
                isCompleted = false
            )
        }

        timerJob = viewModelScope.launch {
            while (isActive) {
                val currentNum = _uiState.value.currentNumber
                val formattedStr = formatNumber(currentNum)
                val withEnter = _uiState.value.appendEnter
                val isConnected = _uiState.value.connectionStatus is ConnectionStatus.Connected
                val delayDuration = _uiState.value.delayMs

                // Last key in sequence for 8-byte report display
                val lastDigit = formattedStr.lastOrNull() ?: '0'
                val keyCode = HidKeyCodes.getKeyCodeForChar(lastDigit)
                val reportHex = HidKeyCodes.formatReportHex(HidKeyCodes.createPressReport(keyCode))
                val keyCodesSummary = formattedStr.map { "0x%02X".format(Locale.US, HidKeyCodes.getKeyCodeForChar(it)) }.joinToString(" ")

                var sendOk = true
                if (isConnected) {
                    sendOk = bluetoothService.sendNumberAsKeycodes(formattedStr, withEnter, delayMs = delayDuration)
                }

                val newLog = TransmitLog(
                    timestamp = System.currentTimeMillis(),
                    data = formattedStr,
                    keyCodesHex = keyCodesSummary + if (withEnter) " + 0x28" else "",
                    reportHex = reportHex,
                    isSuccess = sendOk,
                    note = if (isConnected) (if (sendOk) "Auto BLE HID (${delayDuration}ms)" else "Lỗi gửi keycode") else "Mô phỏng (chưa kết nối)"
                )

                val nextNum = currentNum + 1
                val totalSent = _uiState.value.totalPacketsSent + 1
                accumulatedElapsedMillis += delayDuration

                val speed = if (accumulatedElapsedMillis > 0) {
                    (totalSent * 1000.0) / accumulatedElapsedMillis
                } else {
                    1000.0 / delayDuration
                }

                val reachedMax = currentNum >= 9999

                _uiState.update { state ->
                    val updatedLogs = (listOf(newLog) + state.logs).take(100)
                    state.copy(
                        currentNumber = if (reachedMax) 9999 else nextNum,
                        totalPacketsSent = totalSent,
                        logs = updatedLogs,
                        elapsedMillis = accumulatedElapsedMillis,
                        packetsPerSecond = speed,
                        isCompleted = reachedMax,
                        isSending = !reachedMax,
                        lastSentKeyCode = "0x%02X".format(Locale.US, keyCode)
                    )
                }

                if (reachedMax) {
                    timerJob?.cancel()
                    timerJob = null
                    break
                }

                delay(delayDuration)
            }
        }
    }

    private fun stopAutoTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isSending = false) }
    }

    fun resetCounter() {
        stopAutoTimer()
        accumulatedElapsedMillis = 0L
        _uiState.update {
            it.copy(
                currentNumber = 0,
                isSending = false,
                isCompleted = false,
                totalPacketsSent = 0,
                elapsedMillis = 0L,
                packetsPerSecond = 0.0
            )
        }
    }

    fun toggleAppendEnter(append: Boolean) {
        _uiState.update { it.copy(appendEnter = append) }
    }

    fun setDelayMs(ms: Long) {
        _uiState.update { it.copy(delayMs = ms.coerceIn(50L, 2000L)) }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
    }

    fun openDeviceDialog() {
        bluetoothService.loadPairedDevices()
        bluetoothService.startBleScan()
        _uiState.update { it.copy(showDeviceDialog = true) }
    }

    fun closeDeviceDialog() {
        bluetoothService.stopScan()
        _uiState.update { it.copy(showDeviceDialog = false) }
    }

    fun connectToDevice(device: BluetoothDeviceInfo) {
        viewModelScope.launch {
            closeDeviceDialog()
            bluetoothService.connectToDevice(device)
        }
    }

    fun disconnect() {
        bluetoothService.disconnect()
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopAutoTimer()
        bluetoothService.cleanup()
    }
}
