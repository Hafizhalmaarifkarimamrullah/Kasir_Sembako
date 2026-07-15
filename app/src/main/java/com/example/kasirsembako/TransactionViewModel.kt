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

    fun filterTransactions(query: String, start: Long, end: Long) {
        viewModelScope.launch {
            val filtered = repo.searchTransactions(query, start, end)
            transactions.postValue(filtered)
        }
    }

    suspend fun getFilteredTransactionsWithItems(query: String, start: Long, end: Long): List<TransactionWithItems> {
        return repo.searchTransactionsWithItems(query, start, end)
    }

    suspend fun getTransactionWithItems(id: Long): TransactionWithItems? {
        return repo.getTransactionWithItems(id)
    }

    suspend fun getItemsWithImages(id: Long): List<TransactionItemWithImage> {
        return repo.getItemsWithImages(id)
    }

    fun voidTransaction(id: Long, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            try {
                repo.voidTransaction(id)
                loadTransactions()
                onComplete(Result.success(Unit))
            } catch (e: Exception) {
                onComplete(Result.failure(e))
            }
        }
    }
}
