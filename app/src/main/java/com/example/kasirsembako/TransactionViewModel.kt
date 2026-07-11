package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application.applicationContext)
    private val repo = TransactionRepository(db)

    val transactions = MutableLiveData<List<TransactionEntity>>()

    fun loadTransactions() {
        viewModelScope.launch {
            transactions.postValue(repo.getAll())
        }
    }

    suspend fun getTransactionWithItems(id: Long): TransactionWithItems? {
        return repo.getTransactionWithItems(id)
    }
}
