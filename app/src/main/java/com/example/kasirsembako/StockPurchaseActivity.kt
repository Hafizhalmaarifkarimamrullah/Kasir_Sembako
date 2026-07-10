package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class StockPurchaseActivity : AppCompatActivity() {

    private lateinit var rvStockPurchase: RecyclerView
    private lateinit var fabAddPurchase: ExtendedFloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock_purchase)

        rvStockPurchase = findViewById(R.id.rvStockPurchase)
        fabAddPurchase = findViewById(R.id.fabAddPurchase)

        setupRecyclerView()

        fabAddPurchase.setOnClickListener {
            val intent = Intent(this, AddStockPurchaseActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        val dummyPurchases = listOf(
            StockPurchase(1, "PO-20260708-001", "PT. Sembako Makmur", "08 Juli 2026", 1500000.0),
            StockPurchase(2, "PO-20260708-002", "CV. Beras Sejahtera", "08 Juli 2026", 2400000.0)
        )

        rvStockPurchase.layoutManager = LinearLayoutManager(this)
        rvStockPurchase.adapter = StockPurchaseAdapter(dummyPurchases)
    }
}
