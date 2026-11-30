package com.reisiegel.quickremote.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import com.reisiegel.quickremote.R
import com.reisiegel.quickremote.data.repository.LocalRemoteRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRemoteScreen(
    modifier: Modifier = Modifier,
    showRemote: (brand: String, remote: String) -> Unit,
    searchQuery: String
){
    val repository = LocalRemoteRepository.current
    var selectedBrand: String by rememberSaveable { mutableStateOf("") }
    val brands by remember(searchQuery) {
        if (searchQuery.isBlank()){
            repository.getAllBrands()
        } else {
            repository.searchBrands(searchQuery)
        }
    }.collectAsState(initial = emptyList())
    val remotes by remember(searchQuery, selectedBrand) {
        if (searchQuery.isBlank()){
            repository.getRemotesByBrand(selectedBrand)
        } else {
            repository.searchRemote(searchQuery)
        }
    }.collectAsState(initial = emptyList())
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        if (selectedBrand == ""){
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = brands,
                    key = {brand -> brand}
                ){ brand ->
                    BrandElementRow(brand, onClick = { selectedBrand = brand})
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedBrand = "" }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Back to brands"
                    )
                }
                Text("Selected brand: $selectedBrand", style = MaterialTheme.typography.titleMedium)
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = remotes,
                    key = {remote -> remote}
                ){ remote ->
                    BrandElementRow(brandName = remote, onClick = {
                        showRemote(selectedBrand, remote)
                    })
                }
            }
        }

    }
}

@Composable
fun BrandElementRow(
    brandName: String,
    onClick: () -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = brandName, style = MaterialTheme.typography.bodyLarge)
    }
}