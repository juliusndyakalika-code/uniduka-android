package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class InventoryReportItem(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("stock") val stock: Double,
    @SerializedName("unit") val unit: String,
    @SerializedName("reorderPoint") val reorderPoint: Double,
    @SerializedName("costValue") val costValue: Double
)

data class InventoryReport(
    @SerializedName("totalSKUs") val totalSKUs: Int,
    @SerializedName("totalValue") val totalValue: Double,
    @SerializedName("lowStockCount") val lowStockCount: Int,
    @SerializedName("outOfStockCount") val outOfStockCount: Int,
    @SerializedName("items") val items: List<InventoryReportItem>?
)

data class StaffReportEntry(
    @SerializedName("userId") val userId: String,
    @SerializedName("name") val name: String,
    @SerializedName("transactions") val transactions: Int,
    @SerializedName("revenue") val revenue: Double
)

data class StaffReport(
    @SerializedName("period") val period: String,
    @SerializedName("entries") val entries: List<StaffReportEntry>?
)

data class SalesReportDay(
    @SerializedName("date") val date: String,
    @SerializedName("revenue") val revenue: Double,
    @SerializedName("transactions") val transactions: Int
)

data class SalesReportFull(
    @SerializedName("period") val period: String,
    @SerializedName("totalRevenue") val totalRevenue: Double,
    @SerializedName("totalTransactions") val totalTransactions: Int,
    @SerializedName("averageOrderValue") val averageOrderValue: Double,
    @SerializedName("daily") val daily: List<SalesReportDay>? = null
)
