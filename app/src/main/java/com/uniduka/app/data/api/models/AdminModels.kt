package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class AppUser(
    @SerializedName("id") val id: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("isActive") val isActive: Boolean,
    @SerializedName("createdAt") val createdAt: String
)

data class ShopUpdateRequest(
    @SerializedName("tradingName") val tradingName: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("tin") val tin: String?,
    @SerializedName("vrn") val vrn: String?
)
