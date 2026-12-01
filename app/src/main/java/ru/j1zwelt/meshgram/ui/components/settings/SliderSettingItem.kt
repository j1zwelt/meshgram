package ru.j1zwelt.meshgram.ui.components.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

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