package ru.j1zwelt.meshgram.ui.components.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.model.Message
import ru.j1zwelt.meshgram.model.Message.Companion.toFormattedTime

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