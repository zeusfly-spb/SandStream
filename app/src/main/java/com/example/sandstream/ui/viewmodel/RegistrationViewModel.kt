package com.example.sandstream.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.repository.AuthRepository
import com.example.sandstream.data.repository.TokenStorage
import kotlinx.coroutines.launch

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(TokenStorage(application))

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set

    fun register(firstName: String, lastName: String, email: String, password: String) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.register(firstName, lastName, email, password)
            result.onSuccess {
                successMessage = "Аккаунт успешно создан. Токен доступа сохранён."
            }.onFailure { error ->
                errorMessage = repository.getErrorMessage(error)
            }

            isLoading = false
        }
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }
}
