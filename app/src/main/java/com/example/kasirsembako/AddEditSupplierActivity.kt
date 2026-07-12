package com.example.kasirsembako

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.textfield.TextInputEditText

class AddEditSupplierActivity : AppCompatActivity() {

    private lateinit var edtSupplierCode: TextInputEditText
    private lateinit var edtSupplierName: TextInputEditText
    private lateinit var edtSupplierContact: TextInputEditText
    private lateinit var edtSupplierAddress: TextInputEditText
    private lateinit var btnSaveSupplier: Button
    private lateinit var viewModel: SupplierViewModel
    private var editingSupplierId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_supplier)

        viewModel = ViewModelProvider(this).get(SupplierViewModel::class.java)

        edtSupplierCode = findViewById(R.id.edtSupplierCode)
        edtSupplierName = findViewById(R.id.edtSupplierName)
        edtSupplierContact = findViewById(R.id.edtSupplierContact)
        edtSupplierAddress = findViewById(R.id.edtSupplierAddress)
        btnSaveSupplier = findViewById(R.id.btnSaveSupplier)

        editingSupplierId = intent.getIntExtra("SUPPLIER_ID", -1)
        if (editingSupplierId != -1) {
            setupEditMode()
        } else {
            // Default code for new supplier
            edtSupplierCode.setText("SPL-${System.currentTimeMillis() % 10000}")
        }

        btnSaveSupplier.setOnClickListener {
            if (validateInput()) {
                saveSupplier()
            }
        }
    }

    private fun setupEditMode() {
        findViewById<TextView>(R.id.tvTitleSupplier).text = "Edit Supplier"
        btnSaveSupplier.text = "Perbarui Supplier"
        
        viewModel.suppliers.observe(this) { list ->
            val supplier = list.find { it.id == editingSupplierId }
            supplier?.let {
                edtSupplierCode.setText(it.supplierCode)
                edtSupplierName.setText(it.name)
                edtSupplierContact.setText(it.phone)
                edtSupplierAddress.setText(it.address)
            }
        }
        viewModel.loadSuppliers()
    }

    private fun saveSupplier() {
        val code = edtSupplierCode.text.toString().trim()
        val name = edtSupplierName.text.toString().trim()
        val phone = edtSupplierContact.text.toString().trim()
        val address = edtSupplierAddress.text.toString().trim()

        val supplier = Supplier(
            id = if (editingSupplierId != -1) editingSupplierId else 0,
            supplierCode = code,
            name = name,
            phone = phone,
            address = address
        )

        if (editingSupplierId != -1) {
            viewModel.updateSupplier(supplier) {
                runOnUiThread {
                    Toast.makeText(this, "Supplier diperbarui", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        } else {
            viewModel.addSupplier(supplier) {
                runOnUiThread {
                    Toast.makeText(this, "Supplier ditambahkan", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun validateInput(): Boolean {
        if (edtSupplierName.text.isNullOrBlank()) {
            edtSupplierName.error = "Nama supplier wajib diisi"
            return false
        }
        if (edtSupplierCode.text.isNullOrBlank()) {
            edtSupplierCode.error = "Kode supplier wajib diisi"
            return false
        }
        return true
    }
}
