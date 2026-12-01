package ru.j1zwelt.meshgram.model

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

data class Chat(
    val user: User,
    val messages: SnapshotStateList<Message> = mutableStateListOf(),
    var isPinned: Boolean = false,
    var isMute: Boolean = false
) {
    companion object {
        fun String?.toChatsList(): SnapshotStateList<Chat> {
            val list = androidx.compose.runtime.mutableStateListOf<Chat>()
            if (this.isNullOrBlank()) return list

            val array = com.google.gson.Gson().fromJson(this, Array<Chat>::class.java)
            if (array != null) list.addAll(array)

            return list
        }
    }
}