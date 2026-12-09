package ru.j1zwelt.meshgram.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun UserImage(userName: String, size: Dp) {
    Box(
        Modifier
            .size(size)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        Alignment.Center
    ) {
        val coefficient = size.value / 48
        val baseStyle = MaterialTheme.typography.titleMedium

        Text(
            userName.take(1).uppercase(),
            style = baseStyle.copy(
                fontSize = baseStyle.fontSize * coefficient
            )
        )
    }
}