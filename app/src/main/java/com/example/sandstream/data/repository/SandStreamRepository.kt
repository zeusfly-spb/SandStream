package com.example.sandstream.data.repository

import com.example.sandstream.data.api.RetrofitClient
import com.example.sandstream.data.model.*
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Runs a network call and returns [fallback] on failure.
 * CancellationException is always rethrown, otherwise a cancelled coroutine
 * would keep running and overwrite fresher data.
 */
private suspend inline fun <T> safeCall(fallback: T, block: () -> T): T =
    try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        fallback
    }

class SandStreamRepository {
    private val api = RetrofitClient.apiService

    suspend fun getListings(
        materialTypeId: Int? = null,
        cityId: Int? = null,
        search: String? = null
    ): List<Listing> = safeCall(emptyList()) { api.getListings(materialTypeId, cityId, search) }

    suspend fun getListingDetail(id: String): Listing? = safeCall(null) { api.getListingDetail(id) }

    /** Listings owned by the authenticated user (server filters by app_user). */
    suspend fun getMyListings(token: String): List<Listing> =
        safeCall(emptyList()) { api.getMyListings("Token $token") }

    suspend fun createListing(
        data: Map<String, String>,
        token: String,
        photos: List<MultipartBody.Part>
    ): Listing {
        val formData = data.mapValues { (_, value) ->
            value.toRequestBody("text/plain".toMediaType())
        }
        return api.createListing("Token $token", formData, photos)
    }

    suspend fun updateListing(token: String, id: String, body: Map<String, Any?>): Listing =
        api.updateListing("Token $token", id, body)

    suspend fun addListingPhotos(
        token: String,
        id: String,
        photos: List<MultipartBody.Part>
    ): Listing = api.addListingPhotos("Token $token", id, photos)

    suspend fun deleteListingPhoto(token: String, id: String, photoId: String) =
        api.deleteListingPhoto("Token $token", id, photoId)

    suspend fun getMaterialTypes(): List<MaterialType> = safeCall(emptyList()) { api.getMaterialTypes() }

    suspend fun getCities(): List<City> = safeCall(emptyList()) { api.getCities() }

    suspend fun getUserByTelegramId(telegramId: Long): TelegramUser? =
        safeCall(null) { api.getUserByTelegramId(telegramId).firstOrNull() }

    suspend fun registerUser(data: Map<String, Any>): TelegramUser? =
        safeCall(null) { api.registerUser(data) }

    suspend fun getSubscriptions(telegramId: Long): List<Subscription> =
        safeCall(emptyList()) { api.getSubscriptions(telegramId) }

    suspend fun createSubscription(data: Map<String, Any>): Subscription? =
        safeCall(null) { api.createSubscription(data) }
}