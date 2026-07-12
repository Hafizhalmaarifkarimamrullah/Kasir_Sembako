package com.example.kasirsembako

import androidx.room.withTransaction

class StockPurchaseRepository(private val db: AppDatabase) {

    suspend fun getAll() = db.stockPurchaseDao().getAll()

    suspend fun saveStockPurchase(purchase: StockPurchase, items: List<StockPurchaseItem>) {
        db.withTransaction {
            val purchaseId = db.stockPurchaseDao().insert(purchase)
            val itemsToInsert = items.map { it.copy(purchaseId = purchaseId) }
            db.stockPurchaseDao().insertItems(itemsToInsert)

            // Update product stock
            for (item in itemsToInsert) {
                val product = db.productDao().getById(item.productId)
                product?.let {
                    db.productDao().update(it.copy(stock = it.stock + item.qty))
                }
            }
        }
    }

    suspend fun getPurchaseWithItems(id: Long) = db.stockPurchaseDao().getPurchaseWithItems(id)
}
