package com.example.sandstream.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sandstream.data.model.Listing
import com.example.sandstream.data.model.Subscription
import com.example.sandstream.data.model.AuthUser
import com.example.sandstream.data.repository.AuthRepository
import com.example.sandstream.data.repository.SandStreamRepository
import com.example.sandstream.data.repository.TokenStorage
import kotlinx.coroutines.launch
import retrofit2.HttpException

private val AUTH_REJECTED_CODES = listOf(401, 403)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStorage = TokenStorage(application)
    private val authRepository = AuthRepository(tokenStorage)
    private val sandStreamRepository = SandStreamRepository()

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")
    var currentUser by mutableStateOf<AuthUser?>(null)
        private set
    var subscriptions by mutableStateOf<List<Subscription>>(emptyList())
        private set
    var myListings by mutableStateOf<List<Listing>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isSessionChecked by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        checkExistingSession()
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            if (authRepository.hasStoredToken()) {
                val result = authRepository.getCurrentUser()
                result.onSuccess { user ->
                    currentUser = user
                    refreshMyListings()
                }.onFailure { error ->
                    // Токен сбрасываем только если сервер его явно отверг.
                    // При обрыве сети сессия должна пережить перезапуск приложения.
                    if (error is HttpException && error.code() in AUTH_REJECTED_CODES) {
                        authRepository.clearLocalSession()
                    } else {
                        errorMessage = authRepository.getErrorMessage(error)
                    }
                }
            }
            isSessionChecked = true
        }
    }

    fun login(email: String, pass: String) {
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.login(email, pass)
            result.onSuccess { response ->
                passwordInput = ""
                currentUser = response.user
                refreshMyListings()
            }.onFailure { error ->
                errorMessage = authRepository.getErrorMessage(error)
            }
            isLoading = false
        }
    }

    fun setAuthenticated(user: AuthUser) {
        currentUser = user
        errorMessage = null
        passwordInput = ""
        refreshMyListings()
    }

    /** Reloads the user's own listings from the server (GET api/catalog/my-listings/). */
    fun refreshMyListings() {
        if (currentUser == null) return
        viewModelScope.launch {
            val token = tokenStorage.getToken()?.takeIf { it.isNotBlank() } ?: return@launch
            myListings = sandStreamRepository.getMyListings(token)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            currentUser = null
            subscriptions = emptyList()
            myListings = emptyList()
            emailInput = ""
            passwordInput = ""
        }
    }

    fun deleteListing(listingId: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val token = tokenStorage.getToken()
                if (token.isNullOrBlank()) {
                    onResult(false, "Требуется авторизация")
                    return@launch
                }
                com.example.sandstream.data.api.RetrofitClient.apiService.deleteListing("Token $token", listingId)
                myListings = myListings.filter { it.id != listingId }
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.localizedMessage ?: "Ошибка удаления объявления")
            }
        }
    }
}
