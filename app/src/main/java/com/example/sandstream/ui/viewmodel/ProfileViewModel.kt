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

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository(TokenStorage(application))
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

    val telegramIdInput: String
        get() = emailInput.ifBlank { "123456789" }

    init {
        checkExistingSession()
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            if (authRepository.hasStoredToken()) {
                val result = authRepository.getCurrentUser()
                result.onSuccess { user ->
                    currentUser = user
                    fetchUserData(user.id.toLong())
                }.onFailure {
                    authRepository.clearLocalSession()
                }
            }
            isSessionChecked = true
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.login(email, pass)
            result.onSuccess { response ->
                currentUser = response.user
                fetchUserData(response.user.id.toLong())
            }.onFailure { error ->
                errorMessage = authRepository.getErrorMessage(error)
            }
            isLoading = false
        }
    }

    fun setAuthenticated(user: AuthUser) {
        currentUser = user
        fetchUserData(user.id.toLong())
    }

    private fun fetchUserData(userId: Long) {
        viewModelScope.launch {
            try {
                subscriptions = sandStreamRepository.getSubscriptions(userId)
            } catch (_: Exception) {
                subscriptions = emptyList()
            }
            try {
                val allListings = sandStreamRepository.getListings()
                currentUser?.let { user ->
                    myListings = allListings.filter { listing ->
                        listing.seller?.id == user.id.toLong() || listing.seller?.telegram_id == user.id.toLong()
                    }
                }
            } catch (_: Exception) {
                myListings = emptyList()
            }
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
                val token = TokenStorage(getApplication()).getToken()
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
