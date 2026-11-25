package ru.j1zwelt.meshgram.model

data class User(val name: String? = null, val userName: String? = null) {
    companion object {
        fun String?.toUser(): User {
            return if (this != null)
                com.google.gson.Gson().fromJson(this, User::class.java)
            else User()
        }
    }
}
