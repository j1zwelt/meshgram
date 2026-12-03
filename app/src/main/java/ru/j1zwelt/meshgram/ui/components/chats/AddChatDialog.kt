package ru.j1zwelt.meshgram.ui.components.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddChatDialog(
    chats: SnapshotStateList<Chat>,
    onDismiss: () -> Unit,
    onOpenChat: (chat: Chat) -> Unit
) {
    val context = LocalContext.current
    val storage = Storage(context)
    val preferencesStorage = storage.preferences
    val profileStorage = storage.profile

    var userName by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(32.dp, 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.create_new_chat),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                userName,
                onValueChange = { userName = it },
                isError = isError,
                label = { Text(stringResource(R.string.username)) },
                leadingIcon = {
                    Text(
                        "@",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                {
                    val userName = userName.replace("@", "").trim()
                    val isAlreadyExists = chats.any { existingChat ->
                        existingChat.user.userName.equals(userName, ignoreCase = true)
                    }
                    if (!isAlreadyExists && userName != profileStorage.get()?.userName) {
                        val chat = Chat(User(null, userName))
                        chats.add(chat)
                        onDismiss()
                        if (preferencesStorage.getIsAutoOpening()) onOpenChat(chat)
                    } else isError = true
                }, Modifier.fillMaxWidth(), enabled = userName.isNotEmpty()
            ) {
                Text(stringResource(R.string.create))
            }
        }
    }
}