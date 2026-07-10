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

class DetailTransactionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_transaction)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val trxCode = intent.getStringExtra("TRX_CODE") ?: "Unknown"
        findViewById<TextView>(R.id.tvDetailTrxCode).text = trxCode

        setupRecyclerView()
        setupActions()
        displayDummyData()
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvTransactionItems)
        rv.layoutManager = LinearLayoutManager(this)
        // Using CartAdapter for dummy items list
        val dummyItems = mutableListOf(
            CartItem(1, "Beras Ramos 5kg", null, 2, 68000.0, 136000.0),
            CartItem(2, "Minyak Goreng 1L", null, 3, 17000.0, 51000.0)
        )
        rv.adapter = CartAdapter(dummyItems, { _, _ -> }, { _ -> })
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

    private fun displayDummyData() {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        findViewById<TextView>(R.id.tvSubtotal).text = formatter.format(187000.0)
        findViewById<TextView>(R.id.tvDiscount).text = formatter.format(0.0)
        findViewById<TextView>(R.id.tvTotalFinal).text = formatter.format(187000.0)
    }
}
