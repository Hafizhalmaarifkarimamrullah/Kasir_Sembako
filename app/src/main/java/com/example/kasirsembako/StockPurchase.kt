package com.example.kasirsembako

data class StockPurchase(
    val id: Int,
    val purchaseCode: String,
    val supplierName: String,
    val date: String,
    val totalAmount: Double
)

data class StockPurchaseItem(
    val id: Int,
    val productName: String,
    val qty: Int,
    val costPrice: Double,
    val subtotal: Double
)
