package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SupplierViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application.applicationContext)
    private val repo = SupplierRepository(db)

    val suppliers = MutableLiveData<List<Supplier>>()

    fun loadSuppliers() {
        viewModelScope.launch {
            suppliers.postValue(repo.getAll())
        }
    }

    fun addSupplier(supplier: Supplier, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.insert(supplier)
            loadSuppliers()
            onComplete()
        }
    }

    fun updateSupplier(supplier: Supplier, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.update(supplier)
            loadSuppliers()
            onComplete()
        }
    }

    fun deleteSupplier(supplier: Supplier, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.delete(supplier)
            loadSuppliers()
            onComplete()
        }
    }

    fun searchSuppliers(query: String) {
        viewModelScope.launch {
            suppliers.postValue(repo.search(query))
        }
    }
}
