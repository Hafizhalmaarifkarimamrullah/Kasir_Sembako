package com.example.kasirsembako

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoryActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: CategoryAdapter
    private val categories = mutableListOf<Category>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category)

        db = AppDatabase.getInstance(this)

        val rvCategory = findViewById<RecyclerView>(R.id.rvCategory)
        val edtName = findViewById<TextInputEditText>(R.id.edtCategoryName)
        val btnAdd = findViewById<Button>(R.id.btnAddCategory)

        adapter = CategoryAdapter(categories) { category ->
            showDeleteDialog(category)
        }

        rvCategory.layoutManager = LinearLayoutManager(this)
        rvCategory.adapter = adapter

        btnAdd.setOnClickListener {
            val name = edtName.text.toString().trim()
            if (name.isNotEmpty()) {
                saveCategory(name)
                edtName.text?.clear()
            } else {
                Toast.makeText(this, "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }

        loadCategories()
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) {
                db.categoryDao().getAll()
            }
            categories.clear()
            categories.addAll(list)
            adapter.notifyDataSetChanged()
        }
    }

    private fun saveCategory(name: String) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                db.categoryDao().insert(Category(name = name))
            }
            loadCategories()
            Toast.makeText(this@CategoryActivity, "Kategori ditambahkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteDialog(category: Category) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Kategori")
            .setMessage("Apakah Anda yakin ingin menghapus kategori '${category.name}'?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteCategory(category)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteCategory(category: Category) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                db.categoryDao().delete(category)
            }
            loadCategories()
            Toast.makeText(this@CategoryActivity, "Kategori dihapus", Toast.LENGTH_SHORT).show()
        }
    }
}
