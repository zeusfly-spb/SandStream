package com.example.sandstream.data.model

data class TelegramUser(
    val id: Long,
    val telegram_id: Long,
    val username: String?,
    val first_name: String?,
    val last_name: String?,
    val phone: String?,
    val role: String?,
    val is_blocked: Boolean,
    val created_at: String?
)

data class MaterialType(
    val id: Int,
    val name: String,
    val slug: String,
    val is_active: Boolean
)

data class City(
    val id: Int,
    val name: String,
    val region: String,
    val latitude: Double?,
    val longitude: Double?,
    val is_active: Boolean
)

data class ListingPhoto(
    val id: String,
    val image: String,
    val position: Int
)

data class Listing(
    val id: String,
    val seller: TelegramUser?,
    val material_type: MaterialType?,
    val city: City?,
    val material_raw: String?,
    val city_raw: String?,
    val title: String,
    val description: String?,
    val price: Double?,
    val price_unit: String?,
    val quantity: Double?,
    val quantity_unit: String?,
    val contact_name: String?,
    val contact_phone: String?,
    val address: String?,
    val status: String,
    val photos: List<ListingPhoto>?,
    val created_at: String?,
    val published_at: String?,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class Subscription(
    val id: Int,
    val subscriber: Long,
    val material_type: MaterialType?,
    val city: City?,
    val is_active: Boolean
)
