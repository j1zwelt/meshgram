package ru.j1zwelt.meshgram.ui.components.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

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