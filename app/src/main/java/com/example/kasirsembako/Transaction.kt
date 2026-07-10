package com.example.kasirsembako

data class Transaction(
    val id: Int,
    val transactionCode: String,
    val date: String,
    val totalAmount: Double,
    val paymentType: String, // "Tunai" atau "Hutang"
    val cashierName: String,
    val isVoided: Boolean = false // Fitur Batal (Void) Transaksi
)
