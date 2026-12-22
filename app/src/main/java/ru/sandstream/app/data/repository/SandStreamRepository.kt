package ru.sandstream.app.data.repository

import ru.sandstream.app.data.api.RetrofitClient
import ru.sandstream.app.data.model.*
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

    // Messaging: read operations return safe empty fallbacks, while user actions
    // (open/send/read) propagate HTTP errors so the ViewModel can show them.
    suspend fun getConversations(token: String): List<ChatConversation> =
        safeCall(emptyList()) { api.getConversations("Token $token") }

    suspend fun openListingConversation(token: String, listingId: String): ChatConversation =
        api.openListingConversation("Token $token", listingId)

    suspend fun getConversationMessages(
        token: String,
        conversationId: Int,
        before: String? = null,
        limit: Int = 50
    ): List<ChatMessage> = safeCall(emptyList()) {
        api.getConversationMessages("Token $token", conversationId, before, limit)
    }

    suspend fun sendConversationMessage(
        token: String,
        conversationId: Int,
        text: String
    ): ChatMessage = api.sendConversationMessage(
        "Token $token",
        conversationId,
        mapOf("text" to text)
    )

    suspend fun markConversationRead(
        token: String,
        conversationId: Int
    ): ChatReadReceipt = api.markConversationRead("Token $token", conversationId)
}