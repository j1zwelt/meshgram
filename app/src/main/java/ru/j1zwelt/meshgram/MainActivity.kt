package ru.j1zwelt.meshgram

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.ui.MeshgramApp
import ru.j1zwelt.meshgram.ui.screens.RegisterScreen
import ru.j1zwelt.meshgram.ui.theme.MeshgramTheme
import ru.j1zwelt.meshgram.view.model.MeshViewModel

class MainActivity : androidx.activity.ComponentActivity() {
    private val viewModel: MeshViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent()
        setContent {
            MeshgramTheme(viewModel.theme, viewModel.language) {
                val profileStorage = Storage(this).profile

                var userInfo by remember { mutableStateOf(profileStorage.get()) }

                if (userInfo != null) MeshgramApp(viewModel)
                else RegisterScreen { userInfo = it }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d("MainActivityUI", "onNewIntent()")
        setIntent(intent)
        handleNotificationIntent()
    }

    private fun handleNotificationIntent() {
        val userName = intent?.getStringExtra("from_user_name")
        if (!userName.isNullOrEmpty()) {
            viewModel.openChat(userName)
            intent.removeExtra("from_user_name")
        }
    }
}