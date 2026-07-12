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

    // Gunakan tipe data Nullable (? ) agar Room Build sukses tanpa error pemetaan tipe data
    @Query("SELECT COUNT(*) FROM transactions WHERE date >= :start AND date <= :end AND isVoided = 0")
    suspend fun getTransactionCount(start: Long, end: Long): Int?

    @Query("SELECT SUM(total) FROM transactions WHERE date >= :start AND date <= :end AND isVoided = 0")
    suspend fun getTotalRevenue(start: Long, end: Long): Double?

    @Query("""
        SELECT SUM((ti.price - ti.costPrice) * ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :start AND t.date <= :end AND t.isVoided = 0
    """)
    suspend fun getTotalProfit(start: Long, end: Long): Double?

    @Query("""
        SELECT SUM(ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :start AND t.date <= :end AND t.isVoided = 0
    """)
    suspend fun getTotalItemsSold(start: Long, end: Long): Int?

    @Query("""
        SELECT SUM(ti.costPrice * ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :start AND t.date <= :end AND t.isVoided = 0
    """)
    suspend fun getTotalCostOfGoodsSold(start: Long, end: Long): Double?

    @Query("""
        SELECT 
            t.date as date, 
            SUM(t.total) as revenue,
            SUM((ti.price - ti.costPrice) * ti.qty) as profit
        FROM transactions t
        JOIN transaction_items ti ON ti.transactionId = t.id
        WHERE t.date >= :since AND t.isVoided = 0
        GROUP BY strftime('%Y-%m-%d', t.date / 1000, 'unixepoch', 'localtime')
        ORDER BY t.date ASC
    """)
    suspend fun getDailyStats(since: Long): List<DailyStats>
}

data class DailyStats(
    val date: Long,
    val revenue: Double,
    val profit: Double
)
