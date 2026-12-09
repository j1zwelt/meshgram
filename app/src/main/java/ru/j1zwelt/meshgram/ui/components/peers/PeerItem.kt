package ru.j1zwelt.meshgram.ui.components.peers

import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.j1zwelt.meshgram.R

@Composable
fun PeerItem(peer: Pair<BluetoothDevice, Int>) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp, 8.dp)
    ) {
        Text(peer.first.address)
        Text(
            stringResource(R.string.dbm, peer.second),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
        )
    }
}