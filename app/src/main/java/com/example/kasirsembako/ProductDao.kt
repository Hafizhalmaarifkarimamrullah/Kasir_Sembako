package com.example.kasirsembako

import androidx.room.*

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isDeleted = 0")
    suspend fun getAll(): List<Product>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Int): Product?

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
}
