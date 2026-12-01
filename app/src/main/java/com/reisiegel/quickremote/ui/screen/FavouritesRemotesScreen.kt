package com.reisiegel.quickremote.ui.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.reisiegel.quickremote.R
import com.reisiegel.quickremote.data.local.entity.FavouriteRemoteEntity
import com.reisiegel.quickremote.data.repository.LocalRemoteRepository
import kotlinx.coroutines.launch

data class RemoteIconInfo(
    val key: String,
    val name: String,
    val resId: Int
)

val availableIcons = listOf(
    RemoteIconInfo("ic_remote", "Ovladač", R.drawable.ic_remote),
    RemoteIconInfo("ic_favourites", "Srdce", R.drawable.ic_favourites),
    RemoteIconInfo("ic_tv", "Televize", R.drawable.ic_tv),
    RemoteIconInfo("ic_audio", "Audio", R.drawable.ic_audio),
    RemoteIconInfo("ic_ac", "Klimatizace", R.drawable.ic_ac),
    RemoteIconInfo("ic_nfc", "NFC", R.drawable.ic_nfc),
    RemoteIconInfo("ic_search", "Lupa", R.drawable.ic_search)
)

fun getDrawableRes(iconKey: String?): Int {
    return availableIcons.find { it.key == iconKey }?.resId ?: R.drawable.ic_remote
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesRemotesScreen(
    modifier: Modifier = Modifier,
    showRemote: (brand: String, name: String) -> Unit,
    onBack: (() -> Unit)? = null
){
    val repository = LocalRemoteRepository.current
    val scope = rememberCoroutineScope()
    val favourites by repository.getAllFavourites().collectAsState(initial = emptyList())

    var remoteToEdit by remember { mutableStateOf<FavouriteRemoteEntity?>(null) }
    var editedCustomName by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf<String?>(null) }

    if (favourites.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_remote),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Žádné oblíbené ovladače",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ovladače můžete přidat do oblíbených v detailu ovladače.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = favourites,
                key = { "${it.brand}_${it.name}" }
            ) { favourite ->
                FavouriteRemoteTile(
                    favourite = favourite,
                    onClick = { showRemote(favourite.brand, favourite.name) },
                    onLongPress = {
                        remoteToEdit = favourite
                        editedCustomName = favourite.customName ?: favourite.name
                        selectedIconKey = favourite.icon ?: "ic_remote"
                    }
                )
            }
        }
    }

    remoteToEdit?.let { targetRemote ->
        AlertDialog(
            onDismissRequest = { remoteToEdit = null },
            title = { Text("Upravit oblíbený ovladač") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = editedCustomName,
                        onValueChange = { editedCustomName = it },
                        label = { Text("Vlastní název") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Vybrat ikonu:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableIcons) { iconInfo ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedIconKey = iconInfo.key
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedIconKey == iconInfo.key)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        painter = painterResource(id = iconInfo.resId),
                                        contentDescription = iconInfo.name,
                                        modifier = Modifier.size(24.dp),
                                        tint = if (selectedIconKey == iconInfo.key)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = iconInfo.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedIconKey == iconInfo.key)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val newName = editedCustomName.trim().ifEmpty { targetRemote.name }
                            repository.updateFavouriteCustomName(
                                targetRemote.brand,
                                targetRemote.name,
                                if (newName == targetRemote.name) null else newName
                            )
                            repository.updateFavouriteIcon(
                                targetRemote.brand,
                                targetRemote.name,
                                selectedIconKey
                            )
                            remoteToEdit = null
                        }
                    }
                ) {
                    Text("Uložit")
                }
            },
            dismissButton = {
                TextButton(onClick = { remoteToEdit = null }) {
                    Text("Zrušit")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavouriteRemoteTile(
    favourite: FavouriteRemoteEntity,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(id = getDrawableRes(favourite.icon)),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = favourite.customName ?: favourite.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = favourite.brand,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
