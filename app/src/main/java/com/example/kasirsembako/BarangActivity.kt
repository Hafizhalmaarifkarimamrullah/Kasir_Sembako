package com.example.kasirsembako

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.chip.ChipGroup
import com.google.android.material.chip.Chip
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

class BarangActivity : AppCompatActivity() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter
    private lateinit var edtSearch: TextInputEditText
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var btnExportPdf: MaterialButton
    
    private var selectedCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang)

        initViews()
        setupViewModel()
        setupRecyclerView()
        setupFilters()
        setupSearch()

        // Handle filter from intent
        if (intent.getBooleanExtra("FILTER_LOW_STOCK", false)) {
            findViewById<Chip>(R.id.chipLowStock).isChecked = true
        }

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditBarangActivity::class.java)
            startActivity(intent)
        }

        btnExportPdf.setOnClickListener {
            generateBarangPdf()
        }
    }

    private fun initViews() {
        rvBarang = findViewById(R.id.rvBarang)
        fabAdd = findViewById(R.id.fabAdd)
        edtSearch = findViewById(R.id.edtSearch)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        btnExportPdf = findViewById(R.id.btnExportPdf)
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this).get(ProductViewModel::class.java)
        
        viewModel.products.observe(this) { list ->
            adapter.updateList(list)
            layoutEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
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
                    if (selectedCategory == null) viewModel.loadCategories()
                }
            }
        }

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

    private fun generateBarangPdf() {
        val list = viewModel.products.value ?: return
        if (list.isEmpty()) {
            Toast.makeText(this, "Tidak ada data barang", Toast.LENGTH_SHORT).show()
            return
        }

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        val paint = Paint()
        val headerPaint = Paint().apply {
            textSize = 16f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        var yPos = 50f
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        // Header
        canvas.drawText("LAPORAN DATA BARANG / INVENTARIS", 297f, yPos, headerPaint)
        yPos += 30f

        // Table Header
        paint.isFakeBoldText = true
        paint.textSize = 8f
        canvas.drawLine(30f, yPos, 565f, yPos, paint)
        yPos += 15f
        canvas.drawText("ID / KODE", 35f, yPos, paint)
        canvas.drawText("NAMA BARANG", 120f, yPos, paint)
        canvas.drawText("KATEGORI", 260f, yPos, paint)
        canvas.drawText("STOK", 340f, yPos, paint)
        canvas.drawText("MODAL", 390f, yPos, paint)
        canvas.drawText("JUAL", 460f, yPos, paint)
        canvas.drawText("UNTUNG", 530f, yPos, paint)
        yPos += 5f
        canvas.drawLine(30f, yPos, 565f, yPos, paint)
        yPos += 20f

        paint.isFakeBoldText = false
        var totalAssetValue = 0.0

        list.forEach { prod ->
            if (yPos > 800) {
                pdfDocument.finishPage(page)
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPos = 50f
            }

            canvas.drawText(prod.productCode, 35f, yPos, paint)
            
            // Handle long names
            val displayName = if (prod.name.length > 25) prod.name.substring(0, 22) + "..." else prod.name
            canvas.drawText(displayName, 120f, yPos, paint)
            
            canvas.drawText(prod.category, 260f, yPos, paint)
            canvas.drawText("${prod.stock} ${prod.unit}", 340f, yPos, paint)
            
            canvas.drawText(formatter.format(prod.costPrice).replace("Rp", ""), 390f, yPos, paint)
            canvas.drawText(formatter.format(prod.sellingPrice).replace("Rp", ""), 460f, yPos, paint)
            
            val profit = prod.sellingPrice - prod.costPrice
            canvas.drawText(formatter.format(profit).replace("Rp", ""), 530f, yPos, paint)

            totalAssetValue += (prod.stock * prod.costPrice)
            yPos += 20f
        }

        yPos += 10f
        canvas.drawLine(30f, yPos, 565f, yPos, paint)
        yPos += 25f
        paint.isFakeBoldText = true
        paint.textSize = 10f
        canvas.drawText("TOTAL NILAI ASET (STOK x MODAL): ${formatter.format(totalAssetValue)}", 35f, yPos, paint)

        pdfDocument.finishPage(page)

        val fileName = "Data_Barang_${System.currentTimeMillis()}.pdf"
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF berhasil disimpan", Toast.LENGTH_SHORT).show()
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal export PDF", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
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
