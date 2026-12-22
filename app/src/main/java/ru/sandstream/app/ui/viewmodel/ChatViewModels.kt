package ru.sandstream.app.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ru.sandstream.app.data.api.ChatWebSocketClient
import ru.sandstream.app.data.model.ChatConversation
import ru.sandstream.app.data.model.ChatMessage
import ru.sandstream.app.data.repository.AuthRepository
import ru.sandstream.app.data.repository.SandStreamRepository
import ru.sandstream.app.data.repository.TokenStorage
import kotlinx.coroutines.launch

class ChatListViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStorage = TokenStorage(application)
    private val authRepository = AuthRepository(tokenStorage)
    private val repository = SandStreamRepository()

    var conversations by mutableStateOf<List<ChatConversation>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun refresh() {
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val token = tokenStorage.getToken()
            if (token.isNullOrBlank()) {
                errorMessage = "Для просмотра сообщений необходимо войти в аккаунт."
            } else {
                conversations = repository.getConversations(token)
            }
            isLoading = false
        }
    }

    fun openListingConversation(
        listingId: String,
        onOpened: (ChatConversation) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            errorMessage = null
            try {
                val token = tokenStorage.getToken()
                if (token.isNullOrBlank()) {
                    errorMessage = "Для отправки сообщения необходимо войти в аккаунт."
                    onError(errorMessage!!)
                    return@launch
                }
                val conversation = repository.openListingConversation(token, listingId)
                onOpened(conversation)
            } catch (error: Exception) {
                errorMessage = authRepository.getErrorMessage(error)
                onError(errorMessage!!)
            }
        }
    }
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStorage = TokenStorage(application)
    private val authRepository = AuthRepository(tokenStorage)
    private val repository = SandStreamRepository()
    private val webSocketClient = ChatWebSocketClient()

    var isRealtimeConnected by mutableStateOf(false)
        private set
    var messages by mutableStateOf<List<ChatMessage>>(emptyList())
        private set
    var messageInput by mutableStateOf("")
    var isLoading by mutableStateOf(false)
        private set
    var isSending by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var loadedConversationId: Int? = null

    fun load(conversationId: Int) {
        if (loadedConversationId == conversationId || isLoading) return
        webSocketClient.close()
        isRealtimeConnected = false
        messages = emptyList()
        loadedConversationId = conversationId
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val token = tokenStorage.getToken()
                if (token.isNullOrBlank()) {
                    errorMessage = "Сессия завершена. Войдите в аккаунт снова."
                    return@launch
                }
                messages = repository.getConversationMessages(token, conversationId)
                repository.markConversationRead(token, conversationId)
                webSocketClient.connect(
                    conversationId = conversationId,
                    token = token,
                    onMessage = { incoming ->
                        viewModelScope.launch {
                            messages = (messages + incoming)
                                .distinctBy { it.id }
                                .sortedBy { it.created_at }
                            repository.markConversationRead(token, conversationId)
                        }
                    },
                    onStateChanged = { connected ->
                        viewModelScope.launch { isRealtimeConnected = connected }
                    }
                )
            } catch (error: Exception) {
                loadedConversationId = null
                errorMessage = authRepository.getErrorMessage(error)
            } finally {
                isLoading = false
            }
        }
    }

    override fun onCleared() {
        webSocketClient.close()
        super.onCleared()
    }

    fun send(conversationId: Int) {
        val text = messageInput.trim()
        if (text.isEmpty() || isSending) return
        viewModelScope.launch {
            isSending = true
            errorMessage = null
            try {
                val token = tokenStorage.getToken()
                if (token.isNullOrBlank()) {
                    errorMessage = "Сессия завершена. Войдите в аккаунт снова."
                    return@launch
                }
                val sent = repository.sendConversationMessage(token, conversationId, text)
                messages = (messages + sent).distinctBy { it.id }.sortedBy { it.created_at }
                messageInput = ""
            } catch (error: Exception) {
                errorMessage = authRepository.getErrorMessage(error)
            } finally {
                isSending = false
            }
        }
    }
}
