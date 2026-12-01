package ru.j1zwelt.meshgram.ui.components.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.R

@Composable
fun ChoiceSettingItem(
    title: String,
    icon: ImageVector,
    selectedValue: String,
    options: List<String>,
    onIndexSelected: (Int) -> Unit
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
                options.forEachIndexed  { index, option  ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                onIndexSelected(index)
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