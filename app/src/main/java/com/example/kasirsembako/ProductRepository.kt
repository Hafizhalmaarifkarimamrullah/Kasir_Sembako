package com.example.kasirsembako

class ProductRepository(private val db: AppDatabase) {

    suspend fun getAllProducts(): List<Product> = db.productDao().getAll()

    suspend fun getById(id: Int): Product? = db.productDao().getById(id)

    suspend fun insert(product: Product): Long = db.productDao().insert(product)

    suspend fun update(product: Product) = db.productDao().update(product)

    suspend fun delete(product: Product) = db.productDao().delete(product)

    suspend fun search(query: String): List<Product> = db.productDao().search(query)

    suspend fun reduceStock(productId: Int, qty: Int) {
        val product = getById(productId)
        if (product != null) {
            val updated = product.copy(stock = maxOf(0, product.stock - qty))
            update(updated)
        }
    }
}
