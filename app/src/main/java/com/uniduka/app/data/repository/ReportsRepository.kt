package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.InventoryReport
import com.uniduka.app.data.api.models.SalesReportFull
import com.uniduka.app.data.api.models.StaffReport

class ReportsRepository {

    private val api = ApiClient.service

    suspend fun getSalesReport(period: String): Result<SalesReportFull> {
        return try {
            val response = api.getSalesReportFull(period = period)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load sales report"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getInventoryReport(period: String = "month"): Result<InventoryReport> {
        return try {
            val response = api.getInventoryReport(period = period)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load inventory report"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStaffReport(period: String = "month"): Result<StaffReport> {
        return try {
            val response = api.getStaffReport(period = period)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load staff report"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
