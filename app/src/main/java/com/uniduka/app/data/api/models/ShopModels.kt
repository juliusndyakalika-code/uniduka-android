package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class Shop(
    @SerializedName("id") val id: String,
    @SerializedName("tradingName") val tradingName: String,
    @SerializedName("legalName") val legalName: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("addressLine1") val addressLine1: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("businessType") val businessType: String,
    @SerializedName("taxMode") val taxMode: String,
    @SerializedName("tin") val tin: String? = null,
    @SerializedName("vrn") val vrn: String? = null,
    @SerializedName("isActive") val isActive: Boolean
)
