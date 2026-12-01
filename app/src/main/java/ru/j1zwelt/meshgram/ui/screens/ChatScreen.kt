package ru.j1zwelt.meshgram.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.ui.components.chat.MessageItem
import ru.j1zwelt.meshgram.view.model.MeshViewModel

@Composable
fun ChatScreen(viewModel: MeshViewModel, chat: Chat) {
    val context = LocalContext.current
    val storage = Storage(context)
    val preferencesStorage = storage.preferences
    val profileStorage = storage.profile

    var expanded by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState(
        if (chat.messages.isNotEmpty()) chat.messages.lastIndex else 0
    )
    var textMessage by remember { mutableStateOf("") }

    LaunchedEffect(chat.messages.size) {
        if (chat.messages.isNotEmpty()) listState.animateScrollToItem(0)
    }

    Scaffold(
        topBar = {
            TopAppBar({ Text(chat.user.name ?: "@${chat.user.userName}") }, navigationIcon = {
                IconButton({ viewModel.closeChat() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_to_chats)
                    )
                }
            }, actions = {
                IconButton({
                    expanded = !expanded
                }) {
                    Icon(Icons.Default.MoreVert, stringResource(R.string.more))
                }

                DropdownMenu(expanded, { expanded = false }) {
                    DropdownMenuItem({
                        Text(stringResource(if (chat.isMute) R.string.unmute else R.string.mute))
                    }, {
                        chat.isMute = !chat.isMute
                        expanded = false
                    })

                    DropdownMenuItem({
                        Text(stringResource(if (chat.isPinned) R.string.unpin_chat else R.string.pin_chat))
                    }, {
                        chat.isPinned = !chat.isPinned
                        expanded = false
                    })

                    DropdownMenuItem({ Text(stringResource(R.string.clear_chat_history)) }, {
                        showClearHistoryDialog = true
                        expanded = false
                    })

                    DropdownMenuItem({ Text(stringResource(R.string.delete_chat)) }, {
                        showDeleteChatDialog = true
                        expanded = false
                    })
                }
            })
        }) { innerPadding ->
        Column(
            Modifier
                .padding(top = innerPadding.calculateTopPadding())
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(Modifier.weight(1f)) {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    listState,
                    reverseLayout = true,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    val textSize = preferencesStorage.getTextSize()
                    val cardCorners = preferencesStorage.getCardCorners()
                    val textIndentation = preferencesStorage.getTextIndentation()
                    items(chat.messages.asReversed()) {
                        MessageItem(it, textSize.sp, cardCorners.dp, textIndentation.dp)
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    textMessage,
                    { textMessage = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 3,
                    placeholder = { Text(stringResource(R.string.message)) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                IconButton(
                    {
                        val message =
                            Message(textMessage, true, profileStorage.get(), chat.user.userName)
                        viewModel.sendMessage(message)
                        textMessage = ""
                    },
                    Modifier.background(MaterialTheme.colorScheme.primary, CircleShape),
                    textMessage.isNotEmpty()
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        stringResource(R.string.send),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            icon = { Icon(Icons.Default.ClearAll, stringResource(R.string.clear)) },
            title = { Text(stringResource(R.string.clear_the_chat_history)) },
            text = { Text(stringResource(R.string.all_chat_history_will_be_cleared)) },
            confirmButton = {
                TextButton(
                    {
                        viewModel.clearChatHistory()
                        showClearHistoryDialog = false
                    }) {
                    Text(
                        stringResource(R.string.clear), color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton({ showClearHistoryDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            })
    }

    if (showDeleteChatDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteChatDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, stringResource(R.string.delete)) },
            title = { Text(stringResource(R.string.delete_this_chat)) },
            text = { Text(stringResource(R.string.all_chat_history_will_be_cleared)) },
            confirmButton = {
                TextButton({
                    viewModel.deleteChat()
                    viewModel.closeChat()
                    showDeleteChatDialog = false
                }) {
                    Text(
                        stringResource(R.string.delete), color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton({ showDeleteChatDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            })
    }

    BackHandler {
        viewModel.closeChat()
    }
}