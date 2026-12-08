package com.example.sandstream.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.AuthUser
import com.example.sandstream.data.model.Subscription
import com.example.sandstream.data.repository.AuthRepository
import com.example.sandstream.data.repository.TokenStorage
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(TokenStorage(application))

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    // Legacy placeholder used by the listing flow until it is migrated to authenticated ownership.
    val telegramIdInput: String
        get() = emailInput.ifBlank { "123456789" }

    var currentUser by mutableStateOf<AuthUser?>(null)
        private set
    val subscriptions: List<Subscription> = emptyList()
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isSessionChecked by mutableStateOf(false)
        private set

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            if (!repository.hasStoredToken()) {
                isSessionChecked = true
                return@launch
            }

            val result = repository.getCurrentUser()
            if (result.isSuccess) {
                val user = result.getOrThrow()
                currentUser = user
                emailInput = user.email
            } else {
                currentUser = null
                val error = result.exceptionOrNull()
                if (error is HttpException && error.code() in listOf(401, 403)) {
                    repository.clearLocalSession()
                }
                errorMessage = error?.let { repository.getErrorMessage(it) }
            }
            isSessionChecked = true
        }
    }

    fun setAuthenticated(user: AuthUser) {
        currentUser = user
        emailInput = user.email
        passwordInput = ""
        errorMessage = null
    }

    fun login(email: String, password: String) {
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = repository.login(email, password)
            result.onSuccess { response ->
                setAuthenticated(response.user)
            }.onFailure { error ->
                errorMessage = repository.getErrorMessage(error)
            }
            isLoading = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            isLoading = true
            try {
                repository.logout()
            } finally {
                currentUser = null
                emailInput = ""
                passwordInput = ""
                errorMessage = null
                isLoading = false
            }
        }
    }
}
