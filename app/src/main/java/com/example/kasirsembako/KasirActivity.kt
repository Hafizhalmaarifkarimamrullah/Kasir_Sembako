package com.example.kasirsembako

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

class KasirActivity : AppCompatActivity() {

    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotalTransaction: TextView
    private lateinit var tvChangeAmount: TextView
    private lateinit var edtDiscount: TextInputEditText
    private lateinit var edtPayment: TextInputEditText
    private lateinit var edtSearchProduct: TextInputEditText
    private lateinit var btnCheckout: Button
    private lateinit var btnAddProduct: Button
    
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()
    private var subtotal: Double = 0.0

    // ViewModel
    private lateinit var checkoutViewModel: CheckoutViewModel
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kasir)

        db = AppDatabase.getInstance(applicationContext)
        checkoutViewModel = androidx.lifecycle.ViewModelProvider(this).get(CheckoutViewModel::class.java)

        initViews()
        setupRecyclerView()
        setupListeners()

        // Observe checkout result and errors
        checkoutViewModel.checkoutResult.observe(this) { id ->
            if (id != null) {
                Toast.makeText(this, "Transaksi tersimpan (id=$id)", Toast.LENGTH_SHORT).show()
                cartItems.clear()
                cartAdapter.notifyDataSetChanged()
                updateSubtotal()
                showSuccessDialog()
                checkoutViewModel.clearResult()
            }
        }
        checkoutViewModel.error.observe(this) { err ->
            if (!err.isNullOrEmpty()) {
                Toast.makeText(this, "Gagal menyimpan transaksi: $err", Toast.LENGTH_LONG).show()
                checkoutViewModel.clearResult()
            }
        }
    }

    private fun initViews() {
        rvCart = findViewById(R.id.rvCart)
        tvTotalTransaction = findViewById(R.id.tvTotalTransaction)
        tvChangeAmount = findViewById(R.id.tvChangeAmount)
        edtDiscount = findViewById(R.id.edtDiscount)
        edtPayment = findViewById(R.id.edtPayment)
        edtSearchProduct = findViewById(R.id.edtSearchProduct)
        btnCheckout = findViewById(R.id.btnCheckout)
        btnAddProduct = findViewById(R.id.btnAddProduct)
    }

    private fun setupListeners() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculateTotal()
            }
        }

        edtDiscount.addTextChangedListener(textWatcher)
        edtPayment.addTextChangedListener(textWatcher)

        edtSearchProduct.setOnKeyListener { _, keyCode, event ->
            if (keyCode == android.view.KeyEvent.KEYCODE_ENTER && event.action == android.view.KeyEvent.ACTION_DOWN) {
                val query = edtSearchProduct.text.toString().trim()
                if (query.isNotEmpty()) {
                    performSearch(query)
                }
                true
            } else {
                false
            }
        }

        btnAddProduct.setOnClickListener {
            showProductSelectionDialog()
        }

        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang kosong!", Toast.LENGTH_SHORT).show()
            } else {
                saveTransactionAndShowDialog()
            }
        }
    }

    private fun performSearch(query: String) {
        lifecycleScope.launch {
            val results = db.productDao().search(query)
            when {
                results.isEmpty() -> {
                    Toast.makeText(this@KasirActivity, "Barang tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
                results.size == 1 -> {
                    // Single result: add to cart with qty dialog
                    showQtyDialog(results[0])
                    edtSearchProduct.setText("")
                }
                else -> {
                    // Multiple results: show selection dialog
                    showSearchResultsDialog(results)
                    edtSearchProduct.setText("")
                }
            }
        }
    }

    private fun showQtyDialog(product: Product) {
        val input = android.widget.EditText(this)
        input.hint = "Qty (default: 1)"
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        android.app.AlertDialog.Builder(this)
            .setTitle("${product.name} - Stok: ${product.stock}")
            .setView(input)
            .setPositiveButton("Tambah") { _, _ ->
                val qty = input.text.toString().toIntOrNull() ?: 1
                if (qty > 0) {
                    if (product.stock < qty) {
                        Toast.makeText(this, "Stok tidak cukup! Tersedia: ${product.stock}", Toast.LENGTH_SHORT).show()
                    } else {
                        val cartItem = CartItem(
                            productId = product.id,
                            productName = product.name,
                            imagePath = null,
                            qty = qty,
                            sellingPrice = product.sellingPrice,
                            subtotal = qty * product.sellingPrice
                        )
                        addCartItem(cartItem)
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showSearchResultsDialog(results: List<Product>) {
        val productNames = results.map { "${it.name} (${it.productCode})" }.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle("Pilih Barang")
            .setItems(productNames) { _, which ->
                showQtyDialog(results[which])
            }
            .show()
    }

    private fun saveTransactionAndShowDialog() {
        val discount = edtDiscount.text.toString().toDoubleOrNull() ?: 0.0
        val payment = edtPayment.text.toString().toDoubleOrNull() ?: 0.0
        val totalFinal = subtotal - discount

        // Validate total
        if (totalFinal <= 0) {
            Toast.makeText(this, "Total harus lebih dari 0!", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate payment
        if (payment < totalFinal) {
            Toast.makeText(this, "Pembayaran kurang! Dibutuhkan Rp ${totalFinal.toLong()}", Toast.LENGTH_SHORT).show()
            return
        }

        // Build transaction and items
        val transaction = TransactionEntity(
            id = 0,
            date = System.currentTimeMillis(),
            total = totalFinal,
            payment = payment,
            discount = discount
        )

        val items = cartItems.map { cart ->
            TransactionItem(
                id = 0,
                transactionId = 0,
            productId = cart.productId,
                qty = cart.qty,
                price = cart.sellingPrice,
                subtotal = cart.subtotal
            )
        }

        // Delegate saving to ViewModel
        checkoutViewModel.checkout(transaction, items)
    }
    private fun calculateTotal() {
        val discount = edtDiscount.text.toString().toDoubleOrNull() ?: 0.0
        val payment = edtPayment.text.toString().toDoubleOrNull() ?: 0.0
        
        val totalFinal = subtotal - discount
        val change = if (payment > totalFinal) payment - totalFinal else 0.0

        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        tvTotalTransaction.text = formatter.format(totalFinal)
        tvChangeAmount.text = formatter.format(change)
    }

    private fun showSuccessDialog() {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_success, null)
        
        val change = tvChangeAmount.text.toString()
        view.findViewById<TextView>(R.id.tvChangeInfo).text = "Kembalian: $change"
        
        view.findViewById<Button>(R.id.btnDone).setOnClickListener {
            dialog.dismiss()
            finish()
        }
        
        dialog.setContentView(view)
        dialog.show()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            cartItems,
            onQtyChanged = { position, newQty ->
                cartItems[position].qty = newQty
                cartItems[position].subtotal = newQty * cartItems[position].sellingPrice
                updateSubtotal()
            },
            onRemoveClick = { position ->
                cartItems.removeAt(position)
                cartAdapter.notifyItemRemoved(position)
                updateSubtotal()
            }
        )
        rvCart.layoutManager = LinearLayoutManager(this)
        rvCart.adapter = cartAdapter
    }

    private fun updateSubtotal() {
        subtotal = cartItems.sumOf { it.subtotal }
        calculateTotal()
    }

    private fun showProductSelectionDialog() {
        val dialog = ProductSelectionDialog { cartItem ->
            addCartItem(cartItem)
        }
        dialog.show(supportFragmentManager, "ProductSelection")
    }

    private fun addCartItem(item: CartItem) {
        // Check if product already exists
        val existing = cartItems.find { it.productId == item.productId }
        if (existing != null) {
            // Increment qty and subtotal
            existing.qty += item.qty
            existing.subtotal = existing.qty * existing.sellingPrice
            cartAdapter.notifyDataSetChanged()
        } else {
            // Add new product
            cartItems.add(item)
            cartAdapter.notifyDataSetChanged()
        }
        updateSubtotal()
        Toast.makeText(this, "${item.productName} ditambahkan", Toast.LENGTH_SHORT).show()
    }
}
