package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("sku") val sku: String,
    @SerializedName("barcode") val barcode: String? = null,
    @SerializedName("sellingPrice") val sellingPrice: Double,
    @SerializedName("costPrice") val costPrice: Double? = null,
    @SerializedName("unit") val unit: String,
    @SerializedName("stock") val stock: Double,
    @SerializedName("reorderPoint") val reorderPoint: Double,
    @SerializedName("category") val category: String? = null,
    @SerializedName("type") val type: String,
    @SerializedName("isActive") val isActive: Boolean
)
