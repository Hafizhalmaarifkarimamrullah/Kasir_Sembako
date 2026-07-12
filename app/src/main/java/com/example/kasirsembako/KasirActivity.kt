package com.example.kasirsembako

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
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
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

    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotalTransaction: TextView
    private lateinit var tvChangeAmount: TextView
    private lateinit var edtDiscount: TextInputEditText
    private lateinit var edtPayment: TextInputEditText
    private lateinit var edtSearchProduct: TextInputEditText
    private lateinit var btnCheckout: Button
    private lateinit var layoutEmptyCart: LinearLayout
    
    // Search Results Views
    private lateinit var cvSearchResults: CardView
    private lateinit var rvSearchResults: RecyclerView
    private lateinit var searchAdapter: ProductSelectionAdapter
    private val searchResults = mutableListOf<Product>()
    
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()
    private var subtotal: Double = 0.0

    private lateinit var db: AppDatabase
    private lateinit var repo: TransactionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kasir)

        db = AppDatabase.getInstance(applicationContext)
        repo = TransactionRepository(db)

        initViews()
        setupRecyclerView()
        setupListeners()
        updateEmptyState()
    }

    private fun initViews() {
        rvCart = findViewById(R.id.rvCart)
        tvTotalTransaction = findViewById(R.id.tvTotalTransaction)
        tvChangeAmount = findViewById(R.id.tvChangeAmount)
        edtDiscount = findViewById(R.id.edtDiscount)
        edtPayment = findViewById(R.id.edtPayment)
        edtSearchProduct = findViewById(R.id.edtSearchProduct)
        btnCheckout = findViewById(R.id.btnCheckout)
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart)
        
        // Search Results
        cvSearchResults = findViewById(R.id.cvSearchResults)
        rvSearchResults = findViewById(R.id.rvSearchResults)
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

        edtDiscount.addTextChangedListener(createCurrencyWatcher(edtDiscount))
        edtPayment.addTextChangedListener(createCurrencyWatcher(edtPayment))

        edtSearchProduct.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length >= 2) {
                    searchProducts(query)
                } else {
                    hideSearchResults()
                }
            }
        })

        findViewById<Button>(R.id.btnAddProduct).setOnClickListener {
            val query = edtSearchProduct.text.toString()
            if (query.isNotEmpty()) {
                searchProducts(query)
            } else {
                Toast.makeText(this, "Masukkan nama barang", Toast.LENGTH_SHORT).show()
            }
        }

        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang masih kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val discount = getCleanValue(edtDiscount)
            val payment = getCleanValue(edtPayment)
            val totalFinal = subtotal - discount
            if (discount > subtotal) {
                Toast.makeText(this, "Diskon tidak boleh melebihi total!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (payment < totalFinal) {
                Toast.makeText(this, "Uang pembayaran kurang!", Toast.LENGTH_SHORT).show()
            } else {
                saveTransactionAndShowDialog()
            }
        }
        
        // Hide search results when clicking elsewhere
        findViewById<View>(android.R.id.content).setOnClickListener {
            hideSearchResults()
        }
    }

    private fun getCleanValue(view: TextInputEditText): Double {
        val text = view.text.toString().replace("[.,]".toRegex(), "")
        return text.toDoubleOrNull() ?: 0.0
    }

    private fun searchProducts(query: String) {
        lifecycleScope.launch {
            val results = withContext(Dispatchers.IO) { db.productDao().search(query) }
            if (results.isNotEmpty()) {
                showSearchResults(results)
            } else {
                hideSearchResults()
            }
        }
    }

    private fun showSearchResults(products: List<Product>) {
        searchResults.clear()
        searchResults.addAll(products)
        searchAdapter.notifyDataSetChanged()
        cvSearchResults.visibility = View.VISIBLE
    }

    private fun hideSearchResults() {
        cvSearchResults.visibility = View.GONE
    }

    private fun addToCart(product: Product) {
        val existing = cartItems.find { it.productId == product.id }
        if (existing != null) {
            if (existing.qty < product.stock) {
                existing.qty += 1
                existing.subtotal = existing.qty * existing.sellingPrice
            } else {
                Toast.makeText(this, "Stok tidak mencukupi!", Toast.LENGTH_SHORT).show()
            }
        } else {
            cartItems.add(CartItem(
                productId = product.id,
                productCode = product.productCode,
                productName = product.name,
                imagePath = product.imagePath,
                qty = 1,
                sellingPrice = product.sellingPrice,
                costPrice = product.costPrice,
                subtotal = product.sellingPrice
            ))
        }
        cartAdapter.notifyDataSetChanged()
        updateSubtotal()
        updateEmptyState()
        hideSearchResults()
        edtSearchProduct.text?.clear()
    }

    private fun generateTransactionCode(): String {
        val sdf = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
        return "TRX-${sdf.format(Date())}"
    }

    private fun saveTransactionAndShowDialog() {
        val discount = getCleanValue(edtDiscount)
        val payment = getCleanValue(edtPayment)
        val totalFinal = subtotal - discount
        val trxCode = generateTransactionCode()

        val transaction = TransactionEntity(
            transactionCode = trxCode,
            date = System.currentTimeMillis(),
            total = totalFinal,
            payment = payment,
            discount = discount
        )

        val items = cartItems.map { cart ->
            TransactionItem(
                transactionId = 0,
                productId = cart.productId,
                productCode = cart.productCode,
                productName = cart.productName,
                qty = cart.qty,
                price = cart.sellingPrice,
                costPrice = cart.costPrice,
                subtotal = cart.subtotal
            )
        }
        
        val currentCartItems = cartItems.toList()

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repo.saveTransactionWithItems(transaction, items)
                }
                showSuccessDialog(transaction, currentCartItems)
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
        edtPayment.text?.clear()
        edtDiscount.text?.clear()
    }

    private fun calculateTotal() {
        val discount = getCleanValue(edtDiscount)
        val payment = getCleanValue(edtPayment)
        val totalFinal = subtotal - discount
        val change = if (payment >= totalFinal) payment - totalFinal else 0.0
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvTotalTransaction.text = formatter.format(totalFinal)
        tvChangeAmount.text = formatter.format(change)
    }

    private fun setupRecyclerView() {
        // Cart RecyclerView
        cartAdapter = CartAdapter(cartItems,
            onQtyChanged = { position, newQty ->
                lifecycleScope.launch {
                    val item = cartItems[position]
                    val product = withContext(Dispatchers.IO) { db.productDao().getById(item.productId) }
                    if (product != null && newQty <= product.stock) {
                        item.qty = newQty
                        item.subtotal = newQty * item.sellingPrice
                        cartAdapter.notifyItemChanged(position)
                        updateSubtotal()
                    } else {
                        Toast.makeText(this@KasirActivity, "Stok tidak cukup!", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onRemoveClick = { position ->
                cartItems.removeAt(position)
                cartAdapter.notifyItemRemoved(position)
                updateSubtotal()
                updateEmptyState()
            }
        )
        rvCart.layoutManager = LinearLayoutManager(this)
        rvCart.adapter = cartAdapter
        
        // Search Results RecyclerView
        searchAdapter = ProductSelectionAdapter(searchResults) { product ->
            if (product.stock > 0) {
                addToCart(product)
            } else {
                Toast.makeText(this, "Stok habis!", Toast.LENGTH_SHORT).show()
            }
        }
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = searchAdapter
    }

    private fun updateSubtotal() {
        subtotal = cartItems.sumOf { it.subtotal }
        calculateTotal()
    }

    private fun updateEmptyState() {
        if (cartItems.isEmpty()) {
            layoutEmptyCart.visibility = View.VISIBLE
            rvCart.visibility = View.GONE
        } else {
            layoutEmptyCart.visibility = View.GONE
            rvCart.visibility = View.VISIBLE
        }
    }

    private fun showSuccessDialog(transaction: TransactionEntity, items: List<CartItem>) {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_success, null)
        val changeAmount = transaction.payment - transaction.total
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        view.findViewById<TextView>(R.id.tvChangeInfo).text = "Kembalian: ${formatter.format(changeAmount)}"
        view.findViewById<TextView>(R.id.tvTransactionCode).text = "No. Transaksi: ${transaction.transactionCode}"
        view.findViewById<Button>(R.id.btnDone).setOnClickListener { dialog.dismiss() }
        view.findViewById<Button>(R.id.btnPrintPdf).setOnClickListener {
            generateReceiptPdf(transaction, items)
        }
        dialog.setContentView(view)
        dialog.show()
    }

    private fun generateReceiptPdf(transaction: TransactionEntity, items: List<CartItem>) {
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
        canvas.drawText("TOKO SEMBAKO KITA", 150f, yPos, titlePaint)
        yPos += 20f
        paint.textSize = 9f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Jl. Raya Sembako No. 123", 150f, yPos, paint)
        yPos += 15f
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
            val itemInfo = "${item.qty} x ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.sellingPrice)}"
            canvas.drawText(itemInfo, 20f, yPos, paint)
            val subtotalStr = NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.subtotal)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(subtotalStr, 280f, yPos, paint)
            paint.textAlign = Paint.Align.LEFT
            yPos += 15f
        }
        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        yPos += 20f
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
        canvas.drawText("Total Akhir:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(transaction.total)}", 280f, yPos, paint)
        yPos += 15f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Bayar:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(transaction.payment)}", 280f, yPos, paint)
        yPos += 15f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Kembalian:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(transaction.payment - transaction.total)}", 280f, yPos, paint)
        yPos += 30f
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 10f
        paint.isFakeBoldText = true
        canvas.drawText("--- TERIMA KASIH ---", 150f, yPos, paint)
        pdfDocument.finishPage(page)
        val fileName = "Struk_${transaction.transactionCode}.pdf"
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF berhasil disimpan", Toast.LENGTH_SHORT).show()
            openPdf(file)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal mencetak PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun openPdf(file: File) {
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka PDF", Toast.LENGTH_SHORT).show()
        }
    }
}
