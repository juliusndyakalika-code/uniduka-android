package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.LoginData
import com.uniduka.app.data.api.models.LoginRequest
import com.uniduka.app.data.api.models.RefreshRequest
import com.uniduka.app.data.local.SessionManager

class AuthRepository(private val sessionManager: SessionManager) {

    private val api = ApiClient.service

    suspend fun login(email: String, password: String): Result<LoginData> {
        return try {
            val response = api.login(LoginRequest(email = email, password = password))
            if (response.success && response.data != null) {
                val data = response.data
                sessionManager.save(
                    accessToken = data.accessToken,
                    refreshToken = data.refreshToken,
                    userId = data.user.id,
                    userEmail = data.user.email,
                    userFullName = data.user.fullName,
                    userRole = data.user.role,
                    accountId = data.account.id,
                    accountPlan = data.account.plan,
                    daysRemaining = data.account.daysRemaining,
                    shopId = data.shopId
                )
                Result.success(data)
            } else {
                Result.failure(Exception(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshToken(): Result<String> {
        return try {
            val session = sessionManager.loadSession()
                ?: return Result.failure(Exception("No session found"))
            val response = api.refreshToken(RefreshRequest(session.refreshToken))
            if (response.success && response.data != null) {
                val newToken = response.data.accessToken
                sessionManager.save(
                    accessToken = newToken,
                    refreshToken = session.refreshToken,
                    userId = session.userId,
                    userEmail = session.userEmail,
                    userFullName = session.userFullName,
                    userRole = session.userRole,
                    accountId = "",
                    accountPlan = session.accountPlan,
                    daysRemaining = session.daysRemaining,
                    shopId = session.shopId
                )
                Result.success(newToken)
            } else {
                Result.failure(Exception(response.message ?: "Token refresh failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionManager.clear()
    }
}
