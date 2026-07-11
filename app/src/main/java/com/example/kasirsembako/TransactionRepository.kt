package com.example.kasirsembako

class TransactionRepository(private val db: AppDatabase) {

    private val productRepo = ProductRepository(db)

    suspend fun saveTransactionWithItems(transaction: TransactionEntity, items: List<TransactionItem>): Long {
        // Validate stock before saving
        for (item in items) {
            val product = db.productDao().getById(item.productId)
            if (product == null || product.stock < item.qty) {
                throw IllegalArgumentException("Stok tidak cukup untuk produk ${item.productId}: dibutuhkan ${item.qty}, tersedia ${product?.stock ?: 0}")
            }
        }

        // Save transaction
        val txId = db.transactionDao().insert(transaction)
        val itemsToInsert = items.map { it.copy(transactionId = txId) }
        if (itemsToInsert.isNotEmpty()) db.transactionItemDao().insertAll(itemsToInsert)

        // Reduce stock for each item
        for (item in items) {
            productRepo.reduceStock(item.productId, item.qty)
        }

        return txId
    }

    suspend fun getAll(): List<TransactionEntity> = db.transactionDao().getAll()

    suspend fun getById(id: Long): TransactionEntity? = db.transactionDao().getById(id)

    suspend fun getTransactionWithItems(id: Long): TransactionWithItems? = db.transactionDao().getTransactionWithItems(id)

    suspend fun getProductById(id: Int): Product? = db.productDao().getById(id)

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        db.transactionDao().delete(transaction)
    }
}
