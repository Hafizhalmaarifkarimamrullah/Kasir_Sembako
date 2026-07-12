package com.example.kasirsembako

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customer_debts")
data class Debt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val debtCode: String,
    val customerName: String,
    val transactionId: Long? = null,
    val totalDebt: Double,
    val paidAmount: Double = 0.0,
    val remainingDebt: Double,
    val dueDate: Long? = null,
    val status: String = "Belum Lunas", // "Belum Lunas" atau "Lunas"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
