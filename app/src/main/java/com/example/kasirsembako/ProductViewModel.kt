package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application.applicationContext)
    private val repo = ProductRepository(db)

    val products = MutableLiveData<List<Product>>()
    val categories = MutableLiveData<List<String>>()

    fun loadProducts() {
        viewModelScope.launch {
            products.postValue(repo.getAllProducts())
        }
    }

    fun loadLowStock() {
        viewModelScope.launch {
            products.postValue(repo.getLowStock())
        }
    }

    fun loadByCategory(category: String) {
        viewModelScope.launch {
            products.postValue(repo.getByCategory(category))
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            categories.postValue(repo.getAllCategories())
        }
    }

    fun searchProducts(query: String) {
        viewModelScope.launch {
            products.postValue(repo.search(query))
        }
    }

    fun addProduct(product: Product, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repo.insert(product)
            loadProducts()
            onComplete(id)
        }
    }

    fun updateProduct(product: Product, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.update(product)
            loadProducts()
            onComplete()
        }
    }

    fun deleteProduct(product: Product, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.delete(product)
            loadProducts()
            onComplete()
        }
    }

    fun getProductById(id: Int, onLoaded: (Product?) -> Unit) {
        viewModelScope.launch {
            val p = repo.getById(id)
            onLoaded(p)
        }
    }
}
