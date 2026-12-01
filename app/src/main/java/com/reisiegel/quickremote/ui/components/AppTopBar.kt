package com.reisiegel.quickremote.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reisiegel.quickremote.R
import com.reisiegel.quickremote.models.AppDestination
import com.reisiegel.quickremote.models.AppScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    currentScreen: AppDestination,
    screenType: AppScreen,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    isFavourite: Boolean,
    onAddToFavourites: () -> Unit
) {
    if (screenType == AppScreen.MAIN) {
        when (currentScreen) {
            AppDestination.Favourites -> FavouritesTopBar()
            AppDestination.SearchRemote -> SearchRemoteTopBar(
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange
            )
            AppDestination.ReadNFC -> ReadRemoteTopBar()
        }
    }
    else {
        RemoteTopBar(
            onBackClick = onBackClick,
            isFavourite = isFavourite,
            onAddToFavourites = onAddToFavourites
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavouritesTopBar(){
    TopAppBar(
        title = { Text(text = "Favourites Remotes") },
        navigationIcon = {
            IconButton(onClick = {/*do something*/}) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back"
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchRemoteTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
){
    TopAppBar(
        title = {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search remote...") },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Text("✕", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                )
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReadRemoteTopBar(){
    TopAppBar(
        title = { Text(text = "Read Remote") }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemoteTopBar(
    onBackClick: () -> Unit,
    isFavourite: Boolean,
    onAddToFavourites: () -> Unit
){
    TopAppBar(
        title = { Text(
            textAlign = TextAlign.Center,
            text = "Remote"
        )},
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back"
                )
            }
        },
        actions = {
            IconButton(onClick = onAddToFavourites) {
                Icon(
                    painter = painterResource(if (isFavourite) R.drawable.ic_favorite_fill else R.drawable.ic_favourites),
                    contentDescription = if (isFavourite) "Remove from Favourites" else "Add to Favourites",
                    tint = Color.Red
                )
            }
        }
    )
}