package com.example.kasirsembako

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaction_items")
data class TransactionItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val productId: Int,
    val productCode: String,
    val productName: String,
    val qty: Int,
    val price: Double, // Harga Jual saat transaksi
    val costPrice: Double, // Harga Modal saat transaksi
    val subtotal: Double
)
