package com.example.kasirsembako

data class CartItem(
    val productId: Int,
    val productName: String,
    val imagePath: String? = null,
    var qty: Int,
    val sellingPrice: Double,
    var subtotal: Double
)
