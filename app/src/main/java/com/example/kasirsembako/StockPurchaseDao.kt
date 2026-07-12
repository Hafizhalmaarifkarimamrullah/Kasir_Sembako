package com.example.kasirsembako

import androidx.room.*

@Dao
interface StockPurchaseDao {
    @Query("SELECT * FROM stock_purchases ORDER BY date DESC")
    suspend fun getAll(): List<StockPurchase>

    @Query("SELECT * FROM stock_purchases WHERE id = :id")
    suspend fun getById(id: Long): StockPurchase?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(purchase: StockPurchase): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<StockPurchaseItem>)

    @Query("SELECT * FROM stock_purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getItemsForPurchase(purchaseId: Long): List<StockPurchaseItem>

    @androidx.room.Transaction
    @Query("SELECT * FROM stock_purchases WHERE id = :id")
    suspend fun getPurchaseWithItems(id: Long): StockPurchaseWithItems?

    @Query("SELECT SUM(totalAmount) FROM stock_purchases WHERE date >= :start AND date <= :end")
    suspend fun getTotalPurchaseAmount(start: Long, end: Long): Double?
}

data class StockPurchaseWithItems(
    @Embedded val purchase: StockPurchase,
    @Relation(
        parentColumn = "id",
        entityColumn = "purchaseId"
    )
    val items: List<StockPurchaseItem>
)
