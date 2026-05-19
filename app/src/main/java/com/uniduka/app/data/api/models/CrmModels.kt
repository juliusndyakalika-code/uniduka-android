package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class Customer(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("loyaltyPoints") val loyaltyPoints: Int = 0,
    @SerializedName("totalSpend") val totalSpend: Double = 0.0,
    @SerializedName("visitCount") val visitCount: Int = 0,
    @SerializedName("createdAt") val createdAt: String
)

data class CustomerHistoryItem(
    @SerializedName("id") val id: String,
    @SerializedName("receiptNo") val receiptNo: String,
    @SerializedName("total") val total: Double,
    @SerializedName("createdAt") val createdAt: String
)

data class CreateCustomerRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String? = null
)

data class Appointment(
    @SerializedName("id") val id: String,
    @SerializedName("customerName") val customerName: String?,
    @SerializedName("staffName") val staffName: String?,
    @SerializedName("serviceType") val serviceType: String,
    @SerializedName("scheduledAt") val scheduledAt: String,
    @SerializedName("durationMins") val durationMins: Int,
    @SerializedName("status") val status: String,
    @SerializedName("notes") val notes: String? = null
)
