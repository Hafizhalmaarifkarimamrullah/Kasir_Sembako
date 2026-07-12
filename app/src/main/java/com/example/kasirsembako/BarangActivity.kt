package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.chip.ChipGroup
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText

class BarangActivity : AppCompatActivity() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter
    private lateinit var edtSearch: TextInputEditText
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var layoutEmpty: LinearLayout
    
    private var selectedCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang)

        initViews()
        setupViewModel()
        setupRecyclerView()
        setupFilters()
        setupSearch()

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditBarangActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initViews() {
        rvBarang = findViewById(R.id.rvBarang)
        fabAdd = findViewById(R.id.fabAdd)
        edtSearch = findViewById(R.id.edtSearch)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)
        layoutEmpty = findViewById(R.id.layoutEmpty)
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this).get(ProductViewModel::class.java)
        
        viewModel.products.observe(this) { list ->
            adapter.updateList(list)
            layoutEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            
            // Beri tahu user jika filter stok menipis dipilih tapi data kosong
            if (list.isEmpty() && chipGroupFilter.checkedChipId == R.id.chipLowStock) {
                Toast.makeText(this, "Tidak ada barang dengan stok menipis (<= 5)", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.categories.observe(this) { categoryList ->
            if (categoryList.isNotEmpty()) {
                showCategorySelectionDialog(categoryList)
            } else {
                Toast.makeText(this, "Belum ada kategori barang", Toast.LENGTH_SHORT).show()
                findViewById<Chip>(R.id.chipAll).isChecked = true
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(mutableListOf()) { product ->
            val intent = Intent(this, DetailBarangActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            startActivity(intent)
        }

        rvBarang.layoutManager = LinearLayoutManager(this)
        rvBarang.adapter = adapter

        val itemTouchCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(r: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.adapterPosition
                val removed = adapter.getItem(pos)
                showDeleteConfirmation(removed, pos)
            }
        }
        ItemTouchHelper(itemTouchCallback).attachToRecyclerView(rvBarang)
    }

    private fun setupFilters() {
        // Listener saat chip dipindah
        chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            when (checkedId) {
                R.id.chipAll -> {
                    selectedCategory = null
                    findViewById<Chip>(R.id.chipCategory).text = "Kategori"
                    viewModel.loadProducts()
                }
                R.id.chipLowStock -> {
                    selectedCategory = null
                    findViewById<Chip>(R.id.chipCategory).text = "Kategori"
                    viewModel.loadLowStock()
                }
                R.id.chipCategory -> {
                    // Hanya panggil jika kategori belum dipilih sebelumnya
                    if (selectedCategory == null) {
                        viewModel.loadCategories()
                    }
                }
            }
        }

        // Tambahan: Agar jika chip Kategori diklik ulang, dialog muncul lagi
        findViewById<Chip>(R.id.chipCategory).setOnClickListener {
            viewModel.loadCategories()
        }
    }

    private fun setupSearch() {
        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    viewModel.searchProducts(query)
                } else {
                    refreshCurrentFilter()
                }
            }
        })
    }

    private fun refreshCurrentFilter() {
        when (chipGroupFilter.checkedChipId) {
            R.id.chipLowStock -> viewModel.loadLowStock()
            R.id.chipCategory -> {
                selectedCategory?.let { viewModel.loadByCategory(it) } ?: viewModel.loadProducts()
            }
            else -> viewModel.loadProducts()
        }
    }

    private fun showCategorySelectionDialog(categories: List<String>) {
        val categoryArray = categories.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih Kategori")
            .setItems(categoryArray) { _, which ->
                val selected = categoryArray[which]
                selectedCategory = selected
                findViewById<Chip>(R.id.chipCategory).text = selected
                viewModel.loadByCategory(selected)
            }
            .setNegativeButton("Batal") { _, _ ->
                if (selectedCategory == null) findViewById<Chip>(R.id.chipAll).isChecked = true
            }
            .setOnCancelListener {
                if (selectedCategory == null) findViewById<Chip>(R.id.chipAll).isChecked = true
            }
            .show()
    }

    private fun showDeleteConfirmation(product: Product, position: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Barang")
            .setMessage("Yakin ingin menghapus '${product.name}'?")
            .setPositiveButton("Hapus") { _, _ ->
                adapter.removeAt(position)
                viewModel.deleteProduct(product) {
                    val root = findViewById<View>(android.R.id.content)
                    Snackbar.make(root, "${product.name} dihapus", Snackbar.LENGTH_LONG)
                        .setAction("Undo") {
                            viewModel.addProduct(product) { refreshCurrentFilter() }
                        }.show()
                }
            }
            .setNegativeButton("Batal") { _, _ -> adapter.notifyItemChanged(position) }
            .setOnCancelListener { adapter.notifyItemChanged(position) }
            .show()
    }

    override fun onResume() {
        super.onResume()
        refreshCurrentFilter()
    }
}
