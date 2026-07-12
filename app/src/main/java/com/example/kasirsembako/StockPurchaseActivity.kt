package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class StockPurchaseActivity : AppCompatActivity() {

    private lateinit var rvStockPurchase: RecyclerView
    private lateinit var fabAddPurchase: FloatingActionButton
    private lateinit var viewModel: StockPurchaseViewModel
    private lateinit var adapter: StockPurchaseAdapter
    private lateinit var layoutEmpty: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock_purchase)

        viewModel = ViewModelProvider(this).get(StockPurchaseViewModel::class.java)

        rvStockPurchase = findViewById(R.id.rvStockPurchase)
        fabAddPurchase = findViewById(R.id.fabAddPurchase)
        layoutEmpty = findViewById(R.id.layoutEmptyStockPurchase)

        setupRecyclerView()
        observeViewModel()

        fabAddPurchase.setOnClickListener {
            val intent = Intent(this, AddStockPurchaseActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = StockPurchaseAdapter(mutableListOf()) { purchaseId ->
            val intent = Intent(this, DetailStockPurchaseActivity::class.java)
            intent.putExtra("PURCHASE_ID", purchaseId)
            startActivity(intent)
        }
        rvStockPurchase.layoutManager = LinearLayoutManager(this)
        rvStockPurchase.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.purchases.observe(this) { list ->
            adapter.updateList(list)
            layoutEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadPurchases()
    }
}
