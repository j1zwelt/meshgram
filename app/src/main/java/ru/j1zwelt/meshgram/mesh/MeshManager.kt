package ru.j1zwelt.meshgram.mesh

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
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
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class MeshManager(private val context: Context, val onTurnBluetooth: () -> Unit) {
    private val serviceUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter

    private var bleScanner: BluetoothLeScanner? = null
    private val discoveredDevices = ConcurrentHashMap<String, BluetoothDevice>()
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            Log.d("MeshManager", "onScanResult($callbackType, $result)")
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e("MeshManager", "onScanFailed($errorCode)")
        }
    }

    private var bleAdvertiser: BluetoothLeAdvertiser? = null
    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            Log.d("MeshManager", "onStartSuccess($settingsInEffect.)")
        }

        override fun onStartFailure(errorCode: Int) {
            Log.e("MeshManager", "onStartFailure($errorCode)")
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

        val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(serviceUuid)).build()
        val settings =
            ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()

        discoveredDevices.clear()
        bleScanner?.startScan(listOf(filter), settings, scanCallback)
        Log.i("MeshManager", "startScan(): BLE-Scan запущен")
    }

    fun startAdvertising() {
        if (!hasAdvertisePermission()) {
            Log.e("MeshManager", "startAdvertising(): Нет разрешения BLUETOOTH_ADVERTISE")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.e("MeshManager", "startAdvertising(): Bluetooth выключен")
            onTurnBluetooth()
        }

        bleAdvertiser = bluetoothAdapter.bluetoothLeAdvertiser
        if (bleAdvertiser == null) return

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY).setConnectable(true)
            .setTimeout(0).build()

        val data = AdvertiseData.Builder().setIncludeDeviceName(false)
            .addServiceUuid(ParcelUuid(serviceUuid)).build()

        bleAdvertiser?.startAdvertising(settings, data, advertiseCallback)
        Log.i("MeshManager", "startScan(): BLE-Advertising запущен")
    }

    fun stopScan() {
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        bleScanner?.stopScan(scanCallback)
        Log.w("MeshManager", "stopScan()")
    }

    fun stopAdvertising() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ActivityCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_ADVERTISE
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        bleAdvertiser?.stopAdvertising(advertiseCallback)
        Log.w("MeshManager", "stopAdvertising()")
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