package com.example.kasirsembako

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val supplierCode: String,
    val name: String,
    val phone: String,
    val address: String,
    val createdAt: Long = System.currentTimeMillis()
)
