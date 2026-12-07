package com.example.sandstream.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.Subscription
import com.example.sandstream.data.model.TelegramUser
import com.example.sandstream.data.repository.SandStreamRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val repository = SandStreamRepository()

    var telegramIdInput by mutableStateOf("123456789")
    var currentUser by mutableStateOf<TelegramUser?>(null)
        private set
    var subscriptions by mutableStateOf<List<Subscription>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun loadUserAndSubscriptions(telegramId: Long) {
        viewModelScope.launch {
            isLoading = true
            currentUser = repository.getUserByTelegramId(telegramId)
            if (currentUser == null) {
                // Register or create basic user entry if not exists
                currentUser = repository.registerUser(
                    mapOf(
                        "telegram_id" to telegramId,
                        "first_name" to "User $telegramId",
                        "role" to "user"
                    )
                )
            }
            subscriptions = repository.getSubscriptions(telegramId)
            isLoading = false
        }
    }
}
