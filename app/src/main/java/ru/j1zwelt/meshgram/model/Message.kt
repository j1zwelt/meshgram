package ru.j1zwelt.meshgram.model

data class Message(
    val text: String = "",
    val replyTo: Message? = null,
    val isFromMe: Boolean = false,
    val fromUser: User? = null,
    val toUser: String? = null,
    val time: Long = System.currentTimeMillis(),
    val excludeUsers: MutableList<String> = mutableListOf()
) {
    companion object {
        fun Long.toFormattedTime(): String {
            val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            return sdf.format(this)
        }

        fun String?.toMessage(): Message {
            return if (this != null)
                com.google.gson.Gson().fromJson(this, Message::class.java)
            else Message()
        }
    }
}
