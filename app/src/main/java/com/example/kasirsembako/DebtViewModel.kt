package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class DebtViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application.applicationContext)
    private val repo = DebtRepository(db)

    val debts = MutableLiveData<List<Debt>>()
    val totalUnpaid = MutableLiveData<Double>()

    fun loadDebts() {
        viewModelScope.launch {
            debts.postValue(repo.getAll())
            totalUnpaid.postValue(repo.getTotalUnpaidDebt())
        }
    }

    fun addDebt(debt: Debt, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.insert(debt)
            loadDebts()
            onComplete()
        }
    }

    fun updateDebt(debt: Debt, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.update(debt.copy(updatedAt = System.currentTimeMillis()))
            loadDebts()
            onComplete()
        }
    }

    fun deleteDebt(debt: Debt, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.delete(debt)
            loadDebts()
            onComplete()
        }
    }
}
