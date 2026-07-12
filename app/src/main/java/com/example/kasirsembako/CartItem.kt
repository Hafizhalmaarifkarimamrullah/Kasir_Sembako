package com.example.kasirsembako

data class CartItem(
    val productId: Int,
    val productCode: String,
    val productName: String,
    val imagePath: String? = null,
    var qty: Int,
    val sellingPrice: Double,
    val costPrice: Double,
    var subtotal: Double
)
