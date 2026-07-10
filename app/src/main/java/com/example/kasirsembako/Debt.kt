package com.example.kasirsembako

data class Debt(
    val id: Int,
    val customerName: String,
    val amount: Double,
    val dueDate: String,
    val status: String // "Belum Lunas" atau "Lunas"
)
