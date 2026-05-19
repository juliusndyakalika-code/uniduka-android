package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class LoyaltyProgram(
    @SerializedName("id") val id: String?,
    @SerializedName("pointsPerUnit") val pointsPerUnit: Double,
    @SerializedName("redemptionRate") val redemptionRate: Double,
    @SerializedName("minimumRedemption") val minimumRedemption: Int,
    @SerializedName("isActive") val isActive: Boolean
)

data class LoyaltyStats(
    @SerializedName("enrolled") val enrolled: Int,
    @SerializedName("totalPoints") val totalPoints: Long,
    @SerializedName("redemptions") val redemptions: Int
)

data class AwardPointsRequest(
    @SerializedName("customerId") val customerId: String,
    @SerializedName("points") val points: Int,
    @SerializedName("note") val note: String? = null
)

data class RedeemPointsRequest(
    @SerializedName("customerId") val customerId: String,
    @SerializedName("points") val points: Int
)
