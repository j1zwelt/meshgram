package ru.j1zwelt.meshgram.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.data.CryptoUtils
import ru.j1zwelt.meshgram.data.Storage
import ru.j1zwelt.meshgram.model.Chat.Companion.toChatsList
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.model.User
import ru.j1zwelt.meshgram.ui.components.chat.SimpleMessageItem
import ru.j1zwelt.meshgram.ui.components.common.PasswordField
import ru.j1zwelt.meshgram.ui.components.settings.ActionSettingItem
import ru.j1zwelt.meshgram.ui.components.settings.ChoiceSettingItem
import ru.j1zwelt.meshgram.ui.components.settings.SettingsTitle
import ru.j1zwelt.meshgram.ui.components.settings.SliderSettingItem
import ru.j1zwelt.meshgram.ui.components.settings.SwitchSettingItem
import ru.j1zwelt.meshgram.view.model.MeshViewModel
import ru.j1zwelt.meshgram.view.model.MeshViewModel.Companion.restartMeshService
import ru.j1zwelt.meshgram.view.model.MeshViewModel.Companion.stopMeshService

@Composable
fun SettingsScreen(viewModel: MeshViewModel) {
    val context = LocalContext.current
    val preferencesStorage = Storage(context).preferences

    var textSize by remember { mutableFloatStateOf(preferencesStorage.getTextSize()) }
    var cardCorners by remember { mutableFloatStateOf(preferencesStorage.getCardCorners()) }
    var textIndentation by remember { mutableFloatStateOf(preferencesStorage.getTextIndentation()) }
    var isAutoOpening by remember { mutableStateOf(preferencesStorage.getIsAutoOpening()) }

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatsDialog by remember { mutableStateOf(false) }

    var isPasswordError by remember { mutableStateOf(false) }
    var showEncryptPasswordDialog by remember { mutableStateOf(false) }

    val previewMessages = listOf(
        Message(
            stringResource(R.string.ble_is_a_great_thing), null, false, User("Sam", "@sam_boy")
        ), Message(stringResource(R.string.yeah_i_agree), null, true, User("Artur", "@j1zwelt"))
    )

    var password by remember { mutableStateOf("") }
    val exportLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            uri?.let {
                val jsonChats = Gson().toJson(viewModel.chats.toList())
                val encryptedData = CryptoUtils.encryptJson(jsonChats, password)
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    outputStream.write(encryptedData)
                    password = ""
                }
            }
        }

    var selectedImportUri by remember { mutableStateOf<Uri?>(null) }
    val importLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                selectedImportUri = it
            }
        }

    Scaffold(
        topBar = {
            TopAppBar({ Text(stringResource(R.string.settings)) })
        }) { innerPadding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { SettingsTitle(stringResource(R.string.chats)) }
            item {
                SliderSettingItem(
                    stringResource(R.string.message_text_size),
                    Icons.Default.FormatSize,
                    textSize,
                    14f..30f,
                    { textSize = it },
                    {
                        preferencesStorage.putTextSize(textSize)
                    })

                SliderSettingItem(
                    stringResource(R.string.message_text_padding),
                    Icons.Default.CropFree,
                    textIndentation,
                    4f..16f,
                    { textIndentation = it },
                    {
                        preferencesStorage.putTextIndentation(textIndentation)
                    })
            }

            items(previewMessages) {
                SimpleMessageItem(it, textSize.sp, cardCorners.dp, textIndentation.dp)
            }

            item {
                SliderSettingItem(
                    stringResource(R.string.message_card_corners),
                    Icons.Default.RoundedCorner,
                    cardCorners,
                    0f..36f,
                    { cardCorners = it },
                    {
                        preferencesStorage.putCardCorners(cardCorners)
                    })

                SwitchSettingItem(
                    stringResource(R.string.open_chat_after_creation),
                    Icons.AutoMirrored.Filled.OpenInNew,
                    isAutoOpening
                ) {
                    isAutoOpening = it
                    preferencesStorage.putIsAutoOpening(isAutoOpening)
                }
            }

            item { SettingsTitle(stringResource(R.string.data)) }
            item {
                ActionSettingItem(
                    stringResource(R.string.clear_entire_chat_history),
                    stringResource(R.string.delete_messages_from_all_chats),
                    Icons.Default.ClearAll,
                    viewModel.chats.isNotEmpty()
                ) { showClearHistoryDialog = true }

                ActionSettingItem(
                    stringResource(R.string.delete_all_chats),
                    stringResource(R.string.delete_all_messages_and_chats_on_the_device),
                    Icons.Default.DeleteSweep,
                    viewModel.chats.isNotEmpty()
                ) { showDeleteChatsDialog = true }

                ActionSettingItem(
                    stringResource(R.string.export),
                    stringResource(R.string.save_your_chat_to_transfer_them),
                    Icons.Default.Save,
                    viewModel.chats.isNotEmpty()
                ) { showEncryptPasswordDialog = true }

                ActionSettingItem(
                    stringResource(R.string.import_str),
                    stringResource(R.string.upload_chats_using_an_import_file),
                    Icons.Default.FileOpen
                ) { importLauncher.launch(arrayOf("application/json")) }
            }

            item { SettingsTitle(stringResource(R.string.mesh_network)) }
            item {
                ActionSettingItem(
                    stringResource(R.string.stop),
                    stringResource(R.string.stop_receiving_and_sending_messages),
                    Icons.Default.Stop
                ) { context.stopMeshService() }

                ActionSettingItem(
                    stringResource(R.string.restart),
                    stringResource(R.string.reboot_mesh_service),
                    Icons.Default.RestartAlt
                ) { context.restartMeshService() }
            }

            item { SettingsTitle(stringResource(R.string.appearance)) }
            item {
                val languages = listOf(
                    stringResource(R.string.system), "English", "Русский"
                )
                val themes = listOf(
                    stringResource(R.string.system),
                    stringResource(R.string.light),
                    stringResource(R.string.dark)
                )

                ChoiceSettingItem(
                    stringResource(R.string.language),
                    Icons.Default.Language,
                    languages[viewModel.language],
                    languages
                ) {
                    viewModel.language = it
                    preferencesStorage.putLanguage(it)
                }

                ChoiceSettingItem(
                    stringResource(R.string.theme),
                    Icons.Default.ColorLens,
                    themes[viewModel.theme],
                    themes
                ) {
                    viewModel.theme = it
                    preferencesStorage.putTheme(it)
                }
            }

            item { SettingsTitle(stringResource(R.string.about)) }
            item {
                val uriHandler = LocalUriHandler.current
                val githubUrl = "https://github.com/j1zwelt/meshgram"

                val context = LocalContext.current
                val versionName = remember {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                }

                ActionSettingItem(
                    "GitHub", githubUrl, ImageVector.vectorResource(R.drawable.ic_github)
                ) { uriHandler.openUri(githubUrl) }

                ActionSettingItem(
                    stringResource(R.string.app_name), versionName.toString(), Icons.Default.Android
                ) { }
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            { showClearHistoryDialog = false },
            icon = { Icon(Icons.Default.ClearAll, stringResource(R.string.clear)) },
            title = { Text(stringResource(R.string.clear_entire_chat_history)) },
            text = { Text(stringResource(R.string.delete_messages_from_all_chats)) },
            confirmButton = {
                TextButton(
                    {
                        viewModel.chats.forEach { it.messages.clear() }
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

    if (showDeleteChatsDialog) {
        AlertDialog(
            { showDeleteChatsDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, stringResource(R.string.delete)) },
            title = { Text(stringResource(R.string.delete_all_chats)) },
            text = { Text(stringResource(R.string.delete_all_messages_and_chats_on_the_device)) },
            confirmButton = {
                TextButton({
                    viewModel.chats.clear()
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

    val errorStr1 = stringResource(R.string.password_too_short)
    if (showEncryptPasswordDialog) {
        AlertDialog(
            {
            showEncryptPasswordDialog = false
            isPasswordError = false
            password = ""
        },
            icon = { Icon(Icons.Default.Save, stringResource(R.string.password)) },
            title = { Text(stringResource(R.string.export)) },
            text = {
                Column {
                    PasswordField(password, isPasswordError) {
                        password = it
                        isPasswordError = false
                    }

                    Text(
                        "${password.length}/6",
                        Modifier.padding(8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (password.length < 6) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton({
                    val formattedPassword = password.trim()
                    if (formattedPassword.isNotBlank()) {
                        if (formattedPassword.length >= 6) {
                            exportLauncher.launch("meshgram_chats.${System.currentTimeMillis()}.json")
                            showEncryptPasswordDialog = false
                            isPasswordError = false
                        } else {
                            isPasswordError = true
                            Toast.makeText(context, errorStr1, Toast.LENGTH_LONG).show()
                        }
                    }
                }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = {
                TextButton({
                    showEncryptPasswordDialog = false
                    isPasswordError = false
                    password = ""
                }) { Text(stringResource(R.string.cancel)) }
            })
    }

    val errorStr2 = stringResource(R.string.try_a_different_file)
    selectedImportUri?.let {
        AlertDialog(
            {
            selectedImportUri = null
            isPasswordError = false
            password = ""
        },
            icon = { Icon(Icons.Default.FileOpen, stringResource(R.string.password)) },
            title = { Text(stringResource(R.string.import_str)) },
            text = {
                PasswordField(password, isPasswordError) {
                    password = it
                    isPasswordError = false
                }
            },
            confirmButton = {
                TextButton({
                    if (password.trim().isNotBlank()) {
                        try {
                            val fileBytes =
                                context.contentResolver.openInputStream(selectedImportUri!!)
                                    ?.use { it.readBytes() }

                            if (fileBytes != null) {
                                val jsonString = CryptoUtils.decryptJson(fileBytes, password)
                                viewModel.chats.clear()
                                viewModel.chats.addAll(jsonString.toChatsList())
                            }

                            selectedImportUri = null
                            isPasswordError = false
                            password = ""
                        } catch (e: Exception) {
                            e.printStackTrace()
                            isPasswordError = true
                            Toast.makeText(context, errorStr2, Toast.LENGTH_LONG).show()
                        }
                    }
                }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = {
                TextButton({
                    selectedImportUri = null
                    isPasswordError = false
                    password = ""
                }) { Text(stringResource(R.string.cancel)) }
            })
    }
}