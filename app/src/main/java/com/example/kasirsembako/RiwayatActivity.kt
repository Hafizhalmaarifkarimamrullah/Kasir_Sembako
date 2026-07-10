package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText

class RiwayatActivity : AppCompatActivity() {

    private lateinit var rvRiwayat: RecyclerView
    private lateinit var edtSearchTrx: TextInputEditText
    private lateinit var btnFilterDate: MaterialButton
    private lateinit var adapter: TransactionAdapter
    private val allTransactions = mutableListOf<Transaction>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat)

        rvRiwayat = findViewById(R.id.rvRiwayat)
        edtSearchTrx = findViewById(R.id.edtSearchTrx)
        btnFilterDate = findViewById(R.id.btnFilterDate)

        setupRecyclerView()
        setupListeners()
        loadDummyData()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(allTransactions) { transaction ->
            // Buka Detail Transaksi
            val intent = Intent(this, DetailTransactionActivity::class.java)
            intent.putExtra("TRX_CODE", transaction.transactionCode)
            startActivity(intent)
        }
        rvRiwayat.layoutManager = LinearLayoutManager(this)
        rvRiwayat.adapter = adapter
    }

    private fun setupListeners() {
        edtSearchTrx.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                // Simulasi filter pencarian
            }
        })

        btnFilterDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Pilih Rentang Tanggal")
                .build()
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }
    }

    private fun loadDummyData() {
        allTransactions.add(Transaction(1, "TRX-20260708-001", "08 Juli 2026 14:30", 187000.0, "Tunai", "Admin"))
        allTransactions.add(Transaction(2, "TRX-20260708-002", "08 Juli 2026 15:15", 45000.0, "Hutang", "Admin", true))
        allTransactions.add(Transaction(3, "TRX-20260708-003", "08 Juli 2026 16:00", 125000.0, "Tunai", "Admin"))
        adapter.notifyDataSetChanged()
    }
}
