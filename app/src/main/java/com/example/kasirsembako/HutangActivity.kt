package com.example.kasirsembako

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HutangActivity : AppCompatActivity() {

    private lateinit var rvHutang: RecyclerView
    private lateinit var viewModel: DebtViewModel
    private lateinit var adapter: DebtAdapter
    private lateinit var edtSearch: TextInputEditText
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var fabAddDebt: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hutang)

        initViews()
        setupViewModel()
        setupRecyclerView()
        setupListeners()
    }

    private fun initViews() {
        rvHutang = findViewById(R.id.rvHutang)
        edtSearch = findViewById(R.id.edtSearchDebt)
        chipGroupFilter = findViewById(R.id.chipGroupFilterDebt)
        fabAddDebt = findViewById(R.id.fabAddDebt)
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this).get(DebtViewModel::class.java)
        viewModel.debts.observe(this) { list ->
            filterData(list)
        }
    }

    private fun setupRecyclerView() {
        adapter = DebtAdapter(mutableListOf()) { debt ->
            if (debt.status == "Lunas") {
                Toast.makeText(this, "Hutang ini sudah lunas", Toast.LENGTH_SHORT).show()
            } else {
                showDebtDetailDialog(debt)
            }
        }
        rvHutang.layoutManager = LinearLayoutManager(this)
        rvHutang.adapter = adapter
    }

    private fun setupListeners() {
        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterData(viewModel.debts.value ?: emptyList())
            }
        })

        chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            filterData(viewModel.debts.value ?: emptyList())
        }

        fabAddDebt.setOnClickListener {
            showAddDebtDialog()
        }
    }

    private fun filterData(list: List<Debt>) {
        val query = edtSearch.text.toString().lowercase()
        val checkedChipId = chipGroupFilter.checkedChipId

        val filteredList = list.filter { debt ->
            val matchQuery = debt.customerName.lowercase().contains(query)
            val matchStatus = when (checkedChipId) {
                R.id.chipUnpaid -> debt.status == "Belum Lunas"
                R.id.chipPaid -> debt.status == "Lunas"
                else -> true 
            }
            matchQuery && matchStatus
        }
        adapter.updateList(filteredList)
    }

    private fun showAddDebtDialog() {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_add_debt, null)
        
        val edtName = view.findViewById<TextInputEditText>(R.id.edtAddCustomerName)
        val edtAmount = view.findViewById<TextInputEditText>(R.id.edtAddDebtAmount)
        val edtDueDate = view.findViewById<TextInputEditText>(R.id.edtAddDueDate)
        val btnSave = view.findViewById<Button>(R.id.btnSaveNewDebt)

        var selectedDueDate: Long? = null

        edtDueDate.setOnClickListener {
            val c = Calendar.getInstance()
            val picker = DatePickerDialog(this, { _, year, month, day ->
                val cal = Calendar.getInstance()
                cal.set(year, month, day)
                selectedDueDate = cal.timeInMillis
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                edtDueDate.setText(sdf.format(cal.time))
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            picker.show()
        }

        btnSave.setOnClickListener {
            val name = edtName.text.toString().trim()
            val amountStr = edtAmount.text.toString().replace("[.,]".toRegex(), "")
            val amount = amountStr.toDoubleOrNull() ?: 0.0

            if (name.isEmpty()) {
                edtName.error = "Nama harus diisi"
                return@setOnClickListener
            }
            if (amount <= 0) {
                Toast.makeText(this, "Nominal tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newDebt = Debt(
                debtCode = "DEBT-${System.currentTimeMillis()}",
                customerName = name,
                totalDebt = amount,
                remainingDebt = amount,
                dueDate = selectedDueDate,
                status = "Belum Lunas"
            )

            viewModel.addDebt(newDebt) {
                runOnUiThread {
                    Toast.makeText(this@HutangActivity, "Hutang berhasil dicatat", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun showDebtDetailDialog(debt: Debt) {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_pay_debt, null)
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        view.findViewById<TextView>(R.id.tvCustomerName).text = debt.customerName
        view.findViewById<TextView>(R.id.tvRemainingDebt).text = formatter.format(debt.remainingDebt)
        
        val edtPayment = view.findViewById<TextInputEditText>(R.id.edtDebtPayment)
        val btnProcess = view.findViewById<Button>(R.id.btnProcessPayment)

        btnProcess.setOnClickListener {
            val amountStr = edtPayment.text.toString().replace("[.,]".toRegex(), "")
            val payAmount = amountStr.toDoubleOrNull() ?: 0.0
            
            if (payAmount <= 0 || payAmount > debt.remainingDebt) {
                Toast.makeText(this, "Nominal tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val newPaid = debt.paidAmount + payAmount
            val newRemaining = debt.totalDebt - newPaid
            
            viewModel.updateDebt(debt.copy(
                paidAmount = newPaid,
                remainingDebt = newRemaining,
                status = if (newRemaining <= 0) "Lunas" else "Belum Lunas"
            )) {
                runOnUiThread {
                    Toast.makeText(this@HutangActivity, "Berhasil dibayar", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }
        dialog.setContentView(view)
        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadDebts()
    }
}
