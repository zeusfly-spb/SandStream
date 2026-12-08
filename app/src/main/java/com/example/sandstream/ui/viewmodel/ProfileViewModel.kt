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

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    val telegramIdInput: String
        get() = emailInput.ifBlank { "123456789" }

    var currentUser by mutableStateOf<TelegramUser?>(null)
        private set
    var subscriptions by mutableStateOf<List<Subscription>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            isLoading = true
            val mockTelegramId = Math.abs(email.hashCode()).toLong()
            currentUser = repository.getUserByTelegramId(mockTelegramId)
            if (currentUser == null) {
                currentUser = repository.registerUser(
                    mapOf(
                        "telegram_id" to mockTelegramId,
                        "first_name" to email.substringBefore("@"),
                        "phone" to email,
                        "role" to "user"
                    )
                )
            }
            subscriptions = repository.getSubscriptions(mockTelegramId)
            isLoading = false
        }
    }

    fun logout() {
        currentUser = null
        subscriptions = emptyList()
        emailInput = ""
        passwordInput = ""
    }
}
