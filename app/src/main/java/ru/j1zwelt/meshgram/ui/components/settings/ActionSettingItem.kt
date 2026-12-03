package ru.j1zwelt.meshgram.ui.components.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun ActionSettingItem(
    title: String, label: String, icon: ImageVector, enabled: Boolean = true, onClick: () -> Unit
) {
    Card(Modifier.padding(16.dp, 4.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick)
                .alpha(if (enabled) 1f else 0.5f), verticalAlignment = Alignment.CenterVertically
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