package com.example.sandstream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.ui.theme.SandStreamTheme
import com.example.sandstream.ui.viewmodel.CatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onListingClick: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            "SAND STREAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                        Text("Каталог материалов", style = MaterialTheme.typography.titleLarge)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Найдите нужный материал", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Предложения от поставщиков и частных продавцов",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onCreateClick,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Добавить объявление", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = { viewModel.searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Песок, щебень, гравий...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            Row {
                                if (viewModel.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = {
                                        viewModel.searchQuery = ""
                                        viewModel.fetchListings()
                                    }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear")
                                    }
                                }
                                IconButton(onClick = { viewModel.fetchListings() }) {
                                    Icon(Icons.Outlined.Search, contentDescription = "Search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        )
                    )
                    Spacer(Modifier.height(18.dp))
                    FilterSectionTitle("Материал")
                    Spacer(Modifier.height(9.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = viewModel.selectedMaterialType == null,
                                onClick = {
                                    viewModel.selectedMaterialType = null
                                    viewModel.fetchListings()
                                },
                                label = { Text("Все материалы") },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        items(viewModel.materialTypes) { material ->
                            FilterChip(
                                selected = viewModel.selectedMaterialType?.id == material.id,
                                onClick = {
                                    viewModel.selectedMaterialType = material
                                    viewModel.fetchListings()
                                },
                                label = { Text(material.name) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    FilterSectionTitle("Город или регион")
                    Spacer(Modifier.height(9.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = viewModel.selectedCity == null,
                                onClick = {
                                    viewModel.selectedCity = null
                                    viewModel.fetchListings()
                                },
                                label = { Text("Все города") },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        items(viewModel.cities) { city ->
                            FilterChip(
                                selected = viewModel.selectedCity?.id == city.id,
                                onClick = {
                                    viewModel.selectedCity = city
                                    viewModel.fetchListings()
                                },
                                label = { Text(city.name) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Предложения", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${viewModel.listings.size} найдено",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            when {
                viewModel.isLoading -> {
                    item {
                        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
                viewModel.listings.isEmpty() -> {
                    item {
                        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            EmptyCatalogState()
                        }
                    }
                }
                else -> {
                    items(viewModel.listings) { listing ->
                        ListingCard(listing = listing, onClick = { onListingClick(listing.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun EmptyCatalogState() {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Icon(
                    Icons.Outlined.Inventory2,
                    contentDescription = null,
                    modifier = Modifier.padding(22.dp).size(34.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(16.dp))
            Text("Пока нет предложений", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Попробуйте изменить фильтры или вернитесь позже.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ListingCard(listing: Listing, onClick: () -> Unit) {
    val materialName = listing.material_type?.name ?: listing.material_raw ?: "Материал"
    val cityName = listing.city?.name ?: listing.city_raw ?: "Город не указан"
    val priceText = listing.price?.let {
        if (it == 0.0) "Бесплатно" else "%,.0f ₽".format(it)
    } ?: "Цена по запросу"

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(9.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)) {
                    Icon(
                        Icons.Outlined.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp).size(19.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        materialName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(Modifier.padding(16.dp)) {
                Text(
                    priceText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill(
                        icon = { Icon(Icons.Outlined.Inventory2, null, Modifier.size(14.dp)) },
                        text = listing.quantity?.let { "$it ${listing.quantity_unit ?: "ед."}" } ?: "Количество не указано"
                    )
                    InfoPill(
                        icon = { Icon(Icons.Outlined.LocationOn, null, Modifier.size(14.dp)) },
                        text = cityName
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListingCardPreview() {
    SandStreamTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ListingCard(
                listing = Listing(
                    id = "1",
                    seller = null,
                    material_type = MaterialType(1, "Песок карьерный", "pesok-kariernyy", true),
                    city = City(1, "Санкт-Петербург", "Ленинградская область", 60.0, 30.0, true),
                    material_raw = null,
                    city_raw = null,
                    title = "Песок строительный с доставкой",
                    description = "Высокое качество, ГОСТ",
                    price = 450.0,
                    price_unit = "руб./м³",
                    quantity = 150.0,
                    quantity_unit = "м³",
                    contact_name = "Иван",
                    contact_phone = "+79991234567",
                    address = "пр. Обуховской Обороны",
                    status = "active",
                    photos = emptyList(),
                    created_at = "2026-03-30",
                    published_at = "2026-03-30"
                ),
                onClick = {}
            )
        }
    }
}

@Composable
private fun InfoPill(icon: @Composable () -> Unit, text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(9.dp),
        modifier = Modifier.heightIn(min = 32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                icon()
            }
            Spacer(Modifier.width(5.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
