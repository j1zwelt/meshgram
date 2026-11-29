package ru.j1zwelt.meshgram.view.model

import android.app.Application
import android.content.Context.MODE_PRIVATE
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import ru.j1zwelt.meshgram.App
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Chat.Companion.toChatsList
import ru.j1zwelt.meshgram.model.Message

class MeshViewModel(application: Application) : AndroidViewModel(application) {
    private val meshManager = (application as App).meshManager
    val chats = meshManager.chats
    var isAppInFocus: Boolean
        get() = meshManager.isAppInFocus
        set(value) {
            meshManager.isAppInFocus = value
        }

    init {
        if (chats.isEmpty()) {
            val sharedPreferences = application.getSharedPreferences("my_prefs", MODE_PRIVATE)
            val savedChatsJson = sharedPreferences.getString("saved_chats", "")
            chats.addAll(savedChatsJson.toChatsList())
        }
    }

    val currentChat: Chat?
        get() = chats.find { it.user.userName == meshManager.activeUserName }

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
}