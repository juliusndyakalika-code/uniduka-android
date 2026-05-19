package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("totp") val totp: String? = null
)

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: T?,
    @SerializedName("message") val message: String?,
    @SerializedName("meta") val meta: Meta? = null
)

data class Meta(
    @SerializedName("total") val total: Int? = null,
    @SerializedName("page") val page: Int? = null,
    @SerializedName("limit") val limit: Int? = null
)

data class UserData(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("role") val role: String
)

data class AccountInfo(
    @SerializedName("id") val id: String,
    @SerializedName("legalName") val legalName: String,
    @SerializedName("plan") val plan: String,
    @SerializedName("subscriptionActive") val subscriptionActive: Boolean,
    @SerializedName("daysRemaining") val daysRemaining: Int? = null
)

data class LoginData(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("user") val user: UserData,
    @SerializedName("account") val account: AccountInfo,
    @SerializedName("shopId") val shopId: String? = null
)

data class RefreshRequest(
    @SerializedName("refreshToken") val refreshToken: String
)

data class RefreshData(
    @SerializedName("accessToken") val accessToken: String
)

data class SessionData(
    val token: String,
    val refreshToken: String,
    val userId: String,
    val userFullName: String,
    val userEmail: String,
    val userRole: String,
    val accountPlan: String,
    val daysRemaining: Int? = null,
    val shopId: String? = null
)
