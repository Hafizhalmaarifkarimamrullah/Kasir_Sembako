package com.example.kasirsembako

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddStockPurchaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_stock_purchase)

        val spinnerSupplier: Spinner = findViewById(R.id.spinnerSupplier)
        val spinnerProduct: Spinner = findViewById(R.id.spinnerProduct)
        val btnSave: Button = findViewById(R.id.btnSavePurchase)

        // Dummy Data untuk Spinner
        val suppliers = listOf("Pilih Supplier", "PT. Sembako Makmur", "CV. Beras Sejahtera")
        val products = listOf("Pilih Barang", "Beras Ramos 5kg", "Minyak Goreng 1L")

        spinnerSupplier.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, suppliers)
        spinnerProduct.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, products)

        btnSave.setOnClickListener {
            Toast.makeText(this, "Stok berhasil ditambahkan (Simulasi)", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
