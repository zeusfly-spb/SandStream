package com.example.sandstream.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sandstream.ui.viewmodel.ListingDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    viewModel: ListingDetailViewModel,
    onBack: () -> Unit
) {
    val listing = viewModel.listing

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали объявления") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (listing == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Объявление не найдено")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(listing.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                val priceText = listing.price?.let { "$it ${listing.price_unit ?: "руб."}" } ?: "Цена не указана"
                Text("Цена: $priceText", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                Spacer(modifier = Modifier.height(8.dp))
                val materialName = listing.material_type?.name ?: listing.material_raw ?: "Не указано"
                val cityName = listing.city?.name ?: listing.city_raw ?: "Не указано"
                Text("Материал: $materialName")
                Text("Город/Регион: $cityName")
                listing.quantity?.let {
                    Text("Объем: $it ${listing.quantity_unit ?: "м³"}")
                }
                listing.address?.let {
                    Text("Адрес: $it")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Описание", style = MaterialTheme.typography.titleMedium)
                Text(listing.description.takeIf { !it.isNullOrBlank() } ?: "Без описания")

                Spacer(modifier = Modifier.height(24.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                Text("Контакты", style = MaterialTheme.typography.titleMedium)
                Text("Контактное лицо: ${listing.contact_name ?: listing.seller?.first_name ?: "Не указано"}")
                Text("Телефон: ${listing.contact_phone ?: listing.seller?.phone ?: "Не указан"}")
            }
        }
    }
}
