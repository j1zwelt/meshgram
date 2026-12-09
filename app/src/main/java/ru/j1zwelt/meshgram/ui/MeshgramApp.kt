package ru.j1zwelt.meshgram.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.ui.screens.ChatScreen
import ru.j1zwelt.meshgram.ui.screens.ChatsScreen
import ru.j1zwelt.meshgram.ui.screens.PeersScreen
import ru.j1zwelt.meshgram.ui.screens.ProfileScreen
import ru.j1zwelt.meshgram.ui.screens.SettingsScreen
import ru.j1zwelt.meshgram.view.model.MeshViewModel
import ru.j1zwelt.meshgram.view.model.MeshViewModel.Companion.startMeshService

@Composable
fun MeshgramApp(viewModel: MeshViewModel) {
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
                ChatsScreen(viewModel, snackbarState)
            }

            AppDestinations.PEERS -> {
                PeersScreen(viewModel)
            }

            AppDestinations.SETTINGS -> {
                SettingsScreen(viewModel)
            }

            AppDestinations.PROFILE -> {
                ProfileScreen()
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
            ChatScreen(viewModel, it)
        }
    }
}

enum class AppDestinations(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    CHATS(R.string.chats, Icons.AutoMirrored.Filled.Chat), PEERS(
        R.string.peers, Icons.Filled.Devices
    ),
    SETTINGS(R.string.settings, Icons.Default.Settings), PROFILE(
        R.string.profile, Icons.Default.Person
    )
}