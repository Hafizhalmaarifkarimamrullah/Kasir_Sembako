package com.example.kasirsembako

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class DetailStockPurchaseActivity : AppCompatActivity() {

    private lateinit var viewModel: StockPurchaseViewModel
    private var purchaseId: Long = -1L
    private lateinit var rvItems: RecyclerView
    private lateinit var adapter: AddStockPurchaseItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_stock_purchase)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        purchaseId = intent.getLongExtra("PURCHASE_ID", -1L)
        if (purchaseId == -1L) {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        viewModel = ViewModelProvider(this).get(StockPurchaseViewModel::class.java)
        
        setupRecyclerView()
        loadData()
    }

    private fun setupRecyclerView() {
        rvItems = findViewById(R.id.rvPurchaseItems)
        // We reuse the same adapter but pass an empty lambda for removal because it shouldn't happen here
        adapter = AddStockPurchaseItemAdapter(mutableListOf()) { _ -> }
        rvItems.layoutManager = LinearLayoutManager(this)
        rvItems.adapter = adapter
    }

    private fun loadData() {
        lifecycleScope.launch {
            val db = AppDatabase.getInstance(this@DetailStockPurchaseActivity)
            val repo = StockPurchaseRepository(db)
            val data = repo.getPurchaseWithItems(purchaseId)
            
            data?.let {
                runOnUiThread {
                    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                    val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
                    
                    findViewById<TextView>(R.id.tvDetailPurchaseCode).text = it.purchase.purchaseCode
                    findViewById<TextView>(R.id.tvDetailPurchaseDate).text = sdf.format(Date(it.purchase.date))
                    findViewById<TextView>(R.id.tvDetailSupplierName).text = it.purchase.supplierName
                    findViewById<TextView>(R.id.tvDetailTotalAmount).text = formatter.format(it.purchase.totalAmount)
                    
                    adapter = AddStockPurchaseItemAdapter(it.items.toMutableList()) { _ -> }
                    rvItems.adapter = adapter
                }
            }
        }
    }
}
