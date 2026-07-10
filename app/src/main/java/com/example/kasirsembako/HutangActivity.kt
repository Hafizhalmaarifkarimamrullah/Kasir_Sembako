package com.example.kasirsembako

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HutangActivity : AppCompatActivity() {

    private lateinit var rvHutang: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hutang)

        rvHutang = findViewById(R.id.rvHutang)
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        // Data Dummy Hutang Pelanggan
        val dummyDebts = listOf(
            Debt(1, "Pak Budi", 150000.0, "15 Juli 2026", "Belum Lunas"),
            Debt(2, "Ibu Sari", 45000.0, "10 Juli 2026", "Belum Lunas"),
            Debt(3, "Toko Sebelah", 500000.0, "20 Juli 2026", "Belum Lunas")
        )

        rvHutang.layoutManager = LinearLayoutManager(this)
        rvHutang.adapter = DebtAdapter(dummyDebts)
    }
}
