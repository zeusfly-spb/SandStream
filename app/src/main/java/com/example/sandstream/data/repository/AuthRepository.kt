package com.example.sandstream.data.repository

import com.example.sandstream.data.api.RetrofitClient
import com.example.sandstream.data.model.AuthResponse
import com.example.sandstream.data.model.AuthUser
import com.example.sandstream.data.model.CurrentUserResponse
import com.example.sandstream.data.model.LoginRequest
import com.example.sandstream.data.model.RegistrationRequest
import retrofit2.HttpException
import java.io.IOException
import org.json.JSONObject

class AuthRepository(
    private val tokenStorage: TokenStorage
) {
    private val api = RetrofitClient.apiService

    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): Result<AuthResponse> = runCatching {
        val response = api.register(
            RegistrationRequest(
                email = email.trim(),
                password = password,
                first_name = firstName.trim(),
                last_name = lastName.trim()
            )
        )
        tokenStorage.saveToken(response.token)
        response
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> = runCatching {
        val response = api.login(LoginRequest(email.trim(), password))
        tokenStorage.saveToken(response.token)
        response
    }

    suspend fun hasStoredToken(): Boolean = !tokenStorage.getToken().isNullOrBlank()

    suspend fun getCurrentUser(): Result<AuthUser> = runCatching {
        val token = tokenStorage.getToken()
            ?: throw IllegalStateException("Токен авторизации отсутствует.")
        api.getCurrentUser("Token $token").user
    }

    suspend fun logout() {
        val token = tokenStorage.getToken()
        try {
            if (!token.isNullOrBlank()) {
                api.logout("Token $token")
            }
        } catch (_: Exception) {
            // Local logout must still complete if the server is temporarily unavailable.
        } finally {
            tokenStorage.clearToken()
        }
    }

    suspend fun clearLocalSession() {
        tokenStorage.clearToken()
    }

    fun getErrorMessage(exception: Throwable): String {
        if (exception is HttpException) {
            val body = exception.response()?.errorBody()?.string()
            if (!body.isNullOrBlank()) {
                return try {
                    val json = JSONObject(body)
                    json.keys().asSequence().mapNotNull { key ->
                        val value = json.opt(key)
                        when (value) {
                            is org.json.JSONArray -> value.optString(0)
                            is String -> value
                            else -> null
                        }
                    }.firstOrNull { it.isNotBlank() } ?: "Не удалось выполнить запрос."
                } catch (_: Exception) {
                    "Ошибка сервера: ${exception.code()}."
                }
            }
            return "Ошибка сервера: ${exception.code()}."
        }

        return when (exception) {
            is IOException -> "Не удалось связаться с сервером. Проверьте подключение."
            else -> exception.message ?: "Произошла ошибка. Попробуйте ещё раз."
        }
    }
}
