package com.example.kasirsembako

import androidx.room.*

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("""
        SELECT * FROM transactions 
        WHERE (transactionCode LIKE '%' || :query || '%') 
        AND (date >= :start AND date <= :end)
        ORDER BY date DESC
    """)
    suspend fun searchTransactions(query: String, start: Long, end: Long): List<TransactionEntity>

    @androidx.room.Transaction
    @Query("""
        SELECT * FROM transactions 
        WHERE (transactionCode LIKE '%' || :query || '%') 
        AND (date >= :start AND date <= :end)
        ORDER BY date DESC
    """)
    suspend fun searchTransactionsWithItems(query: String, start: Long, end: Long): List<TransactionWithItems>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionWithItems(id: Long): TransactionWithItems?

    @Query("""
        SELECT ti.*, p.imagePath 
        FROM transaction_items ti 
        LEFT JOIN products p ON ti.productId = p.id 
        WHERE ti.transactionId = :transactionId
    """)
    suspend fun getItemsWithImages(transactionId: Long): List<TransactionItemWithImage>

    @Query("SELECT COUNT(*) FROM transactions WHERE date >= :start AND date <= :end AND (isVoided = 0 OR isVoided IS NULL)")
    suspend fun getTransactionCount(start: Long, end: Long): Int?

    @Query("SELECT SUM(total) FROM transactions WHERE date >= :start AND date <= :end AND (isVoided = 0 OR isVoided IS NULL)")
    suspend fun getTotalRevenue(start: Long, end: Long): Double?

    @Query("""
        SELECT SUM((ti.price - ti.costPrice) * ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :start AND t.date <= :end AND (t.isVoided = 0 OR t.isVoided IS NULL)
    """)
    suspend fun getTotalProfit(start: Long, end: Long): Double?

    @Query("""
        SELECT SUM(ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :start AND t.date <= :end AND (t.isVoided = 0 OR t.isVoided IS NULL)
    """)
    suspend fun getTotalItemsSold(start: Long, end: Long): Int?

    @Query("""
        SELECT SUM(ti.costPrice * ti.qty) 
        FROM transaction_items ti 
        JOIN transactions t ON ti.transactionId = t.id 
        WHERE t.date >= :start AND t.date <= :end AND (t.isVoided = 0 OR t.isVoided IS NULL)
    """)
    suspend fun getTotalCostOfGoodsSold(start: Long, end: Long): Double?

    @Query("""
        SELECT 
            ti.productId, 
            ti.productName, 
            SUM(ti.qty) as totalQty, 
            SUM(ti.subtotal) as totalAmount,
            p.imagePath as imagePath
        FROM transaction_items ti
        JOIN transactions t ON ti.transactionId = t.id
        LEFT JOIN products p ON ti.productId = p.id
        WHERE t.date >= :start AND t.date <= :end AND (t.isVoided = 0 OR t.isVoided IS NULL)
        GROUP BY ti.productId
        ORDER BY totalQty DESC
        LIMIT 10
    """)
    suspend fun getTopSellingProducts(start: Long, end: Long): List<TopProduct>

    @Query("""
        SELECT 
            t.date as date, 
            SUM(t.total) as revenue,
            SUM((ti.price - ti.costPrice) * ti.qty) as profit
        FROM transactions t
        JOIN transaction_items ti ON ti.transactionId = t.id
        WHERE t.date >= :start AND t.date <= :end AND (t.isVoided = 0 OR t.isVoided IS NULL)
        GROUP BY strftime('%Y-%m-%d', t.date / 1000, 'unixepoch', 'localtime')
        ORDER BY t.date ASC
    """)
    suspend fun getDailyStats(start: Long, end: Long): List<DailyStats>

    @Query("""
        SELECT 
            strftime('%H', t.date / 1000, 'unixepoch', 'localtime') as hour, 
            COUNT(*) as count
        FROM transactions t
        WHERE t.date >= :start AND t.date <= :end AND (t.isVoided = 0 OR t.isVoided IS NULL)
        GROUP BY hour
        ORDER BY hour ASC
    """)
    suspend fun getPeakHours(start: Long, end: Long): List<PeakHour>
}

data class TransactionItemWithImage(
    @Embedded val item: TransactionItem,
    val imagePath: String?
)

data class TopProduct(
    val productId: Int,
    val productName: String,
    val totalQty: Int,
    val totalAmount: Double,
    val imagePath: String? = null
)

data class DailyStats(
    val date: Long,
    val revenue: Double,
    val profit: Double
)

data class PeakHour(
    val hour: String,
    val count: Int
)
