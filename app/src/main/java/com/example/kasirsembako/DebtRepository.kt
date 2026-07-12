package com.example.kasirsembako

class DebtRepository(private val db: AppDatabase) {
    suspend fun getAll() = db.debtDao().getAll()
    suspend fun getById(id: Int) = db.debtDao().getById(id)
    suspend fun insert(debt: Debt) = db.debtDao().insert(debt)
    suspend fun update(debt: Debt) = db.debtDao().update(debt)
    suspend fun delete(debt: Debt) = db.debtDao().delete(debt)
    suspend fun getTotalUnpaidDebt() = db.debtDao().getTotalUnpaidDebt() ?: 0.0
}
