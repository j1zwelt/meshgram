package ru.j1zwelt.meshgram

import android.app.Application
import ru.j1zwelt.meshgram.mesh.MeshManager
import ru.j1zwelt.meshgram.mesh.MeshService

class App : Application() {
    lateinit var meshManager: MeshManager
        private set

    override fun onCreate() {
        super.onCreate()
        meshManager = MeshManager(applicationContext)
    }
}