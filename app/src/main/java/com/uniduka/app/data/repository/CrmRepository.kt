package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.CreateCustomerRequest
import com.uniduka.app.data.api.models.Customer
import com.uniduka.app.data.api.models.CustomerHistoryItem

class CrmRepository {

    private val api = ApiClient.service

    suspend fun getCustomers(search: String? = null, limit: Int = 50): Result<List<Customer>> {
        return try {
            val response = api.getCustomers(search = search, limit = limit)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load customers"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCustomerHistory(customerId: String): Result<List<CustomerHistoryItem>> {
        return try {
            val response = api.getCustomerHistory(customerId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load history"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createCustomer(name: String, phone: String, email: String?): Result<Customer> {
        return try {
            val response = api.createCustomer(CreateCustomerRequest(name = name, phone = phone, email = email))
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to create customer"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
