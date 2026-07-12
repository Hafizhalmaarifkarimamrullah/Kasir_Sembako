package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SupplierActivity : AppCompatActivity() {

    private lateinit var rvSupplier: RecyclerView
    private lateinit var fabAddSupplier: ExtendedFloatingActionButton
    private lateinit var viewModel: SupplierViewModel
    private lateinit var adapter: SupplierAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_supplier)

        viewModel = ViewModelProvider(this).get(SupplierViewModel::class.java)

        rvSupplier = findViewById(R.id.rvSupplier)
        fabAddSupplier = findViewById(R.id.fabAddSupplier)

        setupRecyclerView()

        viewModel.suppliers.observe(this) { list ->
            adapter.updateList(list)
        }

        fabAddSupplier.setOnClickListener {
            val intent = Intent(this, AddEditSupplierActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = SupplierAdapter(
            mutableListOf(),
            onEditClick = { supplier ->
                val intent = Intent(this, AddEditSupplierActivity::class.java)
                intent.putExtra("SUPPLIER_ID", supplier.id)
                startActivity(intent)
            },
            onDeleteClick = { supplier ->
                showDeleteConfirmation(supplier)
            }
        )
        rvSupplier.layoutManager = LinearLayoutManager(this)
        rvSupplier.adapter = adapter
    }

    private fun showDeleteConfirmation(supplier: Supplier) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Supplier")
            .setMessage("Yakin ingin menghapus supplier '${supplier.name}'?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteSupplier(supplier) {
                    runOnUiThread {
                        Toast.makeText(this, "Supplier berhasil dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadSuppliers()
    }
}
