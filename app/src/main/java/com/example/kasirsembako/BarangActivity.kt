package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class BarangActivity : AppCompatActivity() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var fabAdd: ExtendedFloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang)

        rvBarang = findViewById(R.id.rvBarang)
        fabAdd = findViewById(R.id.fabAdd)

        setupRecyclerView()

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditBarangActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        val dummyProducts = listOf(
            Product(1, "BRG-001", "Beras Ramos 5kg", null, 25, "Pcs", 60000.0, 68000.0),
            Product(2, "BRG-002", "Minyak Goreng 1L", null, 5, "Btl", 14000.0, 17000.0),
            Product(3, "BRG-003", "Gula Pasir 1kg", null, 30, "Kg", 15000.0, 18000.0),
            Product(4, "BRG-004", "Telur Ayam 1kg", null, 2, "Kg", 24000.0, 28000.0),
            Product(5, "BRG-005", "Terigu Segitiga 1kg", null, 20, "Pcs", 10000.0, 12500.0)
        )

        rvBarang.layoutManager = LinearLayoutManager(this)
        // Menambahkan lambda klik untuk memperbaiki error parameter
        rvBarang.adapter = ProductAdapter(dummyProducts) { product ->
            val intent = Intent(this, DetailBarangActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            startActivity(intent)
        }
    }
}
