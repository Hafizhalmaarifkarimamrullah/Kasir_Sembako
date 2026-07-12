package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class StockPurchaseViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application.applicationContext)
    private val repo = StockPurchaseRepository(db)
    private val supplierRepo = SupplierRepository(db)
    private val productRepo = ProductRepository(db)

    val purchases = MutableLiveData<List<StockPurchase>>()
    val suppliers = MutableLiveData<List<Supplier>>()
    val products = MutableLiveData<List<Product>>()

    fun loadPurchases() {
        viewModelScope.launch {
            purchases.postValue(repo.getAll())
        }
    }

    fun loadSuppliers() {
        viewModelScope.launch {
            suppliers.postValue(supplierRepo.getAll())
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            products.postValue(productRepo.getAllProducts())
        }
    }

    fun savePurchase(purchase: StockPurchase, items: List<StockPurchaseItem>, onComplete: () -> Unit) {
        viewModelScope.launch {
            repo.saveStockPurchase(purchase, items)
            onComplete()
        }
    }
}
