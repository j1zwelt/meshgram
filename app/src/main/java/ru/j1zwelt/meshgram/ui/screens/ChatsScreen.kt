package ru.j1zwelt.meshgram.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.ui.components.chats.AddChatDialog
import ru.j1zwelt.meshgram.ui.components.chats.ChatItem
import ru.j1zwelt.meshgram.view.model.MeshViewModel

@Composable
fun ChatsScreen(viewModel: MeshViewModel, snackbarState: SnackbarHostState) {
    val focusManager = LocalFocusManager.current
    var showAddChatDialog by remember { mutableStateOf(false) }

    var expanded by remember { mutableStateOf(false) }
    var showDeleteChatsDialog by remember { mutableStateOf(false) }
    var showMuteChatsDialog by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf("") }
    val filteredChats by remember { derivedStateOf { filteringChats(query, viewModel.chats) } }

    Scaffold(snackbarHost = { SnackbarHost(snackbarState) }, topBar = {
        Crossfade(viewModel.selectedChats.isNotEmpty()) { isSelectable ->
            if (!isSelectable) TopAppBar({ Text(stringResource(R.string.app_name)) })
            else {
                TopAppBar({
                    Text(viewModel.selectedChats.size.toString())
                }, navigationIcon = {
                    IconButton({ viewModel.selectedChats.clear() }) {
                        Icon(
                            Icons.Default.Close, stringResource(R.string.cancel)
                        )
                    }
                }, actions = {
                    val chatsIsMute = viewModel.selectedChats.any { it.isMute }
                    val chatsIsPinned = viewModel.selectedChats.any { it.isPinned }

                    IconButton({
                        if (!chatsIsMute) showMuteChatsDialog = true
                        else {
                            viewModel.selectedChats.forEach { it.isMute = false }
                            viewModel.selectedChats.clear()
                        }
                    }) {
                        Icon(
                            if (!chatsIsMute) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            stringResource(R.string.mute)
                        )
                    }

                    IconButton({ showDeleteChatsDialog = true }) {
                        Icon(Icons.Default.Delete, stringResource(R.string.delete))
                    }

                    IconButton({ expanded = !expanded }) {
                        Icon(Icons.Default.MoreVert, stringResource(R.string.more))
                    }

                    DropdownMenu(expanded, { expanded = false }) {
                        DropdownMenuItem({
                            Text(stringResource(if (!chatsIsPinned) R.string.pin else R.string.unpin))
                        }, {
                            viewModel.selectedChats.forEach { it.isPinned = !chatsIsPinned }
                            viewModel.selectedChats.clear()
                            expanded = false
                        })
                    }
                })
            }
        }
    }, floatingActionButton = {
        FloatingActionButton({
            showAddChatDialog = true
        }) {
            Icon(Icons.Default.Add, stringResource(R.string.add))
        }
    }) { innerPadding ->
        LazyColumn(Modifier.padding(innerPadding)) {
            item {
                OutlinedTextField(
                    query,
                    { query = it },
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    placeholder = { Text(stringResource(R.string.search_chats)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search, stringResource(R.string.search_chats)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    Icons.Default.Close, stringResource(R.string.clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape
                )
            }

            items(filteredChats) {
                ChatItem(it, viewModel.selectedChats, Modifier.animateItem()) {
                    focusManager.clearFocus()
                    viewModel.openChat(it.user.userName)
                    query = ""
                }
            }

            item {
                Text(
                    stringResource(R.string.tap_the_add_button_to_start_a_new_chat),
                    Modifier
                        .padding(16.dp)
                        .animateItem(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (showMuteChatsDialog) {
        AlertDialog(
            { showMuteChatsDialog = false },
            icon = { Icon(Icons.AutoMirrored.Filled.VolumeOff, stringResource(R.string.mute)) },
            title = { Text(stringResource(R.string.mute_selected_chats)) },
            text = { Text(stringResource(R.string.you_will_not_receive_notifications_from_the_selected_chats)) },
            confirmButton = {
                TextButton({
                    viewModel.selectedChats.forEach { it.isMute = true }
                    viewModel.selectedChats.clear()
                    showMuteChatsDialog = false
                }) {
                    Text(stringResource(R.string.mute))
                }
            },
            dismissButton = {
                TextButton({ showMuteChatsDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            })
    }

    if (showDeleteChatsDialog) {
        AlertDialog(
            { showDeleteChatsDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, stringResource(R.string.delete)) },
            title = { Text(stringResource(R.string.delete_selected_chats)) },
            text = { Text(stringResource(R.string.the_selected_chats_will_be_permanently_deleted)) },
            confirmButton = {
                TextButton({
                    viewModel.chats.removeAll(viewModel.selectedChats)
                    viewModel.selectedChats.clear()
                    showDeleteChatsDialog = false
                }) {
                    Text(
                        stringResource(R.string.delete), color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton({ showDeleteChatsDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            })
    }

    if (showAddChatDialog) AddChatDialog(viewModel.chats, {
        showAddChatDialog = false
    }, {
        focusManager.clearFocus()
        viewModel.openChat(it.user.userName)
        query = ""
    })

    if (viewModel.selectedChats.isNotEmpty()) BackHandler { viewModel.selectedChats.clear() }
}

fun filteringChats(query: String, chats: List<Chat>): List<Chat> {
    val filtered = if (query.isBlank()) chats
    else {
        chats.filter { item ->
            item.user.userName.contains(query, true) || item.user.name?.contains(
                query, true
            ) == true || item.messages.any { it.text.contains(query, true) }
        }
    }

    return filtered.sortedWith(compareByDescending<Chat> { it.isPinned }.thenByDescending { chat ->
        chat.messages.maxOfOrNull { it.time } ?: 0L
    })
}