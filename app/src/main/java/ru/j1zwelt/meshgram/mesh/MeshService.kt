package ru.j1zwelt.meshgram.mesh

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import ru.j1zwelt.meshgram.App
import ru.j1zwelt.meshgram.R

class MeshService : android.app.Service() {
    private val meshManager by lazy {
        (application as App).meshManager
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("MeshService", "onCreate()")
        meshManager.apply {
            startScan()
            startAdvertising()
            startGattServer()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("MeshService", "onStartCommand()")
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.app_name),
            NotificationManager.IMPORTANCE_LOW
        )

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.you_re_a_participant_in_a_mesh_network))
            .setSmallIcon(R.drawable.ic_logo)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        if (intent?.action == ACTION_RESTART) {
            meshManager.apply {
                stopScan()
                stopAdvertising()
                clearGattServers()

                startScan()
                startAdvertising()
                startGattServer()
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("MeshService", "onDestroy()")
        meshManager.apply {
            stopScan()
            stopAdvertising()
            clearGattServers()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_RESTART = "ru.j1zwelt.meshgram.ACTION_RESTART"
        const val CHANNEL_ID = "MESH_CHANNEL_ID"
        const val NOTIFICATION_ID = 1001
    }
}