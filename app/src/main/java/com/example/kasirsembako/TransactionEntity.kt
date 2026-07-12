package com.example.kasirsembako

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionCode: String,
    val date: Long,
    val total: Double,
    val payment: Double,
    val discount: Double,
    val isVoided: Boolean = false,
    val voidedAt: Long? = null
)
