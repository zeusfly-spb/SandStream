package ru.sandstream.app.ui.screens

import android.widget.Toast
import android.annotation.SuppressLint
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Category
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import ru.sandstream.app.ui.theme.SandStreamTheme
import ru.sandstream.app.ui.theme.SandNavy
import ru.sandstream.app.ui.theme.SandOrange
import ru.sandstream.app.ui.viewmodel.CreateListingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(
    viewModel: CreateListingViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isGettingLocation by remember { mutableStateOf(false) }
    val selectedPhotos = remember { mutableStateListOf<Uri>() }

    val hasUnsavedChanges = remember(
        viewModel.title,
        viewModel.description,
        viewModel.price,
        viewModel.address,
        selectedPhotos.size
    ) {
        viewModel.title.isNotBlank() ||
        viewModel.description.isNotBlank() ||
        viewModel.price.isNotBlank() ||
        viewModel.address.isNotBlank() ||
        selectedPhotos.isNotEmpty()
    }

    var showBackConfirmDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = hasUnsavedChanges) {
        showBackConfirmDialog = true
    }

    if (showBackConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showBackConfirmDialog = false },
            title = { Text("Выйти без сохранения?") },
            text = { Text("Все несохраненные данные объявления будут утеряны.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBackConfirmDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Выйти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackConfirmDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    val onLocationResult: (Location?) -> Unit = { location ->
        isGettingLocation = false
        if (location != null) {
            viewModel.setListingLocation(location.latitude, location.longitude)
            scope.launch {
                snackbarHostState.showSnackbar("Геопозиция получена")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Не удалось определить местоположение. Проверьте GPS.")
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            isGettingLocation = true
            requestDeviceLocation(context, onLocationResult)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Разрешите доступ к местоположению в настройках приложения")
            }
        }
    }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var previewPhotos by remember { mutableStateOf<List<String>?>(null) }
    var previewInitialIndex by remember { mutableIntStateOf(0) }
    var pendingPhotoDelete by remember { mutableStateOf<(() -> Unit)?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val availableSlots = (5 - viewModel.visibleExistingPhotos.size - selectedPhotos.size).coerceAtLeast(0)
            val newPhotos = uris.filterNot { selectedPhotos.contains(it) }.take(availableSlots)
            selectedPhotos.addAll(newPhotos)
            if (newPhotos.size < uris.size) {
                scope.launch {
                    snackbarHostState.showSnackbar("Можно добавить не более 5 фотографий")
                }
            }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val photoFile = pendingCameraFile
        if (saved && photoFile != null && photoFile.exists()) {
            if (viewModel.visibleExistingPhotos.size + selectedPhotos.size < 5) {
                selectedPhotos.add(
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        photoFile
                    )
                )
            } else {
                photoFile.delete()
                scope.launch {
                    snackbarHostState.showSnackbar("Можно добавить не более 5 фотографий")
                }
            }
        } else {
            photoFile?.delete()
        }
        pendingCameraFile = null
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SandNavy,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (hasUnsavedChanges) showBackConfirmDialog = true else onBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (viewModel.isEditing) "Ваше объявление" else "Новое предложение",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandOrange,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            if (viewModel.isEditing) "Редактирование объявления" else "Создание объявления",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding(),
                color = SandNavy,
                tonalElevation = 2.dp
            ) {
                Button(
                    onClick = {
                        if (viewModel.title.isBlank()) {
                            Toast.makeText(context, "Введите заголовок", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (viewModel.selectedMaterialType == null) {
                            Toast.makeText(context, "Выберите материал", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (viewModel.selectedCity == null) {
                            Toast.makeText(context, "Выберите город", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.submitListing(selectedPhotos.toList()) { success, error ->
                            if (success) {
                                Toast.makeText(
                                    context,
                                    if (viewModel.isEditing) "Изменения сохранены" else "Объявление успешно опубликовано!",
                                    Toast.LENGTH_LONG
                                ).show()
                                onBack()
                            } else {
                                Toast.makeText(context, error ?: "Ошибка публикации", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    enabled = !viewModel.isSubmitting && !viewModel.isLoadingListing && viewModel.loadError == null,
                    shape = RoundedCornerShape(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SandOrange, contentColor = Color.White)
                ) {
                    if (viewModel.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(10.dp))
                    } else {
                        Icon(Icons.Outlined.CheckCircle, null)
                        Spacer(Modifier.width(9.dp))
                    }
                    Text(
                        when {
                            viewModel.isSubmitting -> if (viewModel.isEditing) "Сохранение..." else "Публикация..."
                            viewModel.isEditing -> "Сохранить изменения"
                            else -> "Опубликовать объявление"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (viewModel.isLoadingListing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondary)
            }
            viewModel.loadError?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            FormSection(title = "Основная информация", icon = { Icon(Icons.Outlined.EditNote, null) }) {
                PremiumField(
                    value = viewModel.title,
                    onValueChange = { viewModel.title = it },
                    label = "Заголовок объявления *",
                    placeholder = "Например, Песок карьерный — 20 м³"
                )
                PremiumField(
                    value = viewModel.description,
                    onValueChange = { viewModel.description = it },
                    label = "Описание",
                    placeholder = "Состояние материала, условия отгрузки...",
                    minLines = 4
                )
            }

            FormSection(title = "Фотографии", icon = { Icon(Icons.Outlined.AddPhotoAlternate, null) }) {
                val visibleExistingPhotos = viewModel.visibleExistingPhotos
                val totalPhotoCount = visibleExistingPhotos.size + selectedPhotos.size
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("До 5 фотографий объявления", style = MaterialTheme.typography.bodyMedium)
                        Text("JPEG, PNG или WebP · до 10 МБ каждая", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("$totalPhotoCount/5", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                }
                if (visibleExistingPhotos.isNotEmpty()) {
                    Text("Уже в объявлении", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(visibleExistingPhotos, key = { _, photo -> photo.id }) { index, photo ->
                            Box(modifier = Modifier.size(104.dp)) {
                                AsyncImage(
                                    model = photo.image,
                                    contentDescription = "Фотография объявления",
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).clickable {
                                        previewPhotos = visibleExistingPhotos.map { it.image }
                                        previewInitialIndex = index
                                    },
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { pendingPhotoDelete = { viewModel.removeExistingPhoto(photo) } },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Удалить фотографию", tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(5.dp).size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                if (selectedPhotos.isNotEmpty()) {
                    Text("Новые фотографии", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(selectedPhotos) { index, uri ->
                            Box(modifier = Modifier.size(104.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Новая фотография",
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).clickable {
                                        previewPhotos = selectedPhotos.map { it.toString() }
                                        previewInitialIndex = index
                                    },
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { pendingPhotoDelete = { selectedPhotos.remove(uri) } },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Удалить новую фотографию", tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(5.dp).size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                if (totalPhotoCount == 0) {
                    Text("В объявлении пока нет фотографий.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (totalPhotoCount >= 5) {
                                Toast.makeText(context, "Можно добавить не более 5 фотографий", Toast.LENGTH_SHORT).show()
                            } else {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(13.dp),
                        enabled = totalPhotoCount < 5
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Галерея", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            if (totalPhotoCount >= 5) {
                                Toast.makeText(context, "Можно добавить не более 5 фотографий", Toast.LENGTH_SHORT).show()
                            } else {
                                try {
                                    val photoFile = File.createTempFile("sandstream-camera-", ".jpg", context.cacheDir)
                                    pendingCameraFile = photoFile
                                    val photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                                    cameraLauncher.launch(photoUri)
                                } catch (error: Exception) {
                                    pendingCameraFile?.delete()
                                    pendingCameraFile = null
                                    Toast.makeText(context, "Не удалось открыть камеру", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(13.dp),
                        enabled = totalPhotoCount < 5
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Камера", maxLines = 1)
                    }
                }
            }

            FormSection(title = "Материал и город", icon = { Icon(Icons.Outlined.Category, null) }) {
                SelectField(
                    label = "Материал *",
                    selectedText = viewModel.selectedMaterialType?.name,
                    options = viewModel.materialTypes,
                    optionText = { it.name },
                    onSelected = { viewModel.selectedMaterialType = it }
                )
                SelectField(
                    label = "Город или район *",
                    selectedText = viewModel.selectedCity?.name,
                    options = viewModel.cities,
                    optionText = { it.name },
                    onSelected = { viewModel.selectedCity = it }
                )
            }

            FormSection(title = "Количество и стоимость", icon = { Icon(Icons.Outlined.Payments, null) }) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PremiumField(
                        value = viewModel.quantity,
                        onValueChange = { viewModel.quantity = it },
                        label = "Количество",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                    SelectField(
                        label = "Единица",
                        selectedText = viewModel.quantityUnit.ifBlank { null },
                        options = listOf("м³", "т", "шт", "мешок", "рейс"),
                        optionText = { it },
                        onSelected = {
                            viewModel.quantityUnit = it
                            viewModel.priceUnit = "за $it"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                PremiumField(
                    value = viewModel.price,
                    onValueChange = { viewModel.price = it },
                    label = "Цена за единицу",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FormSection(title = "Местоположение", icon = { Icon(Icons.Outlined.LocationOn, null) }) {
                PremiumField(
                    value = viewModel.address,
                    onValueChange = { viewModel.address = it },
                    label = "Адрес / местоположение",
                    placeholder = "Укажите адрес или ориентир"
                )
                OutlinedButton(
                    onClick = {
                        val hasFineLocation = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasCoarseLocation = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasFineLocation || hasCoarseLocation) {
                            isGettingLocation = true
                            requestDeviceLocation(context, onLocationResult)
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(13.dp),
                    enabled = !isGettingLocation
                ) {
                    if (isGettingLocation) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Определяем местоположение…")
                    } else {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (viewModel.latitude != null && viewModel.longitude != null) "Обновить геопозицию" else "Использовать мою геопозицию")
                    }
                }
                if (viewModel.latitude != null && viewModel.longitude != null) {
                    Text(
                        text = "Точка выбрана: %.6f, %.6f".format(
                            java.util.Locale.US,
                            viewModel.latitude,
                            viewModel.longitude
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    TextButton(
                        onClick = { viewModel.clearListingLocation() },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Убрать геопозицию", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Text(
                        "Геопозиция не указана. Можно опубликовать объявление без неё.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FormSection(title = "Контактные данные", icon = { Icon(Icons.Outlined.Person, null) }) {
                PremiumField(
                    value = viewModel.contactName,
                    onValueChange = { viewModel.contactName = it },
                    label = "Контактное имя"
                )
                PremiumField(
                    value = viewModel.contactPhone,
                    onValueChange = { viewModel.contactPhone = it },
                    label = "Телефон",
                    placeholder = "+7 ...",
                    keyboardType = KeyboardType.Phone
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    pendingPhotoDelete?.let { deleteAction ->
        AlertDialog(
            onDismissRequest = { pendingPhotoDelete = null },
            title = { Text("Удалить фотографию?") },
            text = { Text("Фотография будет удалена из объявления после сохранения изменений.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteAction()
                        pendingPhotoDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPhotoDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    previewPhotos?.let { photos ->
        val pagerState = rememberPagerState(
            initialPage = previewInitialIndex.coerceIn(0, (photos.size - 1).coerceAtLeast(0)),
            pageCount = { photos.size }
        )
        Dialog(
            onDismissRequest = { previewPhotos = null },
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
                        model = photos[page],
                        contentDescription = "Фотография ${page + 1} из ${photos.size}",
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
                    if (photos.size > 1) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${photos.size}",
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
                        onClick = { previewPhotos = null },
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

@SuppressLint("MissingPermission")
private fun requestDeviceLocation(
    context: Context,
    onResult: (Location?) -> Unit
) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val hasFinePermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val providers = if (hasFinePermission) {
        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    } else {
        listOf(LocationManager.NETWORK_PROVIDER)
    }
    val provider = providers.firstOrNull { locationManager.isProviderEnabled(it) }

    if (provider == null) {
        onResult(null)
        return
    }

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            locationManager.getCurrentLocation(
                provider,
                null,
                ContextCompat.getMainExecutor(context),
                onResult
            )
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    locationManager.removeUpdates(this)
                    onResult(location)
                }
            }
            locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        }
    } catch (_: SecurityException) {
        onResult(null)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun <T> SelectField(
    label: String,
    selectedText: String?,
    options: List<T>,
    optionText: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedText ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Выберите") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionText(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    icon: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.secondary) { icon() }
                Spacer(Modifier.width(9.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}

class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rawDigits = text.text.filter { it.isDigit() }
        val formatted = buildString {
            if (rawDigits.isEmpty()) return@buildString
            val digits = if (rawDigits.startsWith("7") || rawDigits.startsWith("8")) rawDigits.substring(1) else rawDigits
            append("+7 (")
            for (i in digits.indices) {
                if (i == 3) append(") ")
                if (i == 6) append("-")
                if (i == 8) append("-")
                if (i < 10) append(digits[i])
            }
        }

        val numberOffsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val digits = text.text.take(offset).filter { it.isDigit() }
                val dCount = if (digits.startsWith("7") || digits.startsWith("8")) (digits.length - 1).coerceAtLeast(0) else digits.length
                if (dCount <= 0) return formatted.length.coerceAtMost(4)
                var transformed = 4
                if (dCount <= 3) transformed += dCount
                else if (dCount <= 6) transformed += dCount + 2
                else if (dCount <= 8) transformed += dCount + 3
                else transformed += dCount + 4
                return transformed.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return offset.coerceAtMost(text.text.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), numberOffsetTranslator)
    }
}

@Composable
private fun PremiumField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    placeholder: String = "",
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = if (keyboardType == KeyboardType.Phone) PhoneVisualTransformation() else VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
        minLines = minLines,
        singleLine = minLines == 1,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        )
    )
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun CreateListingScreenPreview() {
    SandStreamTheme {
        CreateListingScreen(
            viewModel = CreateListingViewModel(android.app.Application()),
            onBack = {}
        )
    }
}
