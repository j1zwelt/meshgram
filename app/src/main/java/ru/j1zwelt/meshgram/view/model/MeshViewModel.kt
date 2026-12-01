package ru.j1zwelt.meshgram.view.model

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.gson.Gson
import ru.j1zwelt.meshgram.App
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Chat.Companion.toChatsList
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.model.User

class MeshViewModel(application: Application) : AndroidViewModel(application),
    DefaultLifecycleObserver {
    private val meshManager = (application as App).meshManager
    private var sharedPreferences = application.getSharedPreferences("my_prefs", MODE_PRIVATE)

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
    val isSelectionMode = selectedChats.isNotEmpty()

    var language by mutableStateOf(sharedPreferences.getString("language", null))
    var darkTheme by mutableStateOf(
        if (sharedPreferences.contains("darkTheme")) {
            sharedPreferences.getBoolean("darkTheme", false)
        } else null
    )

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
        Log.d("MeshViewModel", "onResume()")
        isAppInFocus = true
        if (chats.isEmpty()) loadChats()
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        Log.d("MeshViewModel", "onPause()")
        isAppInFocus = false
        saveChats()
        savePreferences()
    }

    override fun onCleared() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(this)
    }

    private fun loadChats() {
        val savedChatsJson = sharedPreferences.getString("saved_chats", "")
        chats.addAll(savedChatsJson.toChatsList())
    }

    private fun saveChats() {
        sharedPreferences.edit {
            val json = Gson().toJson(chats.toMutableList())
            putString("saved_chats", json)
        }
    }

    private fun savePreferences() {
        sharedPreferences.edit {
            putString("language", language)
            if (darkTheme != null) putBoolean("darkTheme", darkTheme!!)
            else remove("darkTheme")
        }
    }
}