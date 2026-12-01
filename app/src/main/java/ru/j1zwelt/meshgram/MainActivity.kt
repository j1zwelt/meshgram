package ru.j1zwelt.meshgram

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.ImageView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.google.gson.Gson
import kotlinx.coroutines.launch
import ru.j1zwelt.meshgram.mesh.MeshService
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.model.Message.Companion.toFormattedTime
import ru.j1zwelt.meshgram.model.User
import ru.j1zwelt.meshgram.model.User.Companion.toUser
import ru.j1zwelt.meshgram.ui.theme.MeshgramTheme
import ru.j1zwelt.meshgram.view.model.MeshViewModel
import kotlin.math.roundToInt

class MainActivity : androidx.activity.ComponentActivity() {
    private val viewModel: MeshViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeshgramTheme(viewModel.darkTheme ?: isSystemInDarkTheme(), viewModel.language) {
                handleNotificationIntent()

                sharedPreferences = remember {
                    getSharedPreferences("my_prefs", MODE_PRIVATE)
                }

                var userInfo by remember {
                    mutableStateOf(
                        sharedPreferences.getString(
                            "my_profile", null
                        )
                    )
                }

                if (userInfo != null) MeshgramApp(viewModel, sharedPreferences)
                else Register(sharedPreferences) { userInfo = it }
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

@Composable
fun MeshgramApp(
    viewModel: MeshViewModel, sharedPreferences: SharedPreferences
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.CHATS) }
    val context = LocalContext.current

    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val message = stringResource(R.string.please_provide_permissions)
    val actionLabel = stringResource(R.string.go_to)

    val permissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        )
        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(
                context, it
            ) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) context.startMeshService()
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) context.startMeshService()
        else {
            scope.launch {
                val snackbar = snackbarState.showSnackbar(message, actionLabel)
                if (snackbar == SnackbarResult.ActionPerformed) {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    settingsLauncher.launch(intent)
                }
            }
        }
    }

    LaunchedEffect(Unit) { permissionsLauncher.launch(permissions) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon, stringResource(it.labelRes)
                        )
                    },
                    label = { Text(stringResource(it.labelRes)) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it })
            }
        }) {
        when (currentDestination) {
            AppDestinations.CHATS -> {
                Chats(viewModel, sharedPreferences, snackbarState)
            }

            AppDestinations.SETTINGS -> {
                Settings(viewModel, sharedPreferences)
            }

            AppDestinations.PROFILE -> {
                Profile(sharedPreferences)
            }
        }
    }

    AnimatedContent(
        viewModel.currentChat,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it }).togetherWith(
                    fadeOut(
                        tween(100)
                    )
                )
            } else {
                fadeIn(tween(100)).togetherWith(
                    fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { it })
            }.using(SizeTransform(false) { _, _ -> SnapSpec() })
        },
    ) {
        if (it != null) {
            Chat(viewModel, sharedPreferences, it)
        }
    }
}

enum class AppDestinations(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    CHATS(R.string.chats, Icons.AutoMirrored.Filled.Chat), SETTINGS(
        R.string.settings, Icons.Default.Settings
    ),
    PROFILE(R.string.profile, Icons.Default.Person)
}

private fun Context.startMeshService() {
    val intent = Intent(this, MeshService::class.java)
    ContextCompat.startForegroundService(this, intent)
}

@Composable
fun Chats(
    viewModel: MeshViewModel,
    sharedPreferences: SharedPreferences,
    snackbarState: SnackbarHostState
) {
    val focusManager = LocalFocusManager.current
    var showAddChatDialog by remember { mutableStateOf(false) }

    var expanded by remember { mutableStateOf(false) }
    var showDeleteChatsDialog by remember { mutableStateOf(false) }
    var showMuteChatsDialog by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf("") }
    val filteredChats by remember {
        derivedStateOf {
            filteringChats(query, viewModel.chats)
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarState) }, topBar = {
        if (viewModel.selectedChats.isEmpty()) {
            TopAppBar({ Text(stringResource(R.string.app_name)) })
        } else {
            TopAppBar({}, navigationIcon = {
                IconButton({
                    viewModel.selectedChats.clear()
                }) {
                    Icon(Icons.Default.Close, stringResource(R.string.cancel))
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
                        stringResource(R.string.mute_on)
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
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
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
            onDismissRequest = { showMuteChatsDialog = false },
            icon = { Icon(Icons.AutoMirrored.Filled.VolumeOff, stringResource(R.string.mute_on)) },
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
            onDismissRequest = { showDeleteChatsDialog = false },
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

    if (showAddChatDialog) AddChat(viewModel.chats, sharedPreferences, {
        showAddChatDialog = false
    }, {
        focusManager.clearFocus()
        viewModel.openChat(it.user.userName)
        query = ""
    })
}

@Composable
fun ChatItem(
    chat: Chat, selectedChats: SnapshotStateList<Chat>, modifier: Modifier, onChatClick: () -> Unit
) {
    val isSelected = chat in selectedChats

    Row(
        modifier
            .fillMaxWidth()
            .background(if (isSelected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
            .combinedClickable(onClick = {
                if (selectedChats.isNotEmpty()) {
                    if (!isSelected) selectedChats.add(chat)
                    else selectedChats.remove(chat)
                } else onChatClick()
            }, onLongClick = {
                if (!isSelected) selectedChats.add(chat)
            })
            .padding(16.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .clickable(onClick = {
                    if (!isSelected) selectedChats.add(chat)
                    else selectedChats.remove(chat)
                }), Alignment.Center
        ) {
            if (!isSelected) UserImage(chat.user.name ?: chat.user.userName ?: "", 48.dp)
            else Icon(Icons.Default.Check, stringResource(R.string.selected))
        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Row(
                Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        chat.user.name ?: "@${chat.user.userName}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (chat.isMute) Icon(
                        Icons.AutoMirrored.Filled.VolumeOff,
                        stringResource(R.string.mute_on),
                        Modifier.size(16.dp)
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(if (chat.isPinned) Color.Unspecified else Color.Transparent)
                ) {
                    Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (chat.isPinned) Icon(
                            Icons.Default.PushPin,
                            stringResource(R.string.pin_chat),
                            Modifier.size(14.dp)
                        )

                        Text(
                            chat.messages.lastOrNull()?.time?.toFormattedTime() ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                chat.messages.lastOrNull()?.text ?: stringResource(R.string.no_messages),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddChat(
    chats: SnapshotStateList<Chat>,
    sharedPreferences: SharedPreferences,
    onDismiss: () -> Unit,
    onOpenChat: (chat: Chat) -> Unit
) {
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
                    val autoOpening = sharedPreferences.getBoolean("autoOpening", true)
                    val userName = userName.replace("@", "").trim()
                    val isAlreadyExists = chats.any { existingChat ->
                        existingChat.user.userName.equals(userName, ignoreCase = true)
                    }
                    if (!isAlreadyExists) {
                        val chat = Chat(User(null, userName))
                        chats.add(chat)
                        onDismiss()
                        if (autoOpening) onOpenChat(chat)
                    } else isError = true
                }, Modifier.fillMaxWidth(), enabled = userName.isNotEmpty()
            ) {
                Text(stringResource(R.string.create))
            }
        }
    }
}

@Composable
fun Settings(viewModel: MeshViewModel, sharedPreferences: SharedPreferences) {
    val textSize = sharedPreferences.getFloat("messageTextSize", 16f)
    val cardCorners = sharedPreferences.getFloat("messageCardCorners", 16f)
    val textIndentation = sharedPreferences.getFloat("messageTextIndentation", 16f)
    val autoOpening = sharedPreferences.getBoolean("autoOpening", true)

    var messageTextSize by remember { mutableFloatStateOf(textSize) }
    var messageCardCorners by remember { mutableFloatStateOf(cardCorners) }
    var messageTextIndentation by remember { mutableFloatStateOf(textIndentation) }
    var isAutoOpening by remember { mutableStateOf(autoOpening) }

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatsDialog by remember { mutableStateOf(false) }

    val previewMessages = listOf(
        Message(stringResource(R.string.ble_is_a_great_thing), false, User("Sam", "@sam_boy")),
        Message(stringResource(R.string.yeah_i_agree), true, User("Artur", "@j1zwelt"))
    )

    Scaffold(
        topBar = {
            TopAppBar({ Text(stringResource(R.string.settings)) })
        }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { SettingsTitle(stringResource(R.string.chats)) }

            item {
                SliderSettingItem(
                    stringResource(R.string.message_text_size),
                    Icons.Default.FormatSize,
                    messageTextSize,
                    14f..30f,
                    { messageTextSize = it },
                    {
                        sharedPreferences.edit {
                            putFloat("messageTextSize", messageTextSize)
                        }
                    })

                SliderSettingItem(
                    stringResource(R.string.message_text_padding),
                    Icons.Default.CropFree,
                    messageTextIndentation,
                    4f..16f,
                    { messageTextIndentation = it },
                    {
                        sharedPreferences.edit {
                            putFloat("messageTextIndentation", messageTextIndentation)
                        }
                    })
            }

            items(previewMessages) {
                MessageItem(
                    it, messageTextSize.sp, messageCardCorners.dp, messageTextIndentation.dp
                )
            }

            item {
                SliderSettingItem(
                    stringResource(R.string.message_card_corners),
                    Icons.Default.RoundedCorner,
                    messageCardCorners,
                    0f..36f,
                    { messageCardCorners = it },
                    {
                        sharedPreferences.edit {
                            putFloat("messageCardCorners", messageCardCorners)
                        }
                    })

                SwitchSettingItem(
                    stringResource(R.string.open_chat_after_creation),
                    Icons.AutoMirrored.Filled.OpenInNew,
                    isAutoOpening
                ) {
                    isAutoOpening = it
                    sharedPreferences.edit {
                        putBoolean("autoOpening", it)
                    }
                }
            }

            item { SettingsTitle(stringResource(R.string.data)) }

            item {
                ActionSettingItem(
                    stringResource(R.string.clear_entire_chat_history),
                    stringResource(R.string.delete_messages_from_all_chats),
                    Icons.Default.ClearAll
                ) { showClearHistoryDialog = true }

                ActionSettingItem(
                    stringResource(R.string.delete_all_chats),
                    stringResource(R.string.delete_all_messages_and_chats_on_the_device),
                    Icons.Default.DeleteSweep
                ) { showDeleteChatsDialog = true }
            }

            item { SettingsTitle(stringResource(R.string.appearance)) }

            item {
                val systemStr = stringResource(R.string.system)
                val languages = listOf(
                    stringResource(R.string.system), "English", "Русский"
                )
                val themes = listOf(
                    systemStr, stringResource(R.string.light), stringResource(R.string.dark)
                )

                ChoiceSettingItem(
                    stringResource(R.string.language),
                    Icons.Default.Language,
                    when (viewModel.language) {
                        null -> systemStr
                        "en" -> "English"
                        "ru" -> "Русский"
                        else -> systemStr
                    },
                    languages
                ) {
                    when (it) {
                        systemStr -> viewModel.language = null
                        "English" -> viewModel.language = "en"
                        "Русский" -> viewModel.language = "ru"
                    }
                }

                ChoiceSettingItem(
                    stringResource(R.string.theme),
                    Icons.Default.ColorLens,
                    when (viewModel.darkTheme) {
                        true -> themes[2]
                        false -> themes[1]
                        null -> themes[0]
                    },
                    themes
                ) {
                    when (it) {
                        themes[2] -> viewModel.darkTheme = true
                        themes[1] -> viewModel.darkTheme = false
                        themes[0] -> viewModel.darkTheme = null
                    }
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
                    "GitHub", githubUrl, Icons.Default.TouchApp
                ) { uriHandler.openUri(githubUrl) }

                ActionSettingItem(
                    stringResource(R.string.app_name), versionName.toString(), Icons.Default.Android
                ) { }
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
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
            onDismissRequest = { showDeleteChatsDialog = false },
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
}

@Composable
fun SettingsTitle(title: String) {
    Text(
        title,
        Modifier.padding(16.dp, 8.dp),
        MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
fun ActionSettingItem(title: String, label: String, icon: ImageVector, onClick: () -> Unit) {
    Card(Modifier.padding(16.dp, 4.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, Modifier.padding(16.dp))

            Column {
                Text(title, maxLines = 1)
                Text(
                    label, maxLines = 1, style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun SwitchSettingItem(
    title: String, icon: ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit
) {
    Card(Modifier.padding(16.dp, 4.dp)) {
        Row(
            Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, Modifier.padding(16.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title, Modifier
                        .weight(1f)
                        .padding(end = 8.dp), maxLines = 1
                )

                Switch(checked, onCheckedChange)
            }
        }
    }
}

@Composable
fun ChoiceSettingItem(
    title: String,
    icon: ImageVector,
    selectedValue: String,
    options: List<String>,
    onValueSelected: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Card(Modifier.padding(16.dp, 4.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = { showDialog = true }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, Modifier.padding(16.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title, Modifier
                        .weight(1f)
                        .padding(end = 8.dp), maxLines = 1
                )
                Text(
                    selectedValue, maxLines = 1, color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(onDismissRequest = { showDialog = false }, title = { Text(title) }, text = {
            Column {
                options.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                onValueSelected(option)
                                showDialog = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(option == selectedValue, null)
                        Spacer(Modifier.width(12.dp))
                        Text(option)
                    }
                }
            }
        }, confirmButton = {
            TextButton({ showDialog = false }) {
                Text(stringResource(R.string.cancel))
            }
        })
    }
}

@Composable
fun SliderSettingItem(
    title: String,
    icon: ImageVector,
    defaultValue: Float,
    trackRange: ClosedFloatingPointRange<Float>,
    onChangeValue: (value: Float) -> Unit,
    onValueChangeFinished: (value: Float) -> Unit
) {
    val sliderState = rememberSliderState(
        defaultValue, (trackRange.endInclusive - trackRange.start - 1).toInt(), trackRange
    )

    Card(Modifier.padding(16.dp, 4.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, title, Modifier.padding(16.dp))

            Column {
                Text(title, maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val value = sliderState.value
                    Slider(sliderState, modifier = Modifier.weight(1f), onValueChange = {
                        sliderState.value = it
                        onChangeValue(it)
                    }, onValueChangeFinished = {
                        onValueChangeFinished(sliderState.value)
                    })
                    Text(
                        "${value.roundToInt()}",
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun Profile(sharedPreferences: SharedPreferences) {
    val userInfo = sharedPreferences.getString("my_profile", null).toUser()

    var name by remember { mutableStateOf(userInfo.name ?: "") }
    var userName by remember { mutableStateOf(userInfo.userName ?: "") }
    var oldName by remember { mutableStateOf(userInfo.name ?: "") }
    var oldUserName by remember { mutableStateOf(userInfo.userName ?: "") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(48.dp, 147.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UserImage(name, 96.dp)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.name)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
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

        Spacer(Modifier.height(16.dp))

        Button(
            {
                val user = User(name.trim(), userName.replace("@", "").trim())
                sharedPreferences.edit(true) {
                    putString("my_profile", Gson().toJson(user))
                }

                oldName = name.trim()
                oldUserName = userName.trim()
            },
            Modifier.fillMaxWidth(),
            enabled = (oldName != name || oldUserName != userName) && name.isNotEmpty() && userName.isNotEmpty()
        ) {
            Text(stringResource(R.string.save_changes))
        }
    }
}

@Composable
fun Chat(
    viewModel: MeshViewModel, sharedPreferences: SharedPreferences, chat: Chat
) {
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
                        Text(stringResource(if (chat.isMute) R.string.mute_off else R.string.mute_on))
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
                    val textSize = sharedPreferences.getFloat("messageTextSize", 16f)
                    val cardCorners = sharedPreferences.getFloat("messageCardCorners", 16f)
                    val textIndentation = sharedPreferences.getFloat("messageTextIndentation", 16f)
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
                        val profile = sharedPreferences.getString("my_profile", "").toUser()
                        val message = Message(textMessage, true, profile, chat.user.userName)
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

@Composable
fun MessageItem(
    message: Message, textSize: TextUnit, cardCorners: Dp, textIndentation: Dp
) {
    Box(Modifier.fillMaxWidth()) {
        Card(
            Modifier
                .align(if (message.isFromMe) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(16.dp, 4.dp)
                .widthIn(max = 300.dp),
            shape = RoundedCornerShape(cardCorners),
            colors = CardDefaults.cardColors(
                MaterialTheme.colorScheme.onSurfaceVariant.copy(if (message.isFromMe) 0.15f else 0.2f)
            )
        ) {
            Column(
                Modifier.padding(textIndentation),
                horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
            ) {
                Text(message.text, fontSize = textSize)
                Text(
                    message.time.toFormattedTime(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f)
                )
            }
        }
    }
}

@Composable
fun Register(sharedPreferences: SharedPreferences, onSaveJson: (json: String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }

    Scaffold { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(48.dp, 147.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.name)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = userName,
                onValueChange = { userName = it },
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

            Spacer(Modifier.height(16.dp))

            Button(
                {
                    val user = User(name.trim(), userName.replace("@", "").trim())
                    sharedPreferences.edit(true) {
                        putString("my_profile", Gson().toJson(user))
                    }
                    onSaveJson(Gson().toJson(user))
                }, Modifier.fillMaxWidth(), enabled = name.isNotEmpty() && userName.isNotEmpty()
            ) {
                Text(stringResource(R.string.save_changes))
            }
        }
    }
}

@Composable
fun UserImage(userName: String, size: Dp) {
    Box(
        Modifier
            .size(size)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        Alignment.Center
    ) {
        Text(
            userName.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

fun filteringChats(query: String, chats: List<Chat>): List<Chat> {
    val filtered = if (query.isBlank()) chats
    else {
        chats.filter { item ->
            item.user.userName?.contains(query, true) == true || item.user.name?.contains(
                query, true
            ) == true || item.messages.any { it.text.contains(query, true) }
        }
    }

    return filtered.sortedWith(compareByDescending<Chat> { it.isPinned }.thenByDescending { chat ->
        chat.messages.maxOfOrNull { it.time } ?: 0L
    })
}