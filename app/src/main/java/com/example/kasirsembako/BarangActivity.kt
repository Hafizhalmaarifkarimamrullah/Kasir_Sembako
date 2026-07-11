package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class BarangActivity : AppCompatActivity() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang)

        rvBarang = findViewById(R.id.rvBarang)
        fabAdd = findViewById(R.id.fabAdd)

        // ViewModel
        viewModel = ViewModelProvider(this).get(ProductViewModel::class.java)

        // Adapter with mutable list
        adapter = ProductAdapter(mutableListOf()) { product ->
            val intent = Intent(this, DetailBarangActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            startActivity(intent)
        }

        rvBarang.layoutManager = LinearLayoutManager(this)
        rvBarang.adapter = adapter

        viewModel.products.observe(this) { list ->
            adapter.updateList(list)
        }

        // Swipe to delete with undo
        val itemTouchCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.adapterPosition
                val removed = adapter.getItem(pos)

                // Show confirmation dialog before deleting
                MaterialAlertDialogBuilder(this@BarangActivity)
                    .setTitle("Hapus Barang")
                    .setMessage("Yakin ingin menghapus '${removed.name}'?")
                    .setPositiveButton("Hapus") { _, _ ->
                        // perform delete
                        adapter.removeAt(pos)
                        viewModel.deleteProduct(removed) {
                            // no-op
                        }

                        val root = findViewById<android.view.View>(android.R.id.content)
                        val sb = Snackbar.make(root, "${removed.name} dihapus", Snackbar.LENGTH_LONG)
                        sb.setAction("Undo") {
                            // re-add to DB and refresh
                            viewModel.addProduct(removed) { _ ->
                                viewModel.loadProducts()
                            }
                        }
                        sb.show()
                    }
                    .setNegativeButton("Batal") { _, _ ->
                        // restore item in adapter
                        adapter.notifyItemChanged(pos)
                    }
                    .setOnCancelListener {
                        adapter.notifyItemChanged(pos)
                    }
                    .show()
            }
        }
        ItemTouchHelper(itemTouchCallback).attachToRecyclerView(rvBarang)

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditBarangActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh product list whenever returning to this screen
        viewModel.loadProducts()
    }
}
