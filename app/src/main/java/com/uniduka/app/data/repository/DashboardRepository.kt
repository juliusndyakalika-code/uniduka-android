package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.DashboardStats

class DashboardRepository {

    private val api = ApiClient.service

    suspend fun getStats(): Result<DashboardStats> {
        return try {
            val response = api.getDashboardStats()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load dashboard stats"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
