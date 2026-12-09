package ru.j1zwelt.meshgram.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.model.User
import ru.j1zwelt.meshgram.ui.components.common.UserImage


@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val profileStorage = Storage(context).profile

    val profile = profileStorage.get()
    var name by remember { mutableStateOf(profile?.name ?: "") }
    var userName by remember { mutableStateOf(profile?.userName ?: "") }
    var oldName by remember { mutableStateOf(profile?.name ?: "") }
    var oldUserName by remember { mutableStateOf(profile?.userName ?: "") }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 48.dp), Arrangement.Center, Alignment.CenterHorizontally
    ) {
        UserImage(name.ifEmpty { userName }, 96.dp)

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
                oldName = name.trim()
                oldUserName = userName.trim()
            },
            Modifier.fillMaxWidth(),
            (oldName != name || oldUserName != userName) && name.isNotEmpty() && userName.isNotEmpty()
        ) { Text(stringResource(R.string.save_changes)) }
    }
}