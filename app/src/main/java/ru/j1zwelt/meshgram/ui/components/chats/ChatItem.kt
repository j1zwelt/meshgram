package ru.j1zwelt.meshgram.ui.components.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.model.Chat
import ru.j1zwelt.meshgram.model.Message.Companion.toFormattedTime
import ru.j1zwelt.meshgram.ui.components.common.UserImage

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
                        stringResource(R.string.mute),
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