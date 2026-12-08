package com.example.sandstream.data.repository

import com.example.sandstream.data.api.RetrofitClient
import com.example.sandstream.data.model.AuthResponse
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
    ): Result<AuthResponse> {
        return try {
            val response = api.register(
                RegistrationRequest(
                    email = email.trim(),
                    password = password,
                    first_name = firstName.trim(),
                    last_name = lastName.trim()
                )
            )
            tokenStorage.saveToken(response.token)
            Result.success(response)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getErrorMessage(exception: Throwable): String {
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
                    }.firstOrNull { it.isNotBlank() } ?: "Не удалось создать аккаунт."
                } catch (_: Exception) {
                    "Не удалось создать аккаунт. Код ошибки: ${exception.code()}."
                }
            }
            return "Не удалось создать аккаунт. Код ошибки: ${exception.code()}."
        }

        return when (exception) {
            is IOException -> "Не удалось связаться с сервером. Проверьте подключение."
            else -> "Произошла ошибка. Попробуйте ещё раз."
        }
    }
}
