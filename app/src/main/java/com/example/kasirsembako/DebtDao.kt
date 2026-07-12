package com.example.kasirsembako

import androidx.room.*

@Dao
interface DebtDao {
    @Query("SELECT * FROM customer_debts ORDER BY createdAt DESC")
    suspend fun getAll(): List<Debt>

    @Query("SELECT * FROM customer_debts WHERE id = :id")
    suspend fun getById(id: Int): Debt?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(debt: Debt): Long

    @Update
    suspend fun update(debt: Debt)

    @Delete
    suspend fun delete(debt: Debt)

    @Query("SELECT SUM(remainingDebt) FROM customer_debts WHERE status = 'Belum Lunas'")
    suspend fun getTotalUnpaidDebt(): Double?
}
