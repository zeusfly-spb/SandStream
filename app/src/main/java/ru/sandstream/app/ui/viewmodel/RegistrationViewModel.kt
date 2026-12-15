package ru.sandstream.app.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ru.sandstream.app.data.model.AuthUser
import ru.sandstream.app.data.repository.AuthRepository
import ru.sandstream.app.data.repository.TokenStorage
import kotlinx.coroutines.launch

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(TokenStorage(application))

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        onSuccess: (AuthUser) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = repository.register(firstName, lastName, email, password)
            result.onSuccess { response ->
                onSuccess(response.user)
            }.onFailure { error ->
                errorMessage = repository.getErrorMessage(error)
            }

            isLoading = false
        }
    }

    fun clearMessages() {
        errorMessage = null
    }
}
