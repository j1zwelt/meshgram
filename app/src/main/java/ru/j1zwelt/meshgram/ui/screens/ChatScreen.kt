package ru.j1zwelt.meshgram.ui.screens

import android.content.ClipData
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.ui.components.chat.MessageItem
import ru.j1zwelt.meshgram.view.model.MeshViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ChatScreen(viewModel: MeshViewModel, chat: Chat) {
    val context = LocalContext.current
    val storage = Storage(context)
    val preferencesStorage = storage.preferences
    val profileStorage = storage.profile

    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    var selectExpanded by remember { mutableStateOf(false) }
    var searchExpanded by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatDialog by remember { mutableStateOf(false) }
    var messageToDelete by remember { mutableStateOf<Message?>(null) }
    var showDeleteMessagesDialog by remember { mutableStateOf(false) }

    var replyToMessage by remember { mutableStateOf<Message?>(null) }
    val textFocusRequester = remember { FocusRequester() }

    var query by remember { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }
    val displayedMessages = remember(chat.messages.size, searchExpanded, query) {
        if (searchExpanded && query.isNotBlank()) chat.messages.filter {
            it.text.contains(query, true)
        }
        else chat.messages
    }

    LaunchedEffect(searchExpanded) {
        if (searchExpanded) searchFocusRequester.requestFocus()
    }

    val listState = rememberLazyListState(
        if (chat.messages.isNotEmpty()) chat.messages.lastIndex else 0
    )
    var textMessage by remember { mutableStateOf("") }

    LaunchedEffect(chat.messages.size) {
        if (chat.messages.isNotEmpty()) listState.animateScrollToItem(0)
    }

    Scaffold(topBar = {
        Crossfade(
            when {
                viewModel.selectedMessages.isNotEmpty() -> TopBarMode.Selection
                searchExpanded -> TopBarMode.Search
                else -> TopBarMode.Default
            }
        ) { topBarMode ->
            when (topBarMode) {
                TopBarMode.Selection -> TopAppBar(
                    { Text(viewModel.selectedMessages.size.toString()) },
                    navigationIcon = {
                        IconButton({ viewModel.selectedMessages.clear() }) {
                            Icon(Icons.Default.Close, stringResource(R.string.cancel))
                        }
                    },
                    actions = {
                        IconButton({
                            val copyText = viewModel.selectedMessages.joinToString("\n") { it.text }
                            val clipEntry = ClipEntry(ClipData.newPlainText("Messages", copyText))
                            scope.launch { clipboard.setClipEntry(clipEntry) }
                            viewModel.selectedMessages.clear()
                        }) { Icon(Icons.Default.ContentCopy, stringResource(R.string.copy)) }

                        IconButton({
                            val shareText =
                                viewModel.selectedMessages.joinToString("\n") { it.text }
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            val shareIntent = Intent.createChooser(sendIntent, null)
                            context.startActivity(shareIntent)
                            viewModel.selectedMessages.clear()
                        }) { Icon(Icons.Default.Share, stringResource(R.string.share)) }

                        IconButton({ showDeleteMessagesDialog = true }) {
                            Icon(Icons.Default.Delete, stringResource(R.string.delete))
                        }
                    })

                TopBarMode.Search -> TopAppBar({
                    TextField(
                        query,
                        { query = it },
                        Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester),
                        placeholder = { Text(stringResource(R.string.search_messages)) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                }, navigationIcon = {
                    IconButton({
                        searchExpanded = false
                        query = ""
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cancel)
                        )
                    }
                })


                TopBarMode.Default -> TopAppBar({
                    Text(
                        chat.user.name ?: "@${chat.user.userName}"
                    )
                }, navigationIcon = {
                    IconButton({ viewModel.closeChat() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.back_to_chats)
                        )
                    }
                }, actions = {
                    if (viewModel.chats.isNotEmpty()) {
                        IconButton({ searchExpanded = true }) {
                            Icon(
                                Icons.Default.Search, stringResource(R.string.search_messages)
                            )
                        }
                    }

                    IconButton({ selectExpanded = !selectExpanded }) {
                        Icon(Icons.Default.MoreVert, stringResource(R.string.more))
                    }

                    DropdownMenu(selectExpanded, { selectExpanded = false }) {
                        DropdownMenuItem({
                            Text(stringResource(if (chat.isMute) R.string.unmute else R.string.mute))
                        }, {
                            chat.isMute = !chat.isMute
                            selectExpanded = false
                        })

                        DropdownMenuItem({
                            Text(stringResource(if (chat.isPinned) R.string.unpin_chat else R.string.pin_chat))
                        }, {
                            chat.isPinned = !chat.isPinned
                            selectExpanded = false
                        })

                        DropdownMenuItem({ Text(stringResource(R.string.clear_chat_history)) }, {
                            showClearHistoryDialog = true
                            selectExpanded = false
                        })

                        DropdownMenuItem({ Text(stringResource(R.string.delete_chat)) }, {
                            showDeleteChatDialog = true
                            selectExpanded = false
                        })
                    }
                })
            }
        }
    }) { innerPadding ->
        Column(
            Modifier
                .padding(top = innerPadding.calculateTopPadding())
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(Modifier.weight(1f)) {
                var highlighted by remember { mutableStateOf<Message?>(null) }

                LazyColumn(
                    Modifier.fillMaxSize(),
                    listState,
                    reverseLayout = true,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    val textSize = preferencesStorage.getTextSize()
                    val cardCorners = preferencesStorage.getCardCorners()
                    val textIndentation = preferencesStorage.getTextIndentation()
                    val messages = displayedMessages.asReversed()
                    items(messages) {
                        val bgColor by animateColorAsState(
                            if (it == highlighted) MaterialTheme.colorScheme.primary.copy(0.2f)
                            else Color.Transparent,
                            tween(250),
                        )

                        Box(Modifier.background(bgColor)) {
                            MessageItem(
                                it,
                                viewModel.selectedMessages,
                                textSize.sp,
                                cardCorners.dp,
                                textIndentation.dp,
                                { messageToDelete = it },
                                { replyToMessage = it },
                                {
                                    val index = messages.indexOf(it.replyTo)
                                    if (index != -1) scope.launch {
                                        scope.launch {
                                            listState.animateScrollToItem(index)
                                            highlighted = it.replyTo
                                            delay(1500.milliseconds)
                                            highlighted = null
                                        }
                                    }
                                })
                        }
                    }
                }
            }

            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 8.dp),
                RoundedCornerShape(OutlinedTextFieldDefaults.MinHeight / 2)
            ) {
                Column {
                    replyToMessage?.let {
                        textFocusRequester.requestFocus()
                        Row(
                            Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton({}) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Reply,
                                    stringResource(R.string.reply),
                                    Modifier.size(OutlinedTextFieldDefaults.MinHeight / 2)
                                )
                            }

                            Column(Modifier.weight(1f)) {
                                Text(
                                    stringResource(
                                        R.string.reply_to_on,
                                        chat.user.name ?: "@${chat.user.userName}"
                                    )
                                )
                                Text(
                                    it.text,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                                )
                            }

                            IconButton({ replyToMessage = null }) {
                                Icon(Icons.Default.Close, stringResource(R.string.cancel))
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            textMessage,
                            { textMessage = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 20.sp,
                                platformStyle = PlatformTextStyle(false)
                            ),
                            maxLines = 3,
                            placeholder = { Text(stringResource(R.string.message)) },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(textFocusRequester)
                                .padding(end = 8.dp)
                        )

                        IconButton(
                            {
                                val message = Message(
                                    textMessage,
                                    replyToMessage,
                                    true,
                                    profileStorage.get(),
                                    chat.user.userName
                                )
                                viewModel.sendMessage(message)
                                replyToMessage = null
                                textMessage = ""
                            },
                            Modifier
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .size(
                                    OutlinedTextFieldDefaults.MinHeight
                                ),
                            textMessage.trim().isNotBlank()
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
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            { showClearHistoryDialog = false },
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
            { showDeleteChatDialog = false },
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

    messageToDelete?.let { message ->
        AlertDialog(
            { messageToDelete = null },
            icon = { Icon(Icons.Default.DeleteForever, stringResource(R.string.delete)) },
            title = { Text(stringResource(R.string.delete_the_selected_message)) },
            text = { Text(stringResource(R.string.are_you_sure_you_want_to_delete_this_message)) },
            confirmButton = {
                TextButton({
                    chat.messages.remove(message)
                    messageToDelete = null
                }) {
                    Text(
                        stringResource(R.string.delete), color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton({ messageToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            })
    }

    if (showDeleteMessagesDialog) {
        AlertDialog(
            { showDeleteMessagesDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, stringResource(R.string.delete)) },
            title = { Text(stringResource(R.string.delete_selected_messages)) },
            text = { Text(stringResource(R.string.the_selected_messages_will_be_permanently_deleted)) },
            confirmButton = {
                TextButton({
                    chat.messages.removeAll(viewModel.selectedMessages)
                    viewModel.selectedMessages.clear()
                    showDeleteMessagesDialog = false
                }) {
                    Text(
                        stringResource(R.string.delete), color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton({ showDeleteMessagesDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            })
    }

    BackHandler {
        when {
            viewModel.selectedMessages.isNotEmpty() -> {
                viewModel.selectedMessages.clear()
            }

            searchExpanded -> {
                searchExpanded = false
                query = ""
            }

            else -> {
                viewModel.closeChat()
            }
        }
    }
}

private enum class TopBarMode {
    Default, Selection, Search
}