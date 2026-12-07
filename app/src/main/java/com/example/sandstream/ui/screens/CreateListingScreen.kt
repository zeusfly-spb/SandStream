package com.example.sandstream.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sandstream.ui.viewmodel.CreateListingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(
    viewModel: CreateListingViewModel,
    telegramId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новое объявление") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = viewModel.title,
                onValueChange = { viewModel.title = it },
                label = { Text("Заголовок объявления *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.description,
                onValueChange = { viewModel.description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = viewModel.price,
                    onValueChange = { viewModel.price = it },
                    label = { Text("Цена") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = viewModel.priceUnit,
                    onValueChange = { viewModel.priceUnit = it },
                    label = { Text("Ед. цены") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = viewModel.quantity,
                    onValueChange = { viewModel.quantity = it },
                    label = { Text("Количество") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = viewModel.quantityUnit,
                    onValueChange = { viewModel.quantityUnit = it },
                    label = { Text("Ед. изм.") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = viewModel.contactName,
                onValueChange = { viewModel.contactName = it },
                label = { Text("Контактное имя") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.contactPhone,
                onValueChange = { viewModel.contactPhone = it },
                label = { Text("Телефон") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.address,
                onValueChange = { viewModel.address = it },
                label = { Text("Адрес / Местоположение") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (viewModel.title.isBlank()) {
                        Toast.makeText(context, "Введите заголовок", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    viewModel.submitListing(telegramId) { success ->
                        if (success) {
                            Toast.makeText(context, "Объявление успешно опубликовано!", Toast.LENGTH_LONG).show()
                            onBack()
                        } else {
                            Toast.makeText(context, "Ошибка публикации", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isSubmitting
            ) {
                Text(if (viewModel.isSubmitting) "Публикация..." else "Опубликовать")
            }
        }
    }
}
