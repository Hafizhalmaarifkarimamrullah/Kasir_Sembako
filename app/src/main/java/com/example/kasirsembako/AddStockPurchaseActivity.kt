package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.util.Locale

class AddStockPurchaseActivity : AppCompatActivity() {

    private lateinit var viewModel: StockPurchaseViewModel
    private lateinit var spinnerSupplier: Spinner
    private lateinit var spinnerProduct: Spinner
    private lateinit var btnScanProduct: Button
    private lateinit var edtQty: TextInputEditText
    private lateinit var edtPurchasePrice: TextInputEditText
    private lateinit var btnAddItem: Button
    private lateinit var rvItems: RecyclerView
    private lateinit var tvTotalPurchase: TextView
    private lateinit var btnSavePurchase: Button

    private lateinit var itemAdapter: AddStockPurchaseItemAdapter
    private val purchaseItems = mutableListOf<StockPurchaseItem>()
    
    private var supplierList = listOf<Supplier>()
    private var productList = listOf<Product>()
    private var selectedProduct: Product? = null

    private val scanLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val code = result.data?.getStringExtra("SCAN_RESULT")
            code?.let { scannedCode ->
                val index = productList.indexOfFirst { it.productCode == scannedCode }
                if (index != -1) {
                    spinnerProduct.setSelection(index + 1)
                    Toast.makeText(this, "Barang ditemukan: ${productList[index].name}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Barang dengan kode $scannedCode tidak ditemukan", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_stock_purchase)

        viewModel = ViewModelProvider(this).get(StockPurchaseViewModel::class.java)

        initViews()
        setupRecyclerView()
        observeViewModel()
        setupListeners()

        viewModel.loadSuppliers()
        viewModel.loadProducts()
    }

    private fun initViews() {
        spinnerSupplier = findViewById(R.id.spinnerSupplier)
        spinnerProduct = findViewById(R.id.spinnerProduct)
        btnScanProduct = findViewById(R.id.btnScanProduct)
        edtQty = findViewById(R.id.edtQty)
        edtPurchasePrice = findViewById(R.id.edtPurchasePrice)
        btnAddItem = findViewById(R.id.btnAddItem)
        rvItems = findViewById(R.id.rvItems)
        tvTotalPurchase = findViewById(R.id.tvTotalPurchase)
        btnSavePurchase = findViewById(R.id.btnSavePurchase)
    }

    private fun setupRecyclerView() {
        itemAdapter = AddStockPurchaseItemAdapter(purchaseItems) { position ->
            itemAdapter.removeItem(position)
            calculateTotal()
        }
        rvItems.layoutManager = LinearLayoutManager(this)
        rvItems.adapter = itemAdapter
    }

    private fun observeViewModel() {
        viewModel.suppliers.observe(this) { list ->
            supplierList = list
            val names = mutableListOf("Pilih Supplier")
            names.addAll(list.map { it.name })
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
            spinnerSupplier.adapter = adapter
        }

        viewModel.products.observe(this) { list ->
            productList = list
            val names = mutableListOf("Pilih Barang")
            names.addAll(list.map { it.name })
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
            spinnerProduct.adapter = adapter
        }
    }

    private fun setupListeners() {
        spinnerProduct.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0) {
                    selectedProduct = productList[position - 1]
                    edtPurchasePrice.setText(selectedProduct?.costPrice.toString())
                } else {
                    selectedProduct = null
                    edtPurchasePrice.text?.clear()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnScanProduct.setOnClickListener {
            scanLauncher.launch(Intent(this, ScannerActivity::class.java))
        }

        btnAddItem.setOnClickListener {
            val qty = edtQty.text.toString().toIntOrNull() ?: 0
            val price = edtPurchasePrice.text.toString().toDoubleOrNull() ?: 0.0
            
            if (selectedProduct == null) {
                Toast.makeText(this, "Pilih barang terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (qty <= 0) {
                Toast.makeText(this, "Masukkan jumlah (qty)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val item = StockPurchaseItem(
                purchaseId = 0,
                productId = selectedProduct!!.id,
                productCode = selectedProduct!!.productCode,
                productName = selectedProduct!!.name,
                qty = qty,
                costPrice = price,
                subtotal = qty * price
            )
            
            itemAdapter.addItem(item)
            calculateTotal()
            
            // Clear inputs
            edtQty.text?.clear()
            spinnerProduct.setSelection(0)
        }

        btnSavePurchase.setOnClickListener {
            savePurchase()
        }
    }

    private fun calculateTotal() {
        val total = purchaseItems.sumOf { it.subtotal }
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvTotalPurchase.text = formatter.format(total)
    }

    private fun savePurchase() {
        val supplierPos = spinnerSupplier.selectedItemPosition
        if (supplierPos <= 0) {
            Toast.makeText(this, "Pilih supplier terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        if (purchaseItems.isEmpty()) {
            Toast.makeText(this, "Daftar pembelian masih kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val supplier = supplierList[supplierPos - 1]
        val totalAmount = purchaseItems.sumOf { it.subtotal }
        
        val purchase = StockPurchase(
            purchaseCode = "PO-${System.currentTimeMillis()}",
            supplierId = supplier.id,
            supplierName = supplier.name,
            date = System.currentTimeMillis(),
            totalAmount = totalAmount
        )

        viewModel.savePurchase(purchase, purchaseItems) {
            runOnUiThread {
                Toast.makeText(this, "Stok berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
