package ru.j1zwelt.meshgram.view.model

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import ru.j1zwelt.meshgram.App
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.mesh.MeshService
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message

class MeshViewModel(application: Application) : AndroidViewModel(application),
    DefaultLifecycleObserver {
    private val meshManager = (application as App).meshManager
    val storage = Storage(application)
    private val chatsStorage = storage.chats
    private val preferencesStorage = storage.preferences

    val chats = meshManager.chats
    var isAppInFocus: Boolean
        get() = meshManager.isAppInFocus
        set(value) {
            meshManager.isAppInFocus = value
        }
    val currentChat: Chat?
        get() = chats.find { it.user.userName == meshManager.activeUserName }

    init {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    var selectedChats = mutableStateListOf<Chat>()
    var selectedMessages = mutableStateListOf<Message>()

    var isServiceActive by mutableStateOf(false)

    var language by mutableIntStateOf(preferencesStorage.getLanguage())
    var theme by mutableIntStateOf(preferencesStorage.getTheme())

    fun openChat(userName: String?) {
        meshManager.activeUserName = userName
    }

    fun closeChat() {
        meshManager.activeUserName = null
    }

    fun clearChatHistory() {
        currentChat?.messages?.clear()
    }

    fun deleteChat() {
        chats.remove(currentChat)
    }

    fun sendMessage(message: Message) {
        meshManager.sendMessage(message)
        currentChat?.messages?.add(message)
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        isAppInFocus = true
        if (chats.isEmpty()) {
            val loadedChats = chatsStorage.loadChats()
            chats.addAll(loadedChats)
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        isAppInFocus = false
        chatsStorage.saveChats(chats.toList())
        preferencesStorage.let {
            it.putLanguage(language)
            it.putTheme(theme)
        }
    }

    override fun onCleared() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(this)
    }

    companion object {
        fun Context.startMeshService() {
            val intent = Intent(this, MeshService::class.java)
            ContextCompat.startForegroundService(this, intent)
        }

        fun Context.stopMeshService() {
            val intent = Intent(this, MeshService::class.java)
            this.stopService(intent)
        }

        fun Context.restartMeshService() {
            val intent = Intent(this, MeshService::class.java).apply {
                action = MeshService.ACTION_RESTART
            }
            ContextCompat.startForegroundService(this, intent)
        }
    }
}