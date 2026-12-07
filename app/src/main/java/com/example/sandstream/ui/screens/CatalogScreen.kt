package com.example.sandstream.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.ui.viewmodel.CatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onListingClick: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sand Stream — Остатки материалов") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Text("+ Объявление")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.searchQuery = it },
                label = { Text("Поиск материалов...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    Row {
                        if (viewModel.searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                viewModel.searchQuery = ""
                                viewModel.fetchListings()
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = { viewModel.fetchListings() }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Material Types Filter Chips
            Text("Материал:", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = viewModel.selectedMaterialType == null,
                        onClick = {
                            viewModel.selectedMaterialType = null
                            viewModel.fetchListings()
                        },
                        label = { Text("Все") }
                    )
                }
                items(viewModel.materialTypes) { material ->
                    FilterChip(
                        selected = viewModel.selectedMaterialType?.id == material.id,
                        onClick = {
                            viewModel.selectedMaterialType = material
                            viewModel.fetchListings()
                        },
                        label = { Text(material.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cities Filter Chips
            Text("Город / Регион:", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = viewModel.selectedCity == null,
                        onClick = {
                            viewModel.selectedCity = null
                            viewModel.fetchListings()
                        },
                        label = { Text("Все города") }
                    )
                }
                items(viewModel.cities) { city ->
                    FilterChip(
                        selected = viewModel.selectedCity?.id == city.id,
                        onClick = {
                            viewModel.selectedCity = city
                            viewModel.fetchListings()
                        },
                        label = { Text(city.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Listings List
            if (viewModel.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (viewModel.listings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Объявлений пока нет", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(viewModel.listings) { listing ->
                        ListingCard(listing = listing, onClick = { onListingClick(listing.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun ListingCard(listing: Listing, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = listing.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                listing.price?.let {
                    Text(
                        text = "$it ${listing.price_unit ?: "руб."}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val materialName = listing.material_type?.name ?: listing.material_raw ?: "Материал"
            val cityName = listing.city?.name ?: listing.city_raw ?: "Город не указан"
            Text(
                text = "📦 $materialName | 📍 $cityName",
                style = MaterialTheme.typography.bodyMedium
            )

            listing.quantity?.let {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Количество: $it ${listing.quantity_unit ?: "м³"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
