package com.example.kasirsembako

class SupplierRepository(private val db: AppDatabase) {
    suspend fun getAll() = db.supplierDao().getAll()
    suspend fun getById(id: Int) = db.supplierDao().getById(id)
    suspend fun insert(supplier: Supplier) = db.supplierDao().insert(supplier)
    suspend fun update(supplier: Supplier) = db.supplierDao().update(supplier)
    suspend fun delete(supplier: Supplier) = db.supplierDao().delete(supplier)
    suspend fun search(query: String) = db.supplierDao().search(query)
}
