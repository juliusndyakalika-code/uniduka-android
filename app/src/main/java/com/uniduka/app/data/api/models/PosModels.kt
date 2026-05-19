package com.uniduka.app.data.api.models

import com.google.gson.annotations.SerializedName

data class CartItem(
    val product: Product,
    val qty: Int,
    val discountPct: Double = 0.0
)

data class PosItem(
    @SerializedName("productId") val productId: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unitPrice") val unitPrice: Double,
    @SerializedName("discountPct") val discountPct: Double,
    @SerializedName("unitLabel") val unitLabel: String
)

data class PosPayment(
    @SerializedName("method") val method: String,
    @SerializedName("amount") val amount: Double
)

data class PosTransactionRequest(
    @SerializedName("items") val items: List<PosItem>,
    @SerializedName("payments") val payments: List<PosPayment>,
    @SerializedName("discountAmount") val discountAmount: Double,
    @SerializedName("cashReceived") val cashReceived: Double? = null,
    @SerializedName("customerTin") val customerTin: String? = null
)

data class Transaction(
    @SerializedName("id") val id: String,
    @SerializedName("receiptNo") val receiptNo: String,
    @SerializedName("total") val total: Double,
    @SerializedName("subtotal") val subtotal: Double,
    @SerializedName("discountAmount") val discountAmount: Double,
    @SerializedName("status") val status: String,
    @SerializedName("createdAt") val createdAt: String
)
