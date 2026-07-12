package com.example.kasirsembako

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_purchases")
data class StockPurchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseCode: String,
    val supplierId: Int,
    val supplierName: String,
    val date: Long,
    val totalAmount: Double,
    val notes: String? = null
)

@Entity(tableName = "stock_purchase_items")
data class StockPurchaseItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseId: Long,
    val productId: Int,
    val productCode: String,
    val productName: String,
    val qty: Int,
    val costPrice: Double,
    val subtotal: Double
)
