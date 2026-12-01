package ru.j1zwelt.meshgram.ui.components.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsTitle(title: String) {
    Text(
        title,
        Modifier.padding(16.dp, 8.dp),
        MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium
    )
}