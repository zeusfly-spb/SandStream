package ru.sandstream.app.data.api

import ru.sandstream.app.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface SandStreamApiService {
    @POST("api/accounts/register/")
    suspend fun register(@Body request: RegistrationRequest): AuthResponse

    @POST("api/accounts/login/")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("api/accounts/me/")
    suspend fun getCurrentUser(@Header("Authorization") authorization: String): CurrentUserResponse

    @POST("api/accounts/logout/")
    suspend fun logout(@Header("Authorization") authorization: String)

    @GET("api/catalog/listings/")
    suspend fun getListings(
        @Query("material_type") materialTypeId: Int? = null,
        @Query("city") cityId: Int? = null,
        @Query("search") search: String? = null
    ): List<Listing>

    @GET("api/catalog/listings/{id}/")
    suspend fun getListingDetail(@Path("id") id: String): Listing

    @GET("api/catalog/my-listings/")
    suspend fun getMyListings(@Header("Authorization") authorization: String): List<Listing>

    @Multipart
    @POST("api/catalog/listings/")
    suspend fun createListing(
        @Header("Authorization") authorization: String,
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photos: List<MultipartBody.Part>
    ): Listing

    @PATCH("api/catalog/listings/{id}/")
    suspend fun updateListing(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): Listing

    @Multipart
    @POST("api/catalog/listings/{id}/photos/")
    suspend fun addListingPhotos(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Part photos: List<MultipartBody.Part>
    ): Listing

    @DELETE("api/catalog/listings/{id}/photos/{photoId}/")
    suspend fun deleteListingPhoto(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Path("photoId") photoId: String
    )

    @DELETE("api/catalog/listings/{id}/")
    suspend fun deleteListing(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    )

    @GET("api/catalog/materials/")
    suspend fun getMaterialTypes(): List<MaterialType>

    @GET("api/catalog/cities/")
    suspend fun getCities(): List<City>

    @GET("api/accounts/users/")
    suspend fun getUserByTelegramId(@Query("telegram_id") telegramId: Long): List<TelegramUser>

    @POST("api/accounts/users/")
    suspend fun registerUser(@Body user: Map<String, @JvmSuppressWildcards Any>): TelegramUser

    @GET("api/catalog/subscriptions/")
    suspend fun getSubscriptions(@Query("telegram_id") telegramId: Long): List<Subscription>

    @POST("api/catalog/subscriptions/")
    suspend fun createSubscription(@Body subscription: Map<String, @JvmSuppressWildcards Any>): Subscription

    // Push registration and messaging API (Knox token authentication).
    @POST("api/messaging/devices/")
    suspend fun registerPushDevice(
        @Header("Authorization") authorization: String,
        @Body request: PushDeviceRequest
    ): Map<String, Boolean>

    @DELETE("api/messaging/devices/")
    suspend fun unregisterPushDevice(
        @Header("Authorization") authorization: String,
        @Body request: PushDeviceRequest
    ): Map<String, Boolean>

    @GET("api/messaging/conversations/")
    suspend fun getConversations(
        @Header("Authorization") authorization: String
    ): List<ChatConversation>

    @POST("api/messaging/listings/{listingId}/conversation/")
    suspend fun openListingConversation(
        @Header("Authorization") authorization: String,
        @Path("listingId") listingId: String
    ): ChatConversation

    @GET("api/messaging/conversations/{conversationId}/messages/")
    suspend fun getConversationMessages(
        @Header("Authorization") authorization: String,
        @Path("conversationId") conversationId: Int,
        @Query("before") before: String? = null,
        @Query("limit") limit: Int = 50
    ): List<ChatMessage>

    @POST("api/messaging/conversations/{conversationId}/messages/")
    suspend fun sendConversationMessage(
        @Header("Authorization") authorization: String,
        @Path("conversationId") conversationId: Int,
        @Body body: Map<String, @JvmSuppressWildcards String>
    ): ChatMessage

    @POST("api/messaging/conversations/{conversationId}/read/")
    suspend fun markConversationRead(
        @Header("Authorization") authorization: String,
        @Path("conversationId") conversationId: Int
    ): ChatReadReceipt
}
