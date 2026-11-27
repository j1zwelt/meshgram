package ru.j1zwelt.meshgram.mesh

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertisingSet
import android.bluetooth.le.AdvertisingSetCallback
import android.bluetooth.le.AdvertisingSetParameters
import android.bluetooth.le.BluetoothLeAdvertiser
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import androidx.core.app.ActivityCompat
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class MeshManager(private val context: Context, val onTurnBluetooth: () -> Unit) {
    var chat: Chat? = null

    private val meshUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter

    private var bleScanner: BluetoothLeScanner? = null
    private val discoveredDevices = ConcurrentHashMap<String, BluetoothDevice>()
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            Log.i("MeshManager", "onScanResult($callbackType, ${result.device.address})")
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e("MeshManager", "onScanFailed($errorCode)")
        }
    }

    private var bleAdvertiser: BluetoothLeAdvertiser? = null
    private val advertiseCallback = object : AdvertisingSetCallback() {
        override fun onAdvertisingSetStarted(
            advertisingSet: AdvertisingSet?, txPower: Int, status: Int
        ) {
            if (status == ADVERTISE_SUCCESS) {
                Log.i("MeshManager", "AdvertisingSet успешно запущен! txPower=$txPower")
            } else {
                Log.e("MeshManager", "Ошибка запуска AdvertisingSet: status=$status")
            }
        }

        override fun onAdvertisingSetStopped(advertisingSet: AdvertisingSet?) {
            Log.i("MeshManager", "AdvertisingSet остановлен")
        }
    }

    private var gattServer: BluetoothGattServer? = null
    private val gattServerCallback = object : BluetoothGattServerCallback() {
        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice,
            requestId: Int,
            characteristic: BluetoothGattCharacteristic,
            preparedWrite: Boolean,
            responseNeeded: Boolean,
            offset: Int,
            value: ByteArray?
        ) {
            if (responseNeeded && ActivityCompat.checkSelfPermission(
                    context, Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
            ) gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)

            value?.let { bytes ->
                val rawJson = String(bytes, Charsets.UTF_8)
                Log.i("MeshManager", "onCharacteristicWriteRequest($rawJson)$rawJson")
                // TODO: отправить дальше
            }
        }
    }

    fun startScan() {
        if (!hasScanPermission()) {
            Log.e("MeshManager", "startScan: Нет разрешения на сканирование")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.e("MeshManager", "startScan(): Bluetooth выключен")
            onTurnBluetooth()
        }

        bleScanner = bluetoothAdapter.bluetoothLeScanner
        if (bleScanner == null) return

        val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(meshUuid)).build()
        val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_FIRST_MATCH).build()

        discoveredDevices.clear()
        bleScanner?.startScan(listOf(filter), settings, scanCallback)
    }

    fun stopScan() {
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        bleScanner?.stopScan(scanCallback)
        bleScanner = null
    }

    fun startAdvertising() {
        if (!hasAdvertisePermission()) {
            Log.e("MeshManager", "startAdvertising(): Нет разрешения BLUETOOTH_ADVERTISE")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.e("MeshManager", "startAdvertising(): Bluetooth выключен")
            onTurnBluetooth()
            return
        }

        bleAdvertiser = bluetoothAdapter.bluetoothLeAdvertiser
        if (bleAdvertiser == null) return

        val parameters = AdvertisingSetParameters.Builder().setLegacyMode(true).setConnectable(true)
            .setScannable(true).setInterval(AdvertisingSetParameters.INTERVAL_LOW)
            .setTxPowerLevel(AdvertisingSetParameters.TX_POWER_HIGH).build()

        val data =
            AdvertiseData.Builder().setIncludeDeviceName(false).addServiceUuid(ParcelUuid(meshUuid))
                .build()

        bleAdvertiser?.startAdvertisingSet(parameters, data, null, null, null, advertiseCallback)
    }

    fun stopAdvertising() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ActivityCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_ADVERTISE
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        bleAdvertiser?.stopAdvertisingSet(advertiseCallback)
        bleAdvertiser = null
    }

    fun startGattServer() {
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        ) return

        gattServer = bluetoothManager.openGattServer(context, gattServerCallback)

        val service = BluetoothGattService(meshUuid, BluetoothGattService.SERVICE_TYPE_PRIMARY)
        val characteristic = BluetoothGattCharacteristic(
            meshUuid,
            BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE,
            BluetoothGattCharacteristic.PERMISSION_WRITE
        )

        service.addCharacteristic(characteristic)
        gattServer?.addService(service)
    }

    fun clearGattServers() {
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        gattServer?.clearServices()
        gattServer = null
    }

    fun sendMessage(message: Message) {
        chat?.let { chat ->

        }
    }

    private fun hasScanPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ActivityCompat.checkSelfPermission(
            context, Manifest.permission.BLUETOOTH_SCAN
        ) == PackageManager.PERMISSION_GRANTED
        else ActivityCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasAdvertisePermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || ActivityCompat.checkSelfPermission(
            context, Manifest.permission.BLUETOOTH_ADVERTISE
        ) == PackageManager.PERMISSION_GRANTED
    }
}