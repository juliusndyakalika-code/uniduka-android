package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.AwardPointsRequest
import com.uniduka.app.data.api.models.LoyaltyProgram
import com.uniduka.app.data.api.models.LoyaltyStats
import com.uniduka.app.data.api.models.RedeemPointsRequest

class LoyaltyRepository {

    private val api = ApiClient.service

    suspend fun getProgram(): Result<LoyaltyProgram> {
        return try {
            val response = api.getLoyaltyProgram()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load loyalty program"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStats(): Result<LoyaltyStats> {
        return try {
            val response = api.getLoyaltyStats()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load loyalty stats"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun awardPoints(customerId: String, points: Int, note: String?): Result<Unit> {
        return try {
            val response = api.awardPoints(AwardPointsRequest(customerId = customerId, points = points, note = note))
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "Failed to award points"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun redeemPoints(customerId: String, points: Int): Result<Unit> {
        return try {
            val response = api.redeemPoints(RedeemPointsRequest(customerId = customerId, points = points))
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "Failed to redeem points"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
