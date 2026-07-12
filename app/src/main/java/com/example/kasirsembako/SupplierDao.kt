package com.example.kasirsembako

import androidx.room.*

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    suspend fun getAll(): List<Supplier>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getById(id: Int): Supplier?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(supplier: Supplier): Long

    @Update
    suspend fun update(supplier: Supplier)

    @Delete
    suspend fun delete(supplier: Supplier)

    @Query("SELECT * FROM suppliers WHERE name LIKE '%' || :query || '%' OR supplierCode LIKE '%' || :query || '%'")
    suspend fun search(query: String): List<Supplier>
}
