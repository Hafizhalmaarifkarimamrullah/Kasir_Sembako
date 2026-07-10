package com.example.kasirsembako

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.NumberFormat
import java.util.Locale

class AddEditBarangActivity : AppCompatActivity() {

    private lateinit var edtProductCode: TextInputEditText
    private lateinit var edtProductName: TextInputEditText
    private lateinit var edtStock: TextInputEditText
    private lateinit var edtUnit: TextInputEditText
    private lateinit var edtCostPrice: TextInputEditText
    private lateinit var edtSellingPrice: TextInputEditText
    private lateinit var tvProfit: TextView
    private lateinit var btnSave: Button
    private lateinit var cardPhoto: MaterialCardView
    private lateinit var ivProductPreview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_barang)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        edtProductCode = findViewById(R.id.edtProductCode)
        edtProductName = findViewById(R.id.edtProductName)
        edtStock = findViewById(R.id.edtStock)
        edtUnit = findViewById(R.id.edtUnit)
        edtCostPrice = findViewById(R.id.edtCostPrice)
        edtSellingPrice = findViewById(R.id.edtSellingPrice)
        tvProfit = findViewById(R.id.tvProfit)
        btnSave = findViewById(R.id.btnSave)
        cardPhoto = findViewById(R.id.cardPhoto)
        ivProductPreview = findViewById(R.id.ivProductPreview)
    }

    private fun setupListeners() {
        // Simulasi Pilih Foto
        cardPhoto.setOnClickListener {
            Toast.makeText(this, "Membuka Galeri... (Simulasi)", Toast.LENGTH_SHORT).show()
        }

        val priceWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculateProfit()
            }
        }

        edtCostPrice.addTextChangedListener(priceWatcher)
        edtSellingPrice.addTextChangedListener(priceWatcher)

        btnSave.setOnClickListener {
            if (validateInput()) {
                // Simulasi Loading & Simpan
                btnSave.isEnabled = false
                btnSave.text = "Menyimpan..."
                
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    Toast.makeText(this, "Barang berhasil disimpan", Toast.LENGTH_SHORT).show()
                    finish()
                }, 1000)
            }
        }
    }

    private fun calculateProfit() {
        val cost = edtCostPrice.text.toString().toDoubleOrNull() ?: 0.0
        val selling = edtSellingPrice.text.toString().toDoubleOrNull() ?: 0.0
        val profit = selling - cost

        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        tvProfit.text = formatter.format(profit)
        
        if (profit < 0) {
            tvProfit.setTextColor(getColor(android.R.color.holo_red_dark))
        } else {
            tvProfit.setTextColor(getColor(android.R.color.holo_green_dark))
        }
    }

    private fun validateInput(): Boolean {
        var isValid = true
        
        if (edtProductName.text.isNullOrBlank()) {
            (edtProductName.parent.parent as TextInputLayout).error = "Nama barang wajib diisi"
            isValid = false
        } else {
            (edtProductName.parent.parent as TextInputLayout).error = null
        }

        if (edtCostPrice.text.isNullOrBlank()) {
            (edtCostPrice.parent.parent as TextInputLayout).error = "Harga modal wajib diisi"
            isValid = false
        } else {
            (edtCostPrice.parent.parent as TextInputLayout).error = null
        }

        return isValid
    }
}
