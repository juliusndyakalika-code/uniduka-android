package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class DashboardStats(
    @SerializedName("todayRevenue") val todayRevenue: Double,
    @SerializedName("todayTransactions") val todayTransactions: Int,
    @SerializedName("totalProducts") val totalProducts: Int,
    @SerializedName("lowStockCount") val lowStockCount: Int,
    @SerializedName("totalCustomers") val totalCustomers: Int? = null
)

data class SalesReport(
    @SerializedName("period") val period: String,
    @SerializedName("totalRevenue") val totalRevenue: Double,
    @SerializedName("totalTransactions") val totalTransactions: Int,
    @SerializedName("averageOrderValue") val averageOrderValue: Double
)
