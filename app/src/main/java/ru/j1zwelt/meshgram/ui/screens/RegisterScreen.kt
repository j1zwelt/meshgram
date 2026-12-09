package ru.j1zwelt.meshgram.ui.screens

import android.widget.ImageView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.model.User

@Composable
fun RegisterScreen(onSaveProfile: (json: User) -> Unit) {
    val context = LocalContext.current
    val profileStorage = Storage(context).profile

    var name by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }

    Scaffold { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 48.dp), Arrangement.Center, Alignment.CenterHorizontally
        ) {
            AndroidView(
                { context ->
                    ImageView(context).apply {
                        setImageResource(R.mipmap.ic_launcher_round)
                    }
                }, Modifier.size(147.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                stringResource(R.string.enter_your_details_to_start_chatting),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                name,
                { name = it },
                Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                userName,
                { userName = it },
                Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.username)) },
                leadingIcon = {
                    Text(
                        "@",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            Button(
                {
                    val user = User(name.trim(), userName.replace("@", "").trim())
                    profileStorage.put(user)
                    onSaveProfile(user)
                }, Modifier.fillMaxWidth(), userName.isNotEmpty()
            ) { Text(stringResource(R.string.save_changes)) }
        }
    }
}