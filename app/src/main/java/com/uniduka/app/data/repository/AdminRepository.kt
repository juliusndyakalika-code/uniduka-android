package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.AppUser
import com.uniduka.app.data.api.models.Shop
import com.uniduka.app.data.api.models.ShopUpdateRequest

class AdminRepository {

    private val api = ApiClient.service

    suspend fun getUsers(): Result<List<AppUser>> {
        return try {
            val response = api.getUsers()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load users"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateShop(id: String, request: ShopUpdateRequest): Result<Shop> {
        return try {
            val response = api.updateShop(id, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to update shop"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
