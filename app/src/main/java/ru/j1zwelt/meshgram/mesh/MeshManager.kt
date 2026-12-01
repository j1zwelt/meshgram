package ru.j1zwelt.meshgram.mesh

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattConnectionSettings
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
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
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.gson.Gson
import ru.j1zwelt.meshgram.MainActivity
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.model.Message.Companion.toMessage
import ru.j1zwelt.meshgram.model.User.Companion.toUser
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class MeshManager(private val context: Context, private val sharedPreferences: SharedPreferences) {
    val chats = mutableStateListOf<Chat>()
    var activeUserName by mutableStateOf<String?>(null)
    var isAppInFocus by mutableStateOf(false)

    private val meshUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val charUuid = UUID.fromString("0000aaaa-0000-1000-8000-00805f9b34fb")

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter

    private var bleScanner: BluetoothLeScanner? = null
    private val devices = ConcurrentHashMap<String, BluetoothDevice>()
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            if (result.scanRecord?.serviceUuids?.any { it.uuid == meshUuid } != true) return

            val device = result.device ?: return
            if (devices.putIfAbsent(device.address, device) == null) {
                Log.i("MeshManager", "onScanResult(${device.address})")
            }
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
            Log.i("MeshManager", "onAdvertisingSetStarted($status)")
        }

        override fun onAdvertisingSetStopped(advertisingSet: AdvertisingSet?) {
            Log.d("MeshManager", "onAdvertisingSetStopped()")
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
                ) != PackageManager.PERMISSION_GRANTED
            ) return

            gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
            value?.let { bytes ->
                val profile = sharedPreferences.getString("my_profile", null).toUser()
                val userName = profile.userName
                val bytes = String(bytes, Charsets.UTF_8)
                val message = bytes.toMessage().copy(isFromMe = false)

                Log.i("MeshManager", "onCharacteristicWriteRequest($message)")
                if (userName == message.toUser) {
                    val sender = message.fromUser ?: return@let
                    val existingChat = chats.find { it.user.userName == sender.userName }
                    if (existingChat != null) {
                        if (existingChat.user.name == null) existingChat.user.name =
                            message.fromUser.name
                        existingChat.messages.add(message)
                        if ((!isAppInFocus || activeUserName != message.fromUser.userName) && !existingChat.isMute) {
                            showNotification(message)
                        }
                    } else {
                        chats.add(Chat(sender, mutableStateListOf(message)))
                        showNotification(message)
                    }
                } else {
                    userName?.let {
                        if (!message.excludeUsers.contains(it)) message.excludeUsers.add(it)
                    }

                    sendMessage(message)
                }
            }
        }

        override fun onServiceAdded(status: Int, service: BluetoothGattService?) {
            super.onServiceAdded(status, service)
            Log.i("MeshManager", "onServiceAdded($status)")
        }
    }

    init {
        createNotificationChannel()
    }

    fun startScan() {
        if (!hasScanPermission()) {
            Log.e("MeshManager", "startScan(): BLUETOOTH_SCAN")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.e("MeshManager", "startScan(): Bluetooth выключен")
            return
        }

        bleScanner = bluetoothAdapter.bluetoothLeScanner
        if (bleScanner == null) return

        val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(meshUuid)).build()
        val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_FIRST_MATCH).build()

        devices.clear()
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
            Log.e("MeshManager", "startAdvertising(): BLUETOOTH_ADVERTISE")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.e("MeshManager", "startAdvertising(): Bluetooth выключен")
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
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        gattServer = bluetoothManager.openGattServer(context, gattServerCallback)

        val service = BluetoothGattService(meshUuid, BluetoothGattService.SERVICE_TYPE_PRIMARY)
        val characteristic = BluetoothGattCharacteristic(
            charUuid,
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
        val targets = devices.filter { message.fromUser?.userName !in message.excludeUsers }.values

        val json = Gson().toJson(message)
        val bytes = json.toByteArray(Charsets.UTF_8)

        Log.i("MeshManager", "Доступные девайсы: $devices")
        Log.i("MeshManager", "Фильтрованные девайсы: $targets")

        targets.forEach { device ->
            if (ActivityCompat.checkSelfPermission(
                    context, Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) return

            val callback = object : BluetoothGattCallback() {
                @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
                override fun onConnectionStateChange(
                    gatt: BluetoothGatt, status: Int, newState: Int
                ) {
                    Log.d("MeshManager", "onConnectionStateChange()")
                    if (newState == BluetoothProfile.STATE_CONNECTED) {
                        gatt.requestMtu(512)
                    } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                        gatt.close()
                    }
                }

                @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
                override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
                    Log.d("MeshManager", "onMtuChanged()")
                    gatt.discoverServices()
                }

                @Suppress("DEPRECATION")
                @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
                override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                    val service = gatt.getService(meshUuid) ?: run {
                        Log.e("MeshManager", "onServicesDiscovered(): Сервис $meshUuid не найден!")
                        gatt.disconnect()
                        return
                    }

                    val characteristic = service.getCharacteristic(charUuid) ?: run {
                        Log.e(
                            "MeshManager",
                            "onServicesDiscovered(): Характеристика $charUuid не найдена!"
                        )
                        gatt.disconnect()
                        return
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        gatt.writeCharacteristic(
                            characteristic, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                        )
                    } else {
                        characteristic.value = bytes
                        gatt.writeCharacteristic(characteristic)
                    }
                }

                @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
                override fun onCharacteristicWrite(
                    gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int
                ) {
                    Log.d("MeshManager", "onCharacteristicWrite()")
                    gatt.disconnect()
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
                val settings = BluetoothGattConnectionSettings.Builder()
                    .setTransport(BluetoothDevice.TRANSPORT_LE).build()
                device.connectGatt(settings, context.mainExecutor, callback)
            } else {
                @Suppress("DEPRECATION") device.connectGatt(
                    context, false, callback, BluetoothDevice.TRANSPORT_LE
                )
            }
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

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.incoming_messages),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notifications_about_new_messages)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "MESH_CHANNEL_MESSAGES"
        const val NOTIFICATION_ID = 1002
    }

    fun showNotification(message: Message) {
        val userName = message.fromUser?.userName
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val intent = Intent(context, MainActivity::class.java).apply {
            action = "ru.j1zwelt.meshgram.OPEN_CHAT_$userName"
            flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("from_user_name", userName)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID).setSmallIcon(R.drawable.ic_logo)
                .setContentTitle(message.fromUser?.name ?: userName).setContentText(message.text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE).setContentIntent(pendingIntent)
                .setAutoCancel(true)

        NotificationManagerCompat.from(context)
            .notify(NOTIFICATION_ID + message.hashCode(), notification.build())
    }
}