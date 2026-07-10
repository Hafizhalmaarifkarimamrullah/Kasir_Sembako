package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class SupplierActivity : AppCompatActivity() {

    private lateinit var rvSupplier: RecyclerView
    private lateinit var fabAddSupplier: ExtendedFloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_supplier)

        rvSupplier = findViewById(R.id.rvSupplier)
        fabAddSupplier = findViewById(R.id.fabAddSupplier)

        setupRecyclerView()

        fabAddSupplier.setOnClickListener {
            val intent = Intent(this, AddEditSupplierActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        val dummySuppliers = listOf(
            Supplier(1, "PT. Sembako Makmur", "08123456789", "Jl. Industri No. 10, Jakarta"),
            Supplier(2, "CV. Beras Sejahtera", "08556677889", "Jl. Tani Mulya No. 5, Karawang"),
            Supplier(3, "Distributor Minyak Kita", "08112233445", "Kawasan Pergudangan Blok B, Bekasi")
        )

        rvSupplier.layoutManager = LinearLayoutManager(this)
        rvSupplier.adapter = SupplierAdapter(
            dummySuppliers,
            onEditClick = { supplier ->
                val intent = Intent(this, AddEditSupplierActivity::class.java)
                // Pass data to edit
                startActivity(intent)
            },
            onDeleteClick = { supplier ->
                Toast.makeText(this, "Menghapus ${supplier.name}...", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
