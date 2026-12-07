package com.example.sandstream.data.repository

import com.example.sandstream.data.api.RetrofitClient
import com.example.sandstream.data.model.*

class SandStreamRepository {
    private val api = RetrofitClient.apiService

    suspend fun getListings(materialTypeId: Int? = null, cityId: Int? = null, search: String? = null): List<Listing> {
        return try {
            api.getListings(materialTypeId, cityId, search)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getListingDetail(id: String): Listing? {
        return try {
            api.getListingDetail(id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createListing(data: Map<String, Any>): Listing? {
        return try {
            api.createListing(data)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getMaterialTypes(): List<MaterialType> {
        return try {
            api.getMaterialTypes()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getCities(): List<City> {
        return try {
            api.getCities()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUserByTelegramId(telegramId: Long): TelegramUser? {
        return try {
            val users = api.getUserByTelegramId(telegramId)
            users.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun registerUser(data: Map<String, Any>): TelegramUser? {
        return try {
            api.registerUser(data)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getSubscriptions(telegramId: Long): List<Subscription> {
        return try {
            api.getSubscriptions(telegramId)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createSubscription(data: Map<String, Any>): Subscription? {
        return try {
            api.createSubscription(data)
        } catch (e: Exception) {
            null
        }
    }
}
