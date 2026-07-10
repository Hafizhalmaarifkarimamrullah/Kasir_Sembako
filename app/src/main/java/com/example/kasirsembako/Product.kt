package com.example.kasirsembako

data class Product(
    val id: Int,
    val productCode: String,
    val name: String,
    val imagePath: String? = null, // Path ke foto produk
    val stock: Int,
    val unit: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val isDeleted: Boolean = false
)
