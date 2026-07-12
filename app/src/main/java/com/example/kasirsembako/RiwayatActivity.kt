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
    private lateinit var viewModel: TransactionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat)

        rvRiwayat = findViewById(R.id.rvRiwayat)
        edtSearchTrx = findViewById(R.id.edtSearchTrx)
        btnFilterDate = findViewById(R.id.btnFilterDate)

        viewModel = androidx.lifecycle.ViewModelProvider(this).get(TransactionViewModel::class.java)

        setupRecyclerView()
        setupListeners()

        viewModel.transactions.observe(this) { list ->
            adapter.update(list)
        }

        viewModel.loadTransactions()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(mutableListOf()) { trxId ->
            val intent = Intent(this, DetailTransactionActivity::class.java)
            intent.putExtra("TRX_ID", trxId)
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
                // Logic filter pencarian bisa ditambahkan di sini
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
        val now = System.currentTimeMillis()
        val list = mutableListOf<TransactionEntity>()
        // Format baru: id, transactionCode, date, total, payment, discount
        list.add(TransactionEntity(1L, "TRX-20240101-001", now - 86_400_000L, 187000.0, 187000.0, 0.0))
        list.add(TransactionEntity(2L, "TRX-20240101-002", now - 43_200_000L, 45000.0, 50000.0, 0.0))
        list.add(TransactionEntity(3L, "TRX-20240101-003", now - 3_600_000L, 125000.0, 125000.0, 0.0))
        adapter.update(list)
    }
}
