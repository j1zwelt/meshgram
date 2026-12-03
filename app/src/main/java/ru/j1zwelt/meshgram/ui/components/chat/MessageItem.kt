package ru.j1zwelt.meshgram.ui.components.chat

import android.content.ClipData
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.model.Message.Companion.toFormattedTime

@Composable
fun SimpleMessageItem(
    message: Message,
    textSize: TextUnit,
    cardCorners: Dp,
    textIndentation: Dp,
    modifier: Modifier = Modifier,
    menuContent: @Composable () -> Unit = {}
) {
    Box(modifier.fillMaxWidth()) {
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
            menuContent()
        }
    }
}

@Composable
fun MessageItem(
    message: Message,
    selectedMessages: SnapshotStateList<Message>,
    textSize: TextUnit,
    cardCorners: Dp,
    textIndentation: Dp,
    onDeleteClick: () -> Unit
) {
    val isSelected = message in selectedMessages
    var expanded by remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        SimpleMessageItem(
            message,
            textSize,
            cardCorners,
            textIndentation,
            Modifier
                .background(if (isSelected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
                .combinedClickable(onClick = {
                    if (selectedMessages.isNotEmpty()) {
                        if (!isSelected) selectedMessages.add(message)
                        else selectedMessages.remove(message)
                    } else expanded = true
                }, onLongClick = {
                    if (!isSelected) selectedMessages.add(message)
                })
        ) {
            DropdownMenu(expanded, { expanded = false }) {
                DropdownMenuItem({ Text(stringResource(R.string.copy)) }, {
                    val clipEntry = ClipEntry(ClipData.newPlainText("Message", message.text))
                    scope.launch { clipboard.setClipEntry(clipEntry) }
                    expanded = false
                })

                 DropdownMenuItem({ Text(stringResource(R.string.share)) }, {
                     val sendIntent = Intent(Intent.ACTION_SEND).apply {
                         type = "text/plain"
                         putExtra(Intent.EXTRA_TEXT, message.text)
                     }
                     val shareIntent = Intent.createChooser(sendIntent, null)
                     context.startActivity(shareIntent)
                     selectedMessages.clear()
                })

                DropdownMenuItem({ Text(stringResource(R.string.delete)) }, {
                    onDeleteClick()
                    expanded = false
                })
            }
        }
    }
}