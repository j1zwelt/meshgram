package ru.j1zwelt.meshgram.view.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import ru.j1zwelt.meshgram.App
import ru.j1zwelt.meshgram.model.Message

class MeshViewModel(application: Application) : AndroidViewModel(application) {
    private val meshManager = (application as App).meshManager

    fun sendMessage(message: Message) {
        meshManager.sendMessage(message)
    }
}