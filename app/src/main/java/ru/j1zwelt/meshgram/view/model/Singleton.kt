package ru.j1zwelt.meshgram.view.model

import androidx.compose.runtime.mutableStateListOf
import ru.j1zwelt.meshgram.model.Chat

object Singleton {
    val chats = mutableStateListOf<Chat>()
}