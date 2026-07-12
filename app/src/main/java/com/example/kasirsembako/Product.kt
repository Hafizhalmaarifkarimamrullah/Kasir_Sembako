package com.example.kasirsembako

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productCode: String,
    val name: String,
    val category: String = "Umum", // Tambahkan kategori
    val imagePath: String? = null, // Path ke foto produk
    val stock: Int,
    val unit: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val isDeleted: Boolean = false
)
