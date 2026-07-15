package com.example.kasirsembako

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kasirsembako.databinding.ActivityKasirBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KasirActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKasirBinding
    
    private lateinit var searchAdapter: ProductSelectionAdapter
    private val searchResults = mutableListOf<Product>()
    
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()
    private var subtotal: Double = 0.0

    private lateinit var db: AppDatabase
    private lateinit var repo: TransactionRepository

    private val scanLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val code = result.data?.getStringExtra("SCAN_RESULT")
            code?.let {
                searchProductByCode(it)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKasirBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(applicationContext)
        repo = TransactionRepository(db)

        setupRecyclerView()
        setupListeners()
        updateEmptyState()
    }

    private fun setupListeners() {
        fun createCurrencyWatcher(editText: TextInputEditText): TextWatcher {
            return object : TextWatcher {
                private var current = ""
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val str = s.toString()
                    if (str != current) {
                        editText.removeTextChangedListener(this)
                        val cleanString = str.replace("[.,]".toRegex(), "")
                        if (cleanString.isNotEmpty()) {
                            try {
                                val parsed = cleanString.toDouble()
                                val formatted = NumberFormat.getNumberInstance(Locale("id", "ID")).format(parsed)
                                current = formatted
                                editText.setText(formatted)
                                editText.setSelection(formatted.length)
                            } catch (e: Exception) { e.printStackTrace() }
                        } else {
                            current = ""
                            editText.setText("")
                        }
                        editText.addTextChangedListener(this)
                        calculateTotal()
                    }
                }
            }
        }

        binding.edtDiscount.addTextChangedListener(createCurrencyWatcher(binding.edtDiscount))
        binding.edtPayment.addTextChangedListener(createCurrencyWatcher(binding.edtPayment))

        binding.edtSearchProduct.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length >= 2) searchProducts(query) else hideSearchResults()
            }
        })

        binding.tilSearch.setEndIconOnClickListener {
            scanLauncher.launch(Intent(this, ScannerActivity::class.java))
        }

        binding.btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang masih kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val discount = getCleanValue(binding.edtDiscount)
            val payment = getCleanValue(binding.edtPayment)
            val totalFinal = subtotal - discount
            
            if (payment < totalFinal) {
                showDebtOptionDialog(totalFinal, payment, discount)
            } else {
                saveTransactionAndShowDialog(totalFinal, payment, discount)
            }
        }

        binding.btnAddProduct.setOnClickListener {
            Toast.makeText(this, "Gunakan fitur pencarian atau scan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun searchProductByCode(code: String) {
        lifecycleScope.launch {
            val product = withContext(Dispatchers.IO) {
                db.productDao().getByProductCode(code)
            }
            if (product != null) {
                if (product.stock > 0) {
                    addToCart(product)
                    Toast.makeText(this@KasirActivity, "${product.name} ditambahkan", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@KasirActivity, "Stok ${product.name} habis!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this@KasirActivity, "Produk dengan kode $code tidak ditemukan", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showDebtOptionDialog(totalFinal: Double, payment: Double, discount: Double) {
        val shortage = totalFinal - payment
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Pembayaran Kurang")
            .setMessage("Uang kurang ${formatter.format(shortage)}. Jadikan hutang pelanggan?")
            .setPositiveButton("Ya, Jadikan Hutang") { _, _ ->
                showCustomerNameDialog(totalFinal, payment, discount)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showCustomerNameDialog(totalFinal: Double, payment: Double, discount: Double) {
        val input = TextInputEditText(this)
        input.hint = "Nama Pelanggan"
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.setMargins(48, 20, 48, 0)
        input.layoutParams = lp
        container.addView(input)

        MaterialAlertDialogBuilder(this)
            .setTitle("Data Pelanggan")
            .setView(container)
            .setPositiveButton("Simpan") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    saveTransactionAndShowDialog(totalFinal, payment, discount, name)
                } else {
                    Toast.makeText(this, "Nama harus diisi untuk hutang", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun getCleanValue(view: TextInputEditText): Double {
        return view.text.toString().replace("[.,]".toRegex(), "").toDoubleOrNull() ?: 0.0
    }

    private fun searchProducts(query: String) {
        lifecycleScope.launch {
            val results = withContext(Dispatchers.IO) { db.productDao().search(query) }
            if (results.isNotEmpty()) showSearchResults(results) else hideSearchResults()
        }
    }

    private fun showSearchResults(products: List<Product>) {
        searchResults.clear()
        searchResults.addAll(products)
        searchAdapter.notifyDataSetChanged()
        binding.cvSearchResults.visibility = View.VISIBLE
    }

    private fun hideSearchResults() { binding.cvSearchResults.visibility = View.GONE }

    private fun addToCart(product: Product) {
        val existing = cartItems.find { it.productId == product.id }
        if (existing != null) {
            if (existing.qty < product.stock) {
                existing.qty += 1
                existing.subtotal = existing.qty * existing.sellingPrice
            } else {
                Toast.makeText(this, "Stok habis!", Toast.LENGTH_SHORT).show()
            }
        } else {
            cartItems.add(CartItem(product.id, product.productCode, product.name, product.imagePath, 1, product.sellingPrice, product.costPrice, product.sellingPrice))
        }
        cartAdapter.notifyDataSetChanged()
        updateSubtotal()
        updateEmptyState()
        hideSearchResults()
        binding.edtSearchProduct.text?.clear()
    }

    private fun saveTransactionAndShowDialog(totalFinal: Double, payment: Double, discount: Double, customerName: String? = null) {
        val trxCode = "TRX-${System.currentTimeMillis()}"
        val transaction = TransactionEntity(
            transactionCode = trxCode,
            date = System.currentTimeMillis(),
            total = totalFinal,
            payment = payment,
            discount = discount
        )

        val items = cartItems.map { TransactionItem(0, 0, it.productId, it.productCode, it.productName, it.qty, it.sellingPrice, it.costPrice, it.subtotal) }
        val currentItemsForReceipt = cartItems.toList()

        lifecycleScope.launch {
            try {
                val txId = withContext(Dispatchers.IO) {
                    val id = repo.saveTransactionWithItems(transaction, items)
                    
                    if (customerName != null) {
                        val remaining = totalFinal - payment
                        val debt = Debt(
                            debtCode = "DEBT-${System.currentTimeMillis()}",
                            customerName = customerName,
                            transactionId = id,
                            totalDebt = totalFinal,
                            paidAmount = payment,
                            remainingDebt = remaining,
                            status = "Belum Lunas"
                        )
                        db.debtDao().insert(debt)
                    }
                    id
                }
                showSuccessDialog(transaction.copy(id = txId), currentItemsForReceipt)
                clearCart()
            } catch (e: Exception) {
                Toast.makeText(this@KasirActivity, "Gagal: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun clearCart() {
        cartItems.clear()
        cartAdapter.notifyDataSetChanged()
        updateSubtotal()
        updateEmptyState()
        binding.edtPayment.text?.clear()
        binding.edtDiscount.text?.clear()
    }

    private fun calculateTotal() {
        val discount = getCleanValue(binding.edtDiscount)
        val payment = getCleanValue(binding.edtPayment)
        val totalFinal = subtotal - discount
        val change = if (payment >= totalFinal) payment - totalFinal else 0.0
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        binding.tvTotalTransaction.text = formatter.format(totalFinal)
        binding.tvChangeAmount.text = formatter.format(change)
    }

    private fun setupRecyclerView() {
        // Perbaikan instansiasi CartAdapter dengan isEditable = true (default)
        cartAdapter = CartAdapter(
            items = cartItems,
            isEditable = true,
            onQtyChanged = { position, newQty ->
                lifecycleScope.launch {
                    val item = cartItems[position]
                    val product = withContext(Dispatchers.IO) { db.productDao().getById(item.productId) }
                    if (product != null && newQty <= product.stock) {
                        item.qty = newQty
                        item.subtotal = newQty * item.sellingPrice
                        cartAdapter.notifyItemChanged(position)
                        updateSubtotal()
                    } else { Toast.makeText(this@KasirActivity, "Stok tidak cukup!", Toast.LENGTH_SHORT).show() }
                }
            },
            onRemoveClick = { position ->
                cartItems.removeAt(position)
                cartAdapter.notifyItemRemoved(position)
                updateSubtotal()
                updateEmptyState()
            }
        )
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = cartAdapter
        
        searchAdapter = ProductSelectionAdapter(searchResults) { product ->
            if (product.stock > 0) addToCart(product) else Toast.makeText(this, "Stok habis!", Toast.LENGTH_SHORT).show()
        }
        binding.rvSearchResults.layoutManager = LinearLayoutManager(this)
        binding.rvSearchResults.adapter = searchAdapter
    }

    private fun updateSubtotal() {
        subtotal = cartItems.sumOf { it.subtotal }
        calculateTotal()
    }

    private fun updateEmptyState() {
        if (cartItems.isEmpty()) {
            binding.layoutEmptyCart.visibility = View.VISIBLE
            binding.rvCart.visibility = View.GONE
        } else {
            binding.layoutEmptyCart.visibility = View.GONE
            binding.rvCart.visibility = View.VISIBLE
        }
    }

    private fun showSuccessDialog(transaction: TransactionEntity, items: List<CartItem>) {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_success, null)
        val change = if (transaction.payment >= transaction.total) transaction.payment - transaction.total else 0.0
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        view.findViewById<TextView>(R.id.tvChangeInfo).text = "Kembalian: ${formatter.format(change)}"
        view.findViewById<TextView>(R.id.tvTransactionCode).text = "No: ${transaction.transactionCode}"
        view.findViewById<Button>(R.id.btnDone).setOnClickListener { dialog.dismiss() }
        view.findViewById<Button>(R.id.btnPrintPdf).setOnClickListener { generateReceiptPdf(transaction, items) }
        dialog.setContentView(view)
        dialog.show()
    }

    private fun generateReceiptPdf(transaction: TransactionEntity, items: List<CartItem>) {
        val prefs = getSharedPreferences("StorePrefs", Context.MODE_PRIVATE)
        val storeName = prefs.getString("name", "TOKO SEMBAKO KITA") ?: "TOKO SEMBAKO KITA"
        val storeAddress = prefs.getString("address", "Jl. Raya Sembako No. 123") ?: ""
        val storePhone = prefs.getString("phone", "") ?: ""
        val storeFooter = prefs.getString("footer", "--- TERIMA KASIH ---") ?: "--- TERIMA KASIH ---"

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()
        val titlePaint = Paint()
        var yPos = 40f
        
        titlePaint.textAlign = Paint.Align.CENTER
        titlePaint.textSize = 14f
        titlePaint.isFakeBoldText = true
        canvas.drawText(storeName.uppercase(), 150f, yPos, titlePaint)
        
        yPos += 18f
        paint.textSize = 8f
        paint.textAlign = Paint.Align.CENTER
        if (storeAddress.isNotEmpty()) {
            canvas.drawText(storeAddress, 150f, yPos, paint)
            yPos += 12f
        }
        if (storePhone.isNotEmpty()) {
            canvas.drawText("WA: $storePhone", 150f, yPos, paint)
            yPos += 12f
        }
        
        yPos += 5f
        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        yPos += 20f
        
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("No: ${transaction.transactionCode}", 20f, yPos, paint)
        yPos += 15f
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(transaction.date))
        canvas.drawText("Tgl: $dateStr", 20f, yPos, paint)
        yPos += 15f
        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        yPos += 20f
        
        items.forEach { item ->
            paint.isFakeBoldText = true
            canvas.drawText(item.productName, 20f, yPos, paint)
            paint.isFakeBoldText = false
            yPos += 12f
            val info = "${item.qty} x ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.sellingPrice)}"
            canvas.drawText(info, 20f, yPos, paint)
            val sub = NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.subtotal)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(sub, 280f, yPos, paint)
            paint.textAlign = Paint.Align.LEFT
            yPos += 15f
        }
        
        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
        yPos += 20f
        canvas.drawText("Total Akhir:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(transaction.total)}", 280f, yPos, paint)
        
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Bayar:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(transaction.payment)}", 280f, yPos, paint)
        
        yPos += 15f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Kembalian:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(if(transaction.payment > transaction.total) transaction.payment - transaction.total else 0.0)}", 280f, yPos, paint)
        
        yPos += 35f
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 9f
        paint.isFakeBoldText = true
        canvas.drawText(storeFooter, 150f, yPos, paint)

        pdfDocument.finishPage(page)
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "Struk_${transaction.transactionCode}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            startActivity(Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri, "application/pdf"); flags = Intent.FLAG_GRANT_READ_URI_PERMISSION })
        } catch (e: Exception) { e.printStackTrace() } finally { pdfDocument.close() }
    }
}
