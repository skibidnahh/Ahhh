package com.example.data.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

class BluetoothService(private val context: Context) {

    companion object {
        private const val TAG = "BluetoothService"
        const val DEVICE_NAME_DEFAULT = "BLE Keyboard"

        // BLE HID Standard UUIDs
        val UUID_HID_SERVICE: UUID = UUID.fromString("00001812-0000-1000-8000-00805F9B34FB")
        val UUID_DEV_INFO_SERVICE: UUID = UUID.fromString("0000180A-0000-1000-8000-00805F9B34FB")
        val UUID_BATTERY_SERVICE: UUID = UUID.fromString("0000180F-0000-1000-8000-00805F9B34FB")

        val UUID_REPORT: UUID = UUID.fromString("00002A4D-0000-1000-8000-00805F9B34FB")
        val UUID_REPORT_MAP: UUID = UUID.fromString("00002A4B-0000-1000-8000-00805F9B34FB")
        val UUID_HID_INFORMATION: UUID = UUID.fromString("00002A4A-0000-1000-8000-00805F9B34FB")
        val UUID_HID_CONTROL_POINT: UUID = UUID.fromString("00002A4C-0000-1000-8000-00805F9B34FB")
        val UUID_PROTOCOL_MODE: UUID = UUID.fromString("00002A4E-0000-1000-8000-00805F9B34FB")

        val UUID_BATTERY_LEVEL: UUID = UUID.fromString("00002A19-0000-1000-8000-00805F9B34FB")
        val UUID_PNP_ID: UUID = UUID.fromString("00002A50-0000-1000-8000-00805F9B34FB")
        val UUID_MANUFACTURER_NAME: UUID = UUID.fromString("00002A29-0000-1000-8000-00805F9B34FB")

        val UUID_CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805F9B34FB")
        val UUID_REPORT_REFERENCE: UUID = UUID.fromString("00002908-0000-1000-8000-00805F9B34FB")

        // Standard SerialPort (SPP) UUID fallback
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        // Standard USB HID Keyboard Report Descriptor
        val KEYBOARD_REPORT_DESCRIPTOR = byteArrayOf(
            0x05.toByte(), 0x01.toByte(), // Usage Page (Generic Desktop)
            0x09.toByte(), 0x06.toByte(), // Usage (Keyboard)
            0xA1.toByte(), 0x01.toByte(), // Collection (Application)
            0x05.toByte(), 0x07.toByte(), //   Usage Page (Key Codes)
            0x19.toByte(), 0xE0.toByte(), //   Usage Minimum (224 - LCtrl)
            0x29.toByte(), 0xE7.toByte(), //   Usage Maximum (231 - RGUI)
            0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
            0x25.toByte(), 0x01.toByte(), //   Logical Maximum (1)
            0x75.toByte(), 0x01.toByte(), //   Report Size (1)
            0x95.toByte(), 0x08.toByte(), //   Report Count (8)
            0x81.toByte(), 0x02.toByte(), //   Input (Data, Variable, Absolute) - Modifier byte
            0x95.toByte(), 0x01.toByte(), //   Report Count (1)
            0x75.toByte(), 0x08.toByte(), //   Report Size (8)
            0x81.toByte(), 0x01.toByte(), //   Input (Constant) - Reserved byte
            0x95.toByte(), 0x05.toByte(), //   Report Count (5)
            0x75.toByte(), 0x01.toByte(), //   Report Size (1)
            0x05.toByte(), 0x08.toByte(), //   Usage Page (LEDs)
            0x19.toByte(), 0x01.toByte(), //   Usage Minimum (1)
            0x29.toByte(), 0x05.toByte(), //   Usage Maximum (5)
            0x91.toByte(), 0x02.toByte(), //   Output (Data, Variable, Absolute)
            0x95.toByte(), 0x01.toByte(), //   Report Count (1)
            0x75.toByte(), 0x03.toByte(), //   Report Size (3)
            0x91.toByte(), 0x01.toByte(), //   Output (Constant)
            0x95.toByte(), 0x06.toByte(), //   Report Count (6)
            0x75.toByte(), 0x08.toByte(), //   Report Size (8)
            0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
            0x25.toByte(), 0x65.toByte(), //   Logical Maximum (101)
            0x05.toByte(), 0x07.toByte(), //   Usage Page (Key Codes)
            0x19.toByte(), 0x00.toByte(), //   Usage Minimum (0)
            0x29.toByte(), 0x65.toByte(), //   Usage Maximum (101)
            0x81.toByte(), 0x00.toByte(), //   Input (Data, Array)
            0xC0.toByte()                 // End Collection
        )
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<BluetoothDeviceInfo>>(emptyList())
    val pairedDevices: StateFlow<List<BluetoothDeviceInfo>> = _pairedDevices.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<BluetoothDeviceInfo>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothDeviceInfo>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _isAdvertising = MutableStateFlow(false)
    val isAdvertising: StateFlow<Boolean> = _isAdvertising.asStateFlow()

    private val _messages = MutableSharedFlow<String>(replay = 0)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // BLE GATT Server & Advertiser
    private var gattServer: BluetoothGattServer? = null
    private var bleAdvertiser: BluetoothLeAdvertiser? = null
    private var inputReportCharacteristic: BluetoothGattCharacteristic? = null
    private val connectedBleDevices = mutableListOf<BluetoothDevice>()

    // RFCOMM / Classic Sockets fallback
    private var currentSocket: BluetoothSocket? = null
    private var serverSocket: BluetoothServerSocket? = null
    private var serverJob: Job? = null
    private var outputStream: OutputStream? = null
    private var connectedDevice: BluetoothDeviceInfo? = null

    private val serviceScope = CoroutineScope(Dispatchers.IO)

    val isBluetoothSupported: Boolean
        get() = bluetoothAdapter != null

    val isBluetoothEnabled: Boolean
        get() = bluetoothAdapter?.isEnabled == true

    // BLE Scan Callback
    private val bleScanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            result?.let { scanRes ->
                val dev = scanRes.device ?: return
                val devName = try {
                    scanRes.scanRecord?.deviceName
                        ?: dev.name
                        ?: "Thiết bị BLE"
                } catch (e: SecurityException) {
                    "Thiết bị BLE"
                }
                val address = dev.address ?: return
                val rssi = scanRes.rssi

                val info = BluetoothDeviceInfo(
                    name = devName,
                    address = address,
                    rssi = rssi,
                    isBonded = try { dev.bondState == BluetoothDevice.BOND_BONDED } catch (e: Exception) { false },
                    isBle = true,
                    device = dev
                )

                val currentList = _discoveredDevices.value.toMutableList()
                val existingIndex = currentList.indexOfFirst { it.address == address }
                if (existingIndex >= 0) {
                    currentList[existingIndex] = info
                } else {
                    currentList.add(info)
                }
                // Sort by RSSI strength (strongest first)
                currentList.sortByDescending { it.rssi }
                _discoveredDevices.value = currentList
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "BLE Scan failed with error code: $errorCode")
            _isScanning.value = false
            _connectionStatus.value = ConnectionStatus.Error("Quét BLE thất bại (Mã lỗi: $errorCode)")
        }
    }

    // Classic Bluetooth Receiver for fallback discovery
    private val discoveryReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(c: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val rssi: Short = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE)

                    device?.let { dev ->
                        val name = try {
                            dev.name ?: "Unknown Device"
                        } catch (e: SecurityException) {
                            "Unknown Device"
                        }
                        val address = dev.address ?: return
                        val info = BluetoothDeviceInfo(
                            name = name,
                            address = address,
                            rssi = if (rssi != Short.MIN_VALUE) rssi.toInt() else -60,
                            isBonded = dev.bondState == BluetoothDevice.BOND_BONDED,
                            isBle = false,
                            device = dev
                        )
                        val currentList = _discoveredDevices.value.toMutableList()
                        val existingIndex = currentList.indexOfFirst { it.address == address }
                        if (existingIndex >= 0) {
                            currentList[existingIndex] = info
                        } else {
                            currentList.add(info)
                        }
                        _discoveredDevices.value = currentList
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    if (!_isScanning.value) {
                        _isScanning.value = false
                    }
                }
            }
        }
    }

    init {
        loadPairedDevices()
        try {
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            }
            context.registerReceiver(discoveryReceiver, filter)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register discovery receiver: ${e.message}")
        }
    }

    /**
     * Rename local device to 'BLE Keyboard' to make it easy to identify
     */
    @SuppressLint("MissingPermission")
    fun setDeviceName(name: String = DEVICE_NAME_DEFAULT): Boolean {
        return try {
            bluetoothAdapter?.name = name
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "Cannot rename adapter due to permissions: ${e.message}")
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun getLocalDeviceName(): String {
        return try {
            bluetoothAdapter?.name ?: DEVICE_NAME_DEFAULT
        } catch (e: SecurityException) {
            DEVICE_NAME_DEFAULT
        }
    }

    @SuppressLint("MissingPermission")
    fun loadPairedDevices() {
        try {
            val bonded = bluetoothAdapter?.bondedDevices ?: emptySet()
            val list = bonded.map { dev ->
                BluetoothDeviceInfo(
                    name = dev.name ?: "Unknown Device",
                    address = dev.address,
                    rssi = -50,
                    isBonded = true,
                    isBle = false,
                    device = dev
                )
            }
            _pairedDevices.value = list
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException loading paired devices: ${e.message}")
            _pairedDevices.value = emptyList()
        }
    }

    /**
     * Start BLE Scan with RSSI reporting + Fallback Classic Discovery
     */
    @SuppressLint("MissingPermission")
    fun startBleScan() {
        try {
            stopScan()
            _discoveredDevices.value = emptyList()
            _isScanning.value = true
            _connectionStatus.value = ConnectionStatus.Scanning(isBle = true)

            val scanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
            if (scanner != null) {
                val settings = ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .build()
                scanner.startScan(null, settings, bleScanCallback)
                Log.d(TAG, "Started BLE Scan with LOW_LATENCY")
            }

            // Also start classic discovery as auxiliary
            bluetoothAdapter?.startDiscovery()
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException on startBleScan: ${e.message}")
            _isScanning.value = false
            _connectionStatus.value = ConnectionStatus.Error("Thiếu quyền truy cập để quét Bluetooth")
        } catch (e: Exception) {
            Log.e(TAG, "Exception on startBleScan: ${e.message}")
            _isScanning.value = false
            _connectionStatus.value = ConnectionStatus.Error("Không thể bắt đầu quét: ${e.localizedMessage}")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        try {
            _isScanning.value = false
            bluetoothAdapter?.bluetoothLeScanner?.stopScan(bleScanCallback)
            if (bluetoothAdapter?.isDiscovering == true) {
                bluetoothAdapter.cancelDiscovery()
            }
            if (_connectionStatus.value is ConnectionStatus.Scanning) {
                _connectionStatus.value = ConnectionStatus.Disconnected
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping scan: ${e.message}")
        }
    }

    /**
     * Start BLE HID Service (0x1812) and Advertise as "BLE Keyboard"
     */
    @SuppressLint("MissingPermission")
    fun startBleHidServer() {
        stopBleHidServer()
        disconnect()

        setDeviceName(DEVICE_NAME_DEFAULT)

        _isAdvertising.value = true
        _connectionStatus.value = ConnectionStatus.Advertising(
            deviceName = DEVICE_NAME_DEFAULT,
            serviceUuid = "0x1812 (HID Keyboard)"
        )

        // 1. Setup GATT Server with HID (0x1812), Device Info (0x180A), Battery (0x180F)
        setupGattServer()

        // 2. Start BLE Advertising
        startAdvertising()

        // 3. Also run RFCOMM server fallback for maximum compatibility
        startRfcommServer()
    }

    @SuppressLint("MissingPermission")
    private fun setupGattServer() {
        if (bluetoothManager == null) return

        gattServer = bluetoothManager.openGattServer(context, object : BluetoothGattServerCallback() {
            override fun onConnectionStateChange(device: BluetoothDevice?, status: Int, newState: Int) {
                super.onConnectionStateChange(device, status, newState)
                val devName = try { device?.name ?: device?.address ?: "Thiết bị" } catch (e: Exception) { "Thiết bị" }
                val address = device?.address ?: ""

                if (newState == BluetoothProfile.STATE_CONNECTED && device != null) {
                    synchronized(connectedBleDevices) {
                        if (!connectedBleDevices.contains(device)) {
                            connectedBleDevices.add(device)
                        }
                    }
                    connectedDevice = BluetoothDeviceInfo(
                        name = devName,
                        address = address,
                        isBonded = true,
                        isBle = true,
                        device = device
                    )
                    _isAdvertising.value = false
                    _connectionStatus.value = ConnectionStatus.Connected(
                        deviceName = devName,
                        address = address,
                        isBleHid = true,
                        isHostServer = true
                    )
                    serviceScope.launch {
                        _messages.emit("Thiết bị '$devName' đã kết nối BLE HID bàn phím thành công!")
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED && device != null) {
                    synchronized(connectedBleDevices) {
                        connectedBleDevices.remove(device)
                    }
                    if (connectedBleDevices.isEmpty() && currentSocket?.isConnected != true) {
                        _connectionStatus.value = ConnectionStatus.Disconnected
                        serviceScope.launch {
                            _messages.emit("Thiết bị '$devName' đã ngắt kết nối BLE HID.")
                        }
                    }
                }
            }

            override fun onCharacteristicReadRequest(
                device: BluetoothDevice?,
                requestId: Int,
                offset: Int,
                characteristic: BluetoothGattCharacteristic?
            ) {
                super.onCharacteristicReadRequest(device, requestId, offset, characteristic)
                if (characteristic == null) return

                val value = when (characteristic.uuid) {
                    UUID_REPORT_MAP -> KEYBOARD_REPORT_DESCRIPTOR
                    UUID_HID_INFORMATION -> byteArrayOf(0x11, 0x01, 0x00, 0x02) // HID v1.11, normally connectable
                    UUID_PROTOCOL_MODE -> byteArrayOf(0x01) // Report Protocol Mode
                    UUID_BATTERY_LEVEL -> byteArrayOf(100) // 100% battery
                    UUID_PNP_ID -> byteArrayOf(0x02, 0x00, 0xE5.toByte(), 0x00, 0x00, 0x01, 0x00)
                    UUID_MANUFACTURER_NAME -> "Google AI Studio".toByteArray()
                    else -> characteristic.value ?: byteArrayOf()
                }

                val slicedValue = if (offset < value.size) {
                    value.copyOfRange(offset, value.size)
                } else {
                    byteArrayOf()
                }

                try {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, slicedValue)
                } catch (e: Exception) {
                    Log.e(TAG, "Error sending characteristic read response: ${e.message}")
                }
            }

            override fun onDescriptorReadRequest(
                device: BluetoothDevice?,
                requestId: Int,
                offset: Int,
                descriptor: BluetoothGattDescriptor?
            ) {
                super.onDescriptorReadRequest(device, requestId, offset, descriptor)
                if (descriptor == null) return

                val value = when (descriptor.uuid) {
                    UUID_REPORT_REFERENCE -> byteArrayOf(0x00, 0x01) // Report ID: 0, Type: Input Report (1)
                    UUID_CCCD -> BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    else -> descriptor.value ?: byteArrayOf()
                }

                try {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
                } catch (e: Exception) {
                    Log.e(TAG, "Error sending descriptor read response: ${e.message}")
                }
            }

            override fun onDescriptorWriteRequest(
                device: BluetoothDevice?,
                requestId: Int,
                descriptor: BluetoothGattDescriptor?,
                preparedWrite: Boolean,
                responseNeeded: Boolean,
                offset: Int,
                value: ByteArray?
            ) {
                super.onDescriptorWriteRequest(device, requestId, descriptor, preparedWrite, responseNeeded, offset, value)
                if (responseNeeded) {
                    try {
                        gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error sending descriptor write response: ${e.message}")
                    }
                }
            }
        })

        // Build HID Service (0x1812)
        val hidService = BluetoothGattService(UUID_HID_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY)

        // 1. Protocol Mode
        val protocolModeChar = BluetoothGattCharacteristic(
            UUID_PROTOCOL_MODE,
            BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE,
            BluetoothGattCharacteristic.PERMISSION_READ or BluetoothGattCharacteristic.PERMISSION_WRITE
        )
        hidService.addCharacteristic(protocolModeChar)

        // 2. HID Information
        val hidInfoChar = BluetoothGattCharacteristic(
            UUID_HID_INFORMATION,
            BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_READ
        )
        hidService.addCharacteristic(hidInfoChar)

        // 3. HID Control Point
        val hidControlPointChar = BluetoothGattCharacteristic(
            UUID_HID_CONTROL_POINT,
            BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE,
            BluetoothGattCharacteristic.PERMISSION_WRITE
        )
        hidService.addCharacteristic(hidControlPointChar)

        // 4. Report Map
        val reportMapChar = BluetoothGattCharacteristic(
            UUID_REPORT_MAP,
            BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_READ
        )
        hidService.addCharacteristic(reportMapChar)

        // 5. Input Report Characteristic (8 bytes: modifier, reserved, 6 keycodes)
        val reportChar = BluetoothGattCharacteristic(
            UUID_REPORT,
            BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_WRITE,
            BluetoothGattCharacteristic.PERMISSION_READ or BluetoothGattCharacteristic.PERMISSION_WRITE
        )
        // Add CCCD (0x2902)
        val cccd = BluetoothGattDescriptor(
            UUID_CCCD,
            BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE
        )
        reportChar.addDescriptor(cccd)

        // Add Report Reference (0x2908)
        val reportRef = BluetoothGattDescriptor(
            UUID_REPORT_REFERENCE,
            BluetoothGattDescriptor.PERMISSION_READ
        )
        reportChar.addDescriptor(reportRef)

        hidService.addCharacteristic(reportChar)
        inputReportCharacteristic = reportChar

        // Build Device Info Service (0x180A)
        val devInfoService = BluetoothGattService(UUID_DEV_INFO_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY)
        val manufacturerChar = BluetoothGattCharacteristic(
            UUID_MANUFACTURER_NAME,
            BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_READ
        )
        val pnpChar = BluetoothGattCharacteristic(
            UUID_PNP_ID,
            BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_READ
        )
        devInfoService.addCharacteristic(manufacturerChar)
        devInfoService.addCharacteristic(pnpChar)

        // Build Battery Service (0x180F)
        val batteryService = BluetoothGattService(UUID_BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY)
        val batteryLevelChar = BluetoothGattCharacteristic(
            UUID_BATTERY_LEVEL,
            BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_NOTIFY,
            BluetoothGattCharacteristic.PERMISSION_READ
        )
        batteryService.addCharacteristic(batteryLevelChar)

        try {
            gattServer?.addService(devInfoService)
            gattServer?.addService(batteryService)
            gattServer?.addService(hidService)
            Log.d(TAG, "GATT Server configured with HID (0x1812) service successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to add GATT services: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    private fun startAdvertising() {
        bleAdvertiser = bluetoothAdapter?.bluetoothLeAdvertiser
        if (bleAdvertiser == null) {
            Log.w(TAG, "BLE Advertiser is not supported on this device")
            return
        }

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .setConnectable(true)
            .setTimeout(0)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(true)
            .setIncludeTxPowerLevel(false)
            .addServiceUuid(ParcelUuid(UUID_HID_SERVICE))
            .build()

        bleAdvertiser?.startAdvertising(settings, data, object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                Log.d(TAG, "BLE Advertising started successfully as '$DEVICE_NAME_DEFAULT' (0x1812)")
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e(TAG, "BLE Advertising failed with code: $errorCode")
            }
        })
    }

    @SuppressLint("MissingPermission")
    private fun startRfcommServer() {
        serverJob?.cancel()
        serverJob = serviceScope.launch(Dispatchers.IO) {
            try {
                val server = bluetoothAdapter?.listenUsingRfcommWithServiceRecord(DEVICE_NAME_DEFAULT, SPP_UUID)
                serverSocket = server

                while (_isAdvertising.value && currentSocket?.isConnected != true) {
                    val socket = try {
                        server?.accept()
                    } catch (e: IOException) {
                        null
                    }

                    if (socket != null) {
                        currentSocket = socket
                        outputStream = socket.outputStream
                        val devName = try {
                            socket.remoteDevice.name ?: socket.remoteDevice.address
                        } catch (e: SecurityException) {
                            socket.remoteDevice.address
                        }
                        val devAddress = socket.remoteDevice.address
                        connectedDevice = BluetoothDeviceInfo(
                            name = devName,
                            address = devAddress,
                            isBonded = true,
                            isBle = false,
                            device = socket.remoteDevice
                        )
                        _isAdvertising.value = false
                        _connectionStatus.value = ConnectionStatus.Connected(
                            deviceName = devName,
                            address = devAddress,
                            isBleHid = false,
                            isHostServer = true
                        )
                        serviceScope.launch {
                            _messages.emit("Thiết bị '$devName' đã kết nối bàn phím!")
                        }
                        try {
                            server?.close()
                        } catch (_: Exception) {}
                        break
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "RFCOMM server error: ${e.message}")
            }
        }
    }

    fun stopBleHidServer() {
        _isAdvertising.value = false
        serverJob?.cancel()
        serverJob = null

        try {
            bleAdvertiser?.stopAdvertising(object : AdvertiseCallback() {})
        } catch (_: Exception) {}

        try {
            gattServer?.close()
            gattServer = null
        } catch (_: Exception) {}

        try {
            serverSocket?.close()
            serverSocket = null
        } catch (_: Exception) {}

        synchronized(connectedBleDevices) {
            connectedBleDevices.clear()
        }
    }

    /**
     * Connect to a selected remote BLE or Classic Bluetooth device
     */
    @SuppressLint("MissingPermission")
    suspend fun connectToDevice(deviceInfo: BluetoothDeviceInfo): Boolean {
        return withContext(Dispatchers.IO) {
            disconnect()
            _connectionStatus.value = ConnectionStatus.Connecting(deviceInfo.name)
            stopScan()

            val device = deviceInfo.device ?: try {
                bluetoothAdapter?.getRemoteDevice(deviceInfo.address)
            } catch (e: Exception) {
                null
            }

            if (device == null) {
                _connectionStatus.value = ConnectionStatus.Error("Không tìm thấy thiết bị '${deviceInfo.name}'", "DEV_NOT_FOUND")
                return@withContext false
            }

            var socket: BluetoothSocket? = null
            try {
                socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                socket.connect()
                currentSocket = socket
                outputStream = socket.outputStream
                connectedDevice = deviceInfo
                _connectionStatus.value = ConnectionStatus.Connected(
                    deviceName = deviceInfo.name,
                    address = deviceInfo.address,
                    isBleHid = deviceInfo.isBle,
                    isHostServer = false
                )
                serviceScope.launch {
                    _messages.emit("Đã kết nối thành công tới ${deviceInfo.name} (${deviceInfo.address})")
                }
                true
            } catch (e: Exception) {
                Log.w(TAG, "Direct SPP failed, trying reflection fallback: ${e.message}")
                try {
                    val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    socket = method.invoke(device, 1) as? BluetoothSocket
                    socket?.connect()
                    currentSocket = socket
                    outputStream = socket?.outputStream
                    connectedDevice = deviceInfo
                    _connectionStatus.value = ConnectionStatus.Connected(
                        deviceName = deviceInfo.name,
                        address = deviceInfo.address,
                        isBleHid = deviceInfo.isBle,
                        isHostServer = false
                    )
                    serviceScope.launch {
                        _messages.emit("Đã kết nối thành công tới ${deviceInfo.name}")
                    }
                    true
                } catch (fallbackEx: Exception) {
                    Log.e(TAG, "Connection error: ${fallbackEx.message}")
                    try {
                        socket?.close()
                    } catch (_: Exception) {}
                    _connectionStatus.value = ConnectionStatus.Error(
                        "Không thể kết nối tới ${deviceInfo.name}: ${fallbackEx.localizedMessage ?: "Thiết bị từ chối kết nối"}",
                        "CONN_FAILED"
                    )
                    false
                }
            }
        }
    }

    /**
     * Send standard 8-byte HID report via BLE GATT notification or RFCOMM stream
     */
    @SuppressLint("MissingPermission")
    fun sendHidReport(report: ByteArray): Boolean {
        var sentAny = false

        // 1. Send via BLE GATT Server Notification if clients connected
        val characteristic = inputReportCharacteristic
        val server = gattServer
        if (server != null && characteristic != null) {
            characteristic.value = report
            synchronized(connectedBleDevices) {
                for (dev in connectedBleDevices) {
                    try {
                        val notified = server.notifyCharacteristicChanged(dev, characteristic, false)
                        if (notified) sentAny = true
                    } catch (e: Exception) {
                        Log.e(TAG, "Error notifying BLE device: ${e.message}")
                    }
                }
            }
        }

        // 2. Also send over RFCOMM socket stream if connected
        val stream = outputStream
        if (stream != null && currentSocket?.isConnected == true) {
            try {
                stream.write(report)
                stream.flush()
                sentAny = true
            } catch (e: IOException) {
                Log.e(TAG, "Error writing to RFCOMM stream: ${e.message}")
                disconnect()
                _connectionStatus.value = ConnectionStatus.Error("Mất kết nối Bluetooth khi truyền keycode", "DISCONNECTED")
            }
        }

        return sentAny
    }

    /**
     * Send HID Key Press (8-byte report) followed by Key Release (all zeros)
     */
    suspend fun sendHidKeyPressAndRelease(keyCode: Byte, modifier: Byte = 0x00, releaseDelayMs: Long = 20L): Boolean {
        val pressReport = HidKeyCodes.createPressReport(keyCode, modifier)
        val releaseReport = HidKeyCodes.createReleaseReport()

        val pressSuccess = sendHidReport(pressReport)
        delay(releaseDelayMs)
        sendHidReport(releaseReport)

        return pressSuccess
    }

    /**
     * Send a 4-digit number sequence (e.g. "1234") as HID keycodes with press & release per digit,
     * followed optionally by Enter (0x28)
     */
    suspend fun sendNumberAsKeycodes(numberStr: String, withEnter: Boolean = true): Boolean {
        var allSuccess = true
        for (char in numberStr) {
            val code = HidKeyCodes.getKeyCodeForChar(char)
            if (code != HidKeyCodes.KEY_NONE) {
                val ok = sendHidKeyPressAndRelease(code, releaseDelayMs = 15L)
                if (!ok) allSuccess = false
                delay(15L)
            }
        }

        if (withEnter) {
            delay(15L)
            val enterOk = sendHidKeyPressAndRelease(HidKeyCodes.KEY_ENTER, releaseDelayMs = 20L)
            if (!enterOk) allSuccess = false
        }

        return allSuccess
    }

    /**
     * Send raw text as ASCII bytes (legacy fallback)
     */
    fun sendData(data: ByteArray): Boolean {
        val stream = outputStream
        if (stream == null || currentSocket?.isConnected != true) {
            return false
        }
        return try {
            stream.write(data)
            stream.flush()
            true
        } catch (e: IOException) {
            Log.e(TAG, "Error sending data: ${e.message}")
            disconnect()
            _connectionStatus.value = ConnectionStatus.Error("Mất kết nối khi gửi dữ liệu", "DISCONNECTED")
            false
        }
    }

    fun disconnect() {
        stopScan()
        stopBleHidServer()

        try {
            outputStream?.close()
            outputStream = null
        } catch (_: Exception) {}

        try {
            currentSocket?.close()
            currentSocket = null
        } catch (_: Exception) {}

        connectedDevice = null
        _connectionStatus.value = ConnectionStatus.Disconnected
    }

    fun cleanup() {
        disconnect()
        try {
            context.unregisterReceiver(discoveryReceiver)
        } catch (_: Exception) {}
    }
}
