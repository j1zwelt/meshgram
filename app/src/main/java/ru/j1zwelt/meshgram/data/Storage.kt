package ru.j1zwelt.meshgram.data

import android.content.Context
import android.content.Context.MODE_PRIVATE
import androidx.core.content.edit
import com.google.gson.Gson
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Chat.Companion.toChatsList
import ru.j1zwelt.meshgram.model.User
import ru.j1zwelt.meshgram.model.User.Companion.toUser

class Storage(private val context: Context) {
    val preferences by lazy { Preferences() }
    val chats by lazy { Chats() }
    val profile by lazy { Profile() }

    private val gson = Gson()

    inner class Preferences {
        private val sharedPreferences = context.getSharedPreferences("preferences", MODE_PRIVATE)

        fun putLanguage(value: Int) {
            sharedPreferences.edit {
                putInt("language", value)
            }
        }

        fun getLanguage(): Int {
            return sharedPreferences.getInt("language", 0)
        }

        fun putTheme(value: Int) {
            sharedPreferences.edit {
                putInt("theme", value)
            }
        }

        fun getTheme(): Int {
            return sharedPreferences.getInt("theme", 0)
        }

        fun putTextSize(value: Float) {
            sharedPreferences.edit {
                putFloat("textSize", value)
            }
        }

        fun getTextSize(): Float {
            return sharedPreferences.getFloat("textSize", 16f)
        }

        fun putCardCorners(value: Float) {
            sharedPreferences.edit {
                putFloat("cardCorners", value)
            }
        }

        fun getCardCorners(): Float {
            return sharedPreferences.getFloat("cardCorners", 16f)
        }

        fun putTextIndentation(value: Float) {
            sharedPreferences.edit {
                putFloat("textIndentation", value)
            }
        }

        fun getTextIndentation(): Float {
            return sharedPreferences.getFloat("textIndentation", 16f)
        }

        fun putIsAutoOpening(value: Boolean) {
            sharedPreferences.edit {
                putBoolean("isAutoOpening", value)
            }
        }

        fun getIsAutoOpening(): Boolean {
            return sharedPreferences.getBoolean("isAutoOpening", true)
        }
    }

    inner class Chats {
        private val sharedPreferences = context.getSharedPreferences("chats", MODE_PRIVATE)

        fun loadChats(): List<Chat> {
            val json = sharedPreferences.getString("saved_chats", "")
            return json.toChatsList()
        }

        fun saveChats(chats: List<Chat>) {
            sharedPreferences.edit {
                val json = gson.toJson(chats)
                putString("saved_chats", json)
            }
        }
    }

    inner class Profile {
        private val sharedPreferences = context.getSharedPreferences("profile", MODE_PRIVATE)

        fun get(): User? {
            return if (sharedPreferences.contains("my_profile")) sharedPreferences.getString(
                "my_profile", null
            ).toUser()
            else null
        }

        fun put(user: User) {
            sharedPreferences.edit(true) {
                putString("my_profile", gson.toJson(user))
            }
        }
    }
}