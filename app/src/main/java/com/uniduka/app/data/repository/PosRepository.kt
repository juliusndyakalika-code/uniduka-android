package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.PosTransactionRequest
import com.uniduka.app.data.api.models.Transaction

class PosRepository {

    private val api = ApiClient.service

    suspend fun createTransaction(request: PosTransactionRequest): Result<Transaction> {
        return try {
            val response = api.createTransaction(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Transaction failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
