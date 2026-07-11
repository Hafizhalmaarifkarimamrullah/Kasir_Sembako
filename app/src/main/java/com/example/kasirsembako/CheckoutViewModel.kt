package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CheckoutViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = TransactionRepository(AppDatabase.getInstance(application.applicationContext))

    private val _checkoutResult = MutableLiveData<Long?>()
    val checkoutResult: LiveData<Long?> = _checkoutResult

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun checkout(transaction: TransactionEntity, items: List<TransactionItem>) {
        // Validate before checkout
        if (items.isEmpty()) {
            _error.postValue("Keranjang kosong!")
            return
        }
        if (transaction.total <= 0) {
            _error.postValue("Total harus lebih dari 0!")
            return
        }
        
        viewModelScope.launch {
            try {
                val id = withContext(Dispatchers.IO) { repo.saveTransactionWithItems(transaction, items) }
                _checkoutResult.postValue(id)
            } catch (e: Exception) {
                _error.postValue(e.message ?: "Unknown error")
            }
        }
    }

    fun clearResult() {
        _checkoutResult.postValue(null)
        _error.postValue(null)
    }
}
