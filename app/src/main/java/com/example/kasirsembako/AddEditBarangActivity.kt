package com.example.kasirsembako

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditBarangActivity : AppCompatActivity() {

    private lateinit var edtProductCode: TextInputEditText
    private lateinit var edtProductName: TextInputEditText
    private lateinit var edtCategory: AutoCompleteTextView
    private lateinit var edtStock: TextInputEditText
    private lateinit var edtUnit: TextInputEditText
    private lateinit var edtCostPrice: TextInputEditText
    private lateinit var edtSellingPrice: TextInputEditText
    private lateinit var tvProfit: TextView
    private lateinit var btnSave: Button
    private lateinit var cardPhoto: MaterialCardView
    private lateinit var ivProductPreview: ImageView

    private var editingProductId: Int? = null
    private var currentImagePath: String? = null
    private var selectedImageUri: Uri? = null
    private lateinit var viewModel: ProductViewModel
    private lateinit var db: AppDatabase

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            ivProductPreview.clearColorFilter()
            Glide.with(this).load(it).into(ivProductPreview)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_barang)

        db = AppDatabase.getInstance(this)
        viewModel = ViewModelProvider(this).get(ProductViewModel::class.java)

        initViews()
        loadCategoriesIntoDropdown()
        setupListeners()

        val id = intent.getIntExtra("PRODUCT_ID", -1)
        if (id != -1) {
            editingProductId = id
            viewModel.getProductById(id) { p ->
                runOnUiThread {
                    p?.let { product ->
                        edtProductCode.setText(product.productCode)
                        edtProductName.setText(product.name)
                        edtCategory.setText(product.category, false)
                        edtStock.setText(product.stock.toString())
                        edtUnit.setText(product.unit)
                        edtCostPrice.setText(product.costPrice.toString())
                        edtSellingPrice.setText(product.sellingPrice.toString())
                        
                        currentImagePath = product.imagePath
                        if (!product.imagePath.isNullOrEmpty()) {
                            ivProductPreview.clearColorFilter()
                            Glide.with(this@AddEditBarangActivity)
                                .load(product.imagePath)
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .error(android.R.drawable.ic_menu_report_image)
                                .into(ivProductPreview)
                        }
                        
                        updateTitleForEdit()
                        calculateProfit()
                    }
                }
            }
        }
    }

    private fun initViews() {
        edtProductCode = findViewById(R.id.edtProductCode)
        edtProductName = findViewById(R.id.edtProductName)
        edtCategory = findViewById(R.id.edtCategory)
        edtStock = findViewById(R.id.edtStock)
        edtUnit = findViewById(R.id.edtUnit)
        edtCostPrice = findViewById(R.id.edtCostPrice)
        edtSellingPrice = findViewById(R.id.edtSellingPrice)
        tvProfit = findViewById(R.id.tvProfit)
        btnSave = findViewById(R.id.btnSave)
        cardPhoto = findViewById(R.id.cardPhoto)
        ivProductPreview = findViewById(R.id.ivProductPreview)
    }

    private fun loadCategoriesIntoDropdown() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) {
                db.categoryDao().getAll().map { it.name }.toMutableList()
            }
            if (list.isEmpty()) {
                list.add("Umum")
            }
            val adapter = ArrayAdapter(this@AddEditBarangActivity, android.R.layout.simple_dropdown_item_1line, list)
            edtCategory.setAdapter(adapter)
        }
    }

    private fun setupListeners() {
        cardPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        val priceWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { calculateProfit() }
        }

        edtCostPrice.addTextChangedListener(priceWatcher)
        edtSellingPrice.addTextChangedListener(priceWatcher)

        btnSave.setOnClickListener {
            if (validateInput()) {
                btnSave.isEnabled = false
                btnSave.text = "Menyimpan..."

                val finalImagePath = selectedImageUri?.let { copyUriToInternalStorage(it) } ?: currentImagePath

                val product = Product(
                    id = editingProductId ?: 0,
                    productCode = edtProductCode.text.toString().trim(),
                    name = edtProductName.text.toString().trim(),
                    category = edtCategory.text.toString(),
                    imagePath = finalImagePath,
                    stock = edtStock.text.toString().toIntOrNull() ?: 0,
                    unit = edtUnit.text.toString().trim(),
                    costPrice = edtCostPrice.text.toString().toDoubleOrNull() ?: 0.0,
                    sellingPrice = edtSellingPrice.text.toString().toDoubleOrNull() ?: 0.0,
                    isDeleted = false
                )

                if (editingProductId != null) {
                    viewModel.updateProduct(product) { finish() }
                } else {
                    viewModel.addProduct(product) { finish() }
                }
            }
        }
    }

    private fun copyUriToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val fileName = "prod_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun updateTitleForEdit() {
        findViewById<TextView>(R.id.tvTitle).text = "Edit Barang"
        btnSave.text = "Perbarui"
    }

    private fun calculateProfit() {
        val cost = edtCostPrice.text.toString().toDoubleOrNull() ?: 0.0
        val selling = edtSellingPrice.text.toString().toDoubleOrNull() ?: 0.0
        val profit = selling - cost
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvProfit.text = formatter.format(profit)
        tvProfit.setTextColor(getColor(if (profit < 0) android.R.color.holo_red_dark else android.R.color.holo_green_dark))
    }

    private fun validateInput(): Boolean {
        if (edtProductName.text.isNullOrBlank()) {
            Toast.makeText(this, "Nama barang wajib diisi", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }
}
