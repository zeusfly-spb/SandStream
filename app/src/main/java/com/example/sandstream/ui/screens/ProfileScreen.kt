package com.example.sandstream.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sandstream.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль и подписки") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Авторизация по Telegram ID", style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = viewModel.telegramIdInput,
                    onValueChange = { viewModel.telegramIdInput = it },
                    label = { Text("Telegram ID") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(onClick = {
                    viewModel.telegramIdInput.toLongOrNull()?.let { id ->
                        viewModel.loadUserAndSubscriptions(id)
                    }
                }) {
                    Text("Войти")
                }
            }

            viewModel.currentUser?.let { user ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Имя: ${user.first_name ?: "Не указано"}", style = MaterialTheme.typography.titleMedium)
                        Text("Telegram ID: ${user.telegram_id}")
                        Text("Роль: ${user.role}")
                        Text("Телефон: ${user.phone.takeIf { !it.isNullOrBlank() } ?: "Не указан"}")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Мои подписки на уведомления", style = MaterialTheme.typography.titleMedium)

                if (viewModel.subscriptions.isEmpty()) {
                    Text("У вас нет активных подписок. Вы можете подписаться на материалы через Telegram-бота @sand_stream_bot.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(viewModel.subscriptions) { sub ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Материал: ${sub.material_type?.name ?: "Все"}")
                                    Text("Город: ${sub.city?.name ?: "Все"}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
