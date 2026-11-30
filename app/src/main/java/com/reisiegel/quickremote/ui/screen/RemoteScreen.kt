package com.reisiegel.quickremote.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reisiegel.quickremote.data.local.entity.CatalogButtonEntity
import com.reisiegel.quickremote.data.local.entity.CatalogRemoteEntity
import com.reisiegel.quickremote.data.repository.LocalRemoteRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(
    modifier: Modifier = Modifier,
    remote: CatalogRemoteEntity,
    onButtonClick: (CatalogButtonEntity) -> Unit = {}
) {
    // =========================================================================
    // ZDE SE OČEKÁVÁ ZÍSKÁNÍ TLAČÍTEK Z DATABÁZE:
    // Příklad implementace pomocí ViewModelu, Repository a LaunchedEffect:
    // -------------------------------------------------------------------------
    val repository = LocalRemoteRepository.current
    var buttons by remember { mutableStateOf<List<CatalogButtonEntity>>(emptyList()) }
    LaunchedEffect(remote.brand, remote.name) {
        buttons = repository.getRemoteButtons(remote.brand, remote.name)
    }
    // =========================================================================

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "${remote.brand} - ${remote.name}") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (buttons.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Žádná tlačítka pro tento ovladač.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Dynamické rozdělení a vykreslení skupin tlačítek
                RemoteDynamicButtonPanel(
                    buttons = buttons,
                    onButtonClick = onButtonClick
                )
            }
        }
    }
}

/**
 * Samostatná Composable funkce pro panel dynamicky seskupující tlačítka ovladače.
 */
@Composable
fun RemoteDynamicButtonPanel(
    buttons: List<CatalogButtonEntity>,
    onButtonClick: (CatalogButtonEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val powerButtons = buttons.filter { it.name.contains("POWER", ignoreCase = true) || it.name.contains("MUTE", ignoreCase = true) }
    val numericButtons = buttons.filter { it.name.matches(Regex("\\d")) }
    val otherButtons = buttons.filter { !powerButtons.contains(it) && !numericButtons.contains(it) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (powerButtons.isNotEmpty()) {
            PowerButtonGroup(buttons = powerButtons, onButtonClick = onButtonClick)
        }
        if (numericButtons.isNotEmpty()) {
            NumericKeypadGroup(buttons = numericButtons, onButtonClick = onButtonClick)
        }
        if (otherButtons.isNotEmpty()) {
            GeneralButtonsGroup(buttons = otherButtons, onButtonClick = onButtonClick)
        }
    }
}

/**
 * Composable funkce pro skupinu napájecích/základních tlačítek v MD3 stylu.
 */
@Composable
fun PowerButtonGroup(
    buttons: List<CatalogButtonEntity>,
    onButtonClick: (CatalogButtonEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            buttons.forEach { button ->
                RemoteButton(
                    button = button,
                    onClick = { onButtonClick(button) },
                    isAccent = button.name.contains("POWER", ignoreCase = true)
                )
            }
        }
    }
}

/**
 * Composable funkce pro číselnou klávesnici ovladače v MD3 stylu.
 */
@Composable
fun NumericKeypadGroup(
    buttons: List<CatalogButtonEntity>,
    onButtonClick: (CatalogButtonEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val chunks = buttons.sortedBy { it.name }.chunked(3)
            chunks.forEach { rowButtons ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowButtons.forEach { button ->
                        RemoteButton(
                            button = button,
                            onClick = { onButtonClick(button) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Composable funkce pro ostatní ovládací tlačítka v MD3 stylu.
 */
@Composable
fun GeneralButtonsGroup(
    buttons: List<CatalogButtonEntity>,
    onButtonClick: (CatalogButtonEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(buttons, key = { button -> button.id }) { button ->
                RemoteButton(
                    button = button,
                    onClick = { onButtonClick(button) }
                )
            }
        }
    }
}

/**
 * Samostatná Composable funkce pro jedno tlačítko ovladače (Material Design 3).
 */
@Composable
fun RemoteButton(
    button: CatalogButtonEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false
) {
    if (isAccent) {
        Button(
            onClick = onClick,
            modifier = modifier,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Text(
                text = button.name,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    } else {
        FilledTonalButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(
                text = button.name,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}
