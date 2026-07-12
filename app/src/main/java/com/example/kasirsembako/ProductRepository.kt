package com.example.kasirsembako

class ProductRepository(private val db: AppDatabase) {

    suspend fun getAllProducts(): List<Product> = db.productDao().getAll()

    suspend fun getById(id: Int): Product? = db.productDao().getById(id)

    suspend fun insert(product: Product): Long = db.productDao().insert(product)

    suspend fun update(product: Product) = db.productDao().update(product)

    // Implementasi Soft Delete: Ubah isDeleted menjadi true alih-alih menghapus permanen
    suspend fun delete(product: Product) {
        val deletedProduct = product.copy(isDeleted = true)
        db.productDao().update(deletedProduct)
    }

    // Jika suatu saat butuh hapus total dari DB
    suspend fun hardDelete(product: Product) = db.productDao().hardDelete(product)

    suspend fun search(query: String): List<Product> = db.productDao().search(query)

    suspend fun getLowStock(): List<Product> = db.productDao().getLowStock(5)

    suspend fun getByCategory(category: String): List<Product> = db.productDao().getByCategory(category)

    suspend fun getAllCategories(): List<String> = db.productDao().getAllCategories()

    suspend fun reduceStock(productId: Int, qty: Int) {
        val product = getById(productId)
        if (product != null) {
            val updated = product.copy(stock = maxOf(0, product.stock - qty))
            update(updated)
        }
    }
}
