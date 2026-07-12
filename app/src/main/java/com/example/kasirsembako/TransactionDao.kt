package com.example.kasirsembako

import androidx.room.*

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionWithItems(id: Long): TransactionWithItems?

    // Query untuk Dashboard (Hanya transaksi yang tidak dibatalkan/void)
    @Query("SELECT COUNT(*) FROM transactions WHERE date >= :startOfDay AND date <= :endOfDay AND isVoided = 0")
    suspend fun getTransactionCountToday(startOfDay: Long, endOfDay: Long): Int

    @Query("SELECT SUM(total) FROM transactions WHERE date >= :startOfDay AND date <= :endOfDay AND isVoided = 0")
    suspend fun getRevenueToday(startOfDay: Long, endOfDay: Long): Double?

    @Query("""
        SELECT SUM((ti.price - ti.costPrice) * ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :startOfDay AND t.date <= :endOfDay AND t.isVoided = 0
    """)
    suspend fun getProfitToday(startOfDay: Long, endOfDay: Long): Double?
}
