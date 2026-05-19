package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.Product

class InventoryRepository {

    private val api = ApiClient.service

    suspend fun getProducts(
        search: String? = null,
        limit: Int = 50,
        activeOnly: Boolean = true
    ): Result<List<Product>> {
        return try {
            val response = api.getProducts(
                search = if (search.isNullOrBlank()) null else search,
                limit = limit,
                active = activeOnly
            )
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load products"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
