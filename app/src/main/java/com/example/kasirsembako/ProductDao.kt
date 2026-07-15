package com.example.kasirsembako

import androidx.room.*

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isDeleted = 0")
    suspend fun getAll(): List<Product>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Int): Product?

    @Query("SELECT * FROM products WHERE productCode = :code AND isDeleted = 0 LIMIT 1")
    suspend fun getByProductCode(code: String): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun hardDelete(product: Product)

    @Query("SELECT * FROM products WHERE (name LIKE '%' || :query || '%' OR productCode LIKE '%' || :query || '%') AND isDeleted = 0")
    suspend fun search(query: String): List<Product>

    @Query("SELECT COUNT(*) FROM products WHERE stock <= :threshold AND isDeleted = 0")
    suspend fun getLowStockCount(threshold: Int): Int

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND stock <= :threshold")
    suspend fun getLowStock(threshold: Int): List<Product>

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND category = :category")
    suspend fun getByCategory(category: String): List<Product>

    @Query("SELECT DISTINCT category FROM products WHERE isDeleted = 0")
    suspend fun getAllCategories(): List<String>
}
