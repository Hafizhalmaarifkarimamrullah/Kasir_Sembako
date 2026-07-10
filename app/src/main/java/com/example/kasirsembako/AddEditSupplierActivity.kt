package com.example.kasirsembako

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class AddEditSupplierActivity : AppCompatActivity() {

    private lateinit var edtSupplierName: TextInputEditText
    private lateinit var edtSupplierContact: TextInputEditText
    private lateinit var edtSupplierAddress: TextInputEditText
    private lateinit var btnSaveSupplier: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_supplier)

        edtSupplierName = findViewById(R.id.edtSupplierName)
        edtSupplierContact = findViewById(R.id.edtSupplierContact)
        edtSupplierAddress = findViewById(R.id.edtSupplierAddress)
        btnSaveSupplier = findViewById(R.id.btnSaveSupplier)

        btnSaveSupplier.setOnClickListener {
            if (validateInput()) {
                Toast.makeText(this, "Supplier berhasil disimpan (Simulasi)", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun validateInput(): Boolean {
        if (edtSupplierName.text.isNullOrBlank()) {
            edtSupplierName.error = "Nama supplier wajib diisi"
            return false
        }
        return true
    }
}
