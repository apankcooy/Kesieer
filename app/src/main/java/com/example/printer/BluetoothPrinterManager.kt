package com.example.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.UUID

data class BtDeviceItem(
    val name: String,
    val address: String,
    val isPaired: Boolean
)

sealed class PrinterStatus {
    object Disconnected : PrinterStatus()
    object Connecting : PrinterStatus()
    data class Connected(val deviceName: String, val address: String) : PrinterStatus()
    data class Error(val message: String) : PrinterStatus()
}

class BluetoothPrinterManager(private val context: Context) {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private var activeSocket: BluetoothSocket? = null
    private var activeOutputStream: OutputStream? = null

    private val _printerStatus = MutableStateFlow<PrinterStatus>(PrinterStatus.Disconnected)
    val printerStatus: StateFlow<PrinterStatus> = _printerStatus.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<BtDeviceItem>>(emptyList())
    val discoveredDevices: StateFlow<List<BtDeviceItem>> = _discoveredDevices.asStateFlow()

    private var receiverRegistered = false

    private val discoveryReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action
            if (BluetoothDevice.ACTION_FOUND == action) {
                val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                }
                device?.let { dev ->
                    val name = dev.name ?: "Perangkat Printer (${dev.address})"
                    val address = dev.address ?: return
                    val newItem = BtDeviceItem(name = name, address = address, isPaired = dev.bondState == BluetoothDevice.BOND_BONDED)
                    
                    val currentList = _discoveredDevices.value.toMutableList()
                    if (currentList.none { it.address == address }) {
                        currentList.add(newItem)
                        _discoveredDevices.value = currentList
                    }
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED == action) {
                _isScanning.value = false
            }
        }
    }

    fun isBluetoothAvailable(): Boolean = bluetoothAdapter != null

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BtDeviceItem> {
        val adapter = bluetoothAdapter ?: return emptyList()
        return try {
            adapter.bondedDevices.map { dev ->
                BtDeviceItem(
                    name = dev.name ?: "Unknown Printer",
                    address = dev.address,
                    isPaired = true
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        val adapter = bluetoothAdapter ?: return
        if (!adapter.isEnabled) return

        try {
            if (!receiverRegistered) {
                val filter = IntentFilter().apply {
                    addAction(BluetoothDevice.ACTION_FOUND)
                    addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                }
                context.registerReceiver(discoveryReceiver, filter)
                receiverRegistered = true
            }

            _discoveredDevices.value = getPairedDevices()
            _isScanning.value = true

            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
            adapter.startDiscovery()
        } catch (e: Exception) {
            _isScanning.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        try {
            bluetoothAdapter?.cancelDiscovery()
            _isScanning.value = false
        } catch (e: Exception) {
            // Ignore
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connect(address: String, deviceName: String): Boolean = withContext(Dispatchers.IO) {
        val adapter = bluetoothAdapter ?: return@withContext false
        disconnect()

        _printerStatus.value = PrinterStatus.Connecting

        try {
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
            val device = adapter.getRemoteDevice(address)
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()

            activeSocket = socket
            activeOutputStream = socket.outputStream
            _printerStatus.value = PrinterStatus.Connected(deviceName = deviceName, address = address)
            true
        } catch (e: Exception) {
            disconnect()
            _printerStatus.value = PrinterStatus.Error(e.message ?: "Gagal terhubung ke printer")
            false
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun printBytes(bytes: ByteArray, targetAddress: String? = null, targetName: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // If not connected or socket closed, attempt auto-reconnect if address provided
            if (activeSocket == null || activeSocket?.isConnected != true || activeOutputStream == null) {
                if (!targetAddress.isNullOrBlank()) {
                    val connected = connect(targetAddress, targetName ?: "Printer")
                    if (!connected) {
                        return@withContext Result.failure(Exception("Printer tidak terhubung. Periksa koneksi Bluetooth."))
                    }
                } else {
                    return@withContext Result.failure(Exception("Printer belum dipilih atau belum terhubung."))
                }
            }

            activeOutputStream?.let { stream ->
                stream.write(bytes)
                stream.flush()
                Result.success(Unit)
            } ?: Result.failure(Exception("Stream output printer tidak tersedia."))
        } catch (e: Exception) {
            disconnect()
            _printerStatus.value = PrinterStatus.Error("Gagal mencetak: ${e.message}")
            Result.failure(e)
        }
    }

    fun disconnect() {
        try {
            activeOutputStream?.close()
        } catch (e: Exception) { /* ignore */ }
        try {
            activeSocket?.close()
        } catch (e: Exception) { /* ignore */ }
        activeOutputStream = null
        activeSocket = null
        _printerStatus.value = PrinterStatus.Disconnected
    }

    fun cleanup() {
        disconnect()
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(discoveryReceiver)
                receiverRegistered = false
            } catch (e: Exception) { /* ignore */ }
        }
    }
}
