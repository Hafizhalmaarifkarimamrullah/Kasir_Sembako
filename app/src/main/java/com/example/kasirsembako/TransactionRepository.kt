package com.example.kasirsembako

import androidx.room.withTransaction

class TransactionRepository(private val db: AppDatabase) {

    private val productRepo = ProductRepository(db)

    suspend fun saveTransactionWithItems(transaction: TransactionEntity, items: List<TransactionItem>): Long {
        return db.withTransaction {
            // Validate stock before saving
            for (item in items) {
                val product = db.productDao().getById(item.productId)
                if (product == null || product.stock < item.qty) {
                    throw IllegalArgumentException("Stok tidak cukup untuk produk ${item.productId}")
                }
            }

            // Save transaction
            val txId = db.transactionDao().insert(transaction)
            val itemsToInsert = items.map { it.copy(transactionId = txId) }
            if (itemsToInsert.isNotEmpty()) db.transactionItemDao().insertAll(itemsToInsert)

            // Reduce stock
            for (item in items) {
                val product = db.productDao().getById(item.productId)
                product?.let {
                    db.productDao().update(it.copy(stock = it.stock - item.qty))
                }
            }
            txId
        }
    }

    suspend fun voidTransaction(transactionId: Long) {
        db.withTransaction {
            val transactionWithItems = db.transactionDao().getTransactionWithItems(transactionId)
                ?: throw IllegalArgumentException("Transaksi tidak ditemukan")

            if (transactionWithItems.transaction.isVoided) {
                throw IllegalStateException("Transaksi sudah dibatalkan sebelumnya")
            }

            // 1. Mark transaction as voided
            db.transactionDao().update(transactionWithItems.transaction.copy(
                isVoided = true,
                voidedAt = System.currentTimeMillis()
            ))

            // 2. Restore Stock
            for (item in transactionWithItems.items) {
                val product = db.productDao().getById(item.productId)
                product?.let {
                    db.productDao().update(it.copy(stock = it.stock + item.qty))
                }
            }
        }
    }

    suspend fun getAll(): List<TransactionEntity> = db.transactionDao().getAll()

    suspend fun getById(id: Long): TransactionEntity? = db.transactionDao().getById(id)

    suspend fun getTransactionWithItems(id: Long): TransactionWithItems? = db.transactionDao().getTransactionWithItems(id)

    suspend fun getItemsWithImages(transactionId: Long): List<TransactionItemWithImage> = 
        db.transactionDao().getItemsWithImages(transactionId)

    suspend fun searchTransactions(query: String, start: Long, end: Long): List<TransactionEntity> =
        db.transactionDao().searchTransactions(query, start, end)

    suspend fun searchTransactionsWithItems(query: String, start: Long, end: Long): List<TransactionWithItems> =
        db.transactionDao().searchTransactionsWithItems(query, start, end)

    suspend fun getProductById(id: Int): Product? = db.productDao().getById(id)

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        db.transactionDao().delete(transaction)
    }
}
