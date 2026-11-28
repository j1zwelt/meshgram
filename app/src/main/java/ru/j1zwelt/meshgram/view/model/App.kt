package ru.j1zwelt.meshgram.view.model

import android.app.Application
import ru.j1zwelt.meshgram.mesh.MeshManager

class App : Application() {
    lateinit var meshManager: MeshManager
        private set

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("my_prefs", MODE_PRIVATE)
        meshManager = MeshManager(applicationContext, prefs)
    }
}