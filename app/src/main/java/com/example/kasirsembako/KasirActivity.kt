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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.util.Locale

class KasirActivity : AppCompatActivity() {

    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotalTransaction: TextView
    private lateinit var tvChangeAmount: TextView
    private lateinit var edtDiscount: TextInputEditText
    private lateinit var edtPayment: TextInputEditText
    private lateinit var btnCheckout: Button
    
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()
    private var subtotal: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kasir)

        initViews()
        setupRecyclerView()
        setupListeners()
        loadDummyCart()
    }

    private fun initViews() {
        rvCart = findViewById(R.id.rvCart)
        tvTotalTransaction = findViewById(R.id.tvTotalTransaction)
        tvChangeAmount = findViewById(R.id.tvChangeAmount)
        edtDiscount = findViewById(R.id.edtDiscount)
        edtPayment = findViewById(R.id.edtPayment)
        btnCheckout = findViewById(R.id.btnCheckout)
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

        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang kosong!", Toast.LENGTH_SHORT).show()
            } else {
                showSuccessDialog()
            }
        }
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

    private fun loadDummyCart() {
        cartItems.add(CartItem(1, "Beras Ramos 5kg", null, 1, 68000.0, 68000.0))
        cartItems.add(CartItem(2, "Minyak Goreng 1L", null, 2, 17000.0, 34000.0))
        updateSubtotal()
    }
}
