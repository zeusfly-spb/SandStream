package com.example.sandstream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import com.example.sandstream.data.model.City
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.model.MaterialType
import com.example.sandstream.ui.theme.SandStreamTheme
import com.example.sandstream.ui.util.formatAmount
import com.example.sandstream.ui.viewmodel.ListingDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    viewModel: ListingDetailViewModel,
    onBack: () -> Unit,
    onWriteClick: () -> Unit
) {
    val listing = viewModel.listing
    when {
        viewModel.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
        listing == null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Inventory2, null, Modifier.size(42.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text("Объявление не найдено", style = MaterialTheme.typography.titleLarge)
            }
        }
        else -> ListingDetailContent(listing = listing, onBack = onBack, onWriteClick = onWriteClick)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailContent(listing: Listing, onBack: () -> Unit, onWriteClick: () -> Unit = {}) {
    val context = LocalContext.current
    var selectedPhotoIndex by remember { mutableStateOf<Int?>(null) }
    val photos = remember(listing.photos) { listing.photos.orEmpty().sortedBy { it.position } }
    val photoUrls = remember(photos) { photos.map { it.image } }
    val materialName = listing.material_type?.name ?: listing.material_raw ?: "Материал"
    val cityName = listing.city?.name ?: listing.city_raw ?: "Не указан"
    val priceText = listing.price?.let { if (it == 0.0) "Бесплатно" else "%,.0f ₽".format(it) } ?: "Цена не указана"
    val contactPhone = listing.contact_phone?.takeIf { it.isNotBlank() }
        ?: listing.seller?.phone?.takeIf { it.isNotBlank() }.orEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF17384D),
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color(0xFFE7EDF1)
                        )
                    }
                    Text(
                        "Объявление",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFE7EDF1)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (photos.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(220.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(photos) { index, photo ->
                        AsyncImage(
                            model = photo.image,
                            contentDescription = "Фотография объявления",
                            modifier = Modifier.width(310.dp).fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { selectedPhotoIndex = index },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(220.dp).padding(horizontal = 20.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)) {
                            Icon(Icons.Outlined.Inventory2, null, Modifier.padding(22.dp).size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(materialName.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(materialName.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(listing.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                Text(priceText, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(5.dp))
                Text(
                    listing.quantity?.let { formatAmount(it) + " " + (listing.quantity_unit ?: "ед.") } ?: "Количество не указано",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DetailSection("Характеристики") {
                DetailRow("Материал", materialName)
                DetailRow("Количество", listing.quantity?.let { formatAmount(it) + " " + (listing.quantity_unit ?: "") }?.trim() ?: "Не указано")
                DetailRow("Цена", listing.price?.let { formatAmount(it) + " " + (listing.price_unit ?: "руб.") } ?: "Не указана")
                DetailRow("Город", cityName)
                DetailRow("Адрес", listing.address?.takeIf { it.isNotBlank() } ?: "Не указан")
            }
            DetailSection("Описание") {
                Text(
                    listing.description?.takeIf { it.isNotBlank() } ?: "Продавец не добавил описание.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DetailSection("Продавец") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(Icons.Outlined.Person, null, Modifier.padding(12.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(listing.contact_name ?: listing.seller?.first_name ?: "Продавец", style = MaterialTheme.typography.titleMedium)
                        Text("Контактное лицо", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Phone, null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Text(contactPhone.ifBlank { "Телефон не указан" }, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(18.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF17384D),
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f).fillMaxHeight().clickable(onClick = onWriteClick),
                            color = Color(0xFFE97828)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Email,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFFE7EDF1)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Написать",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                    color = Color(0xFFE7EDF1),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (contactPhone.isNotBlank()) {
                            Surface(
                                modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                                    val dialUri = Uri.parse("tel:${Uri.encode(contactPhone, "+*#;,")}")
                                    context.startActivity(Intent(Intent.ACTION_DIAL, dialUri))
                                },
                                color = Color(0xFF29475B)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.Phone,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = Color(0xFFE7EDF1)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Позвонить",
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                        color = Color(0xFFE7EDF1),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    selectedPhotoIndex?.let { initialIndex ->
        val pagerState = rememberPagerState(
            initialPage = initialIndex.coerceIn(0, (photoUrls.size - 1).coerceAtLeast(0)),
            pageCount = { photoUrls.size }
        )
        Dialog(
            onDismissRequest = { selectedPhotoIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AsyncImage(
                        model = photoUrls[page],
                        contentDescription = "Фотография ${page + 1} из ${photoUrls.size}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (photoUrls.size > 1) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${photoUrls.size}",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    IconButton(
                        onClick = { selectedPhotoIndex = null },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.55f), CircleShape)
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun ListingDetailScreenPreview() {
    SandStreamTheme {
        ListingDetailContent(
            listing = Listing(
                id = "1",
                seller = null,
                material_type = MaterialType(1, "Песок карьерный", "pesok-kariernyy", true),
                city = City(1, "Санкт-Петербург", "Ленинградская область", 60.0, 30.0, true),
                material_raw = null,
                city_raw = null,
                title = "Песок строительный с доставкой",
                description = "Высокое качество, ГОСТ, быстрая отгрузка.",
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
            onBack = {},
            onWriteClick = {}
        )
    }
}
