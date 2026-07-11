package com.example.kasirsembako

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class DetailTransactionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_transaction)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val trxId = intent.getLongExtra("TRX_ID", -1L)
        if (trxId == -1L) {
            Toast.makeText(this, "Transaksi tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        setupActions()
        loadTransaction(trxId)
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvTransactionItems)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = CartAdapter(mutableListOf(), { _, _ -> }, { _ -> })
    }

    private fun setupActions() {
        findViewById<MaterialButton>(R.id.btnVoid).setOnClickListener {
            Toast.makeText(this, "Transaksi Berhasil Dibatalkan (Void)", Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<MaterialButton>(R.id.btnPrintAgain).setOnClickListener {
            Toast.makeText(this, "Mencetak Ulang Struk ke PDF...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadTransaction(trxId: Long) {
        val db = AppDatabase.getInstance(applicationContext)
        val repo = TransactionRepository(db)
        lifecycleScope.launch {
            val tw = repo.getTransactionWithItems(trxId)
            if (tw == null) {
                Toast.makeText(this@DetailTransactionActivity, "Transaksi tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            // Display header
            val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            findViewById<TextView>(R.id.tvDetailTrxCode).text = "TRX-${tw.transaction.id}"
            findViewById<TextView>(R.id.tvSubtotal).text = formatter.format(tw.transaction.total)
            findViewById<TextView>(R.id.tvDiscount).text = formatter.format(tw.transaction.discount)
            findViewById<TextView>(R.id.tvTotalFinal).text = formatter.format(tw.transaction.total)

            // Map items to CartItem (try to resolve product name) via repository
            val cartItems = mutableListOf<CartItem>()
            for (it in tw.items) {
                val product = repo.getProductById(it.productId)
                val name = product?.name ?: "Product #${it.productId}"
                cartItems.add(CartItem(it.productId, name, null, it.qty, it.price, it.subtotal))
            }

            (findViewById<RecyclerView>(R.id.rvTransactionItems).adapter as CartAdapter).update(cartItems)
        }
    }
}
