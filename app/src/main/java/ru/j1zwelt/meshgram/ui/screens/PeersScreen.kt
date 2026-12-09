package ru.j1zwelt.meshgram.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.j1zwelt.meshgram.R
import ru.j1zwelt.meshgram.ui.components.peers.PeerItem
import ru.j1zwelt.meshgram.view.model.MeshViewModel

@Composable
fun PeersScreen(viewModel: MeshViewModel) {
    Scaffold(topBar = {
        TopAppBar({
            Text(
                "${stringResource(R.string.peers)} (${viewModel.peers.size})"
            )
        })
    }) { innerPadding ->
        LazyColumn(Modifier.padding(innerPadding)) {
            items(viewModel.peers.toList(), { it.first.address }) { PeerItem(it) }
        }
    }
}