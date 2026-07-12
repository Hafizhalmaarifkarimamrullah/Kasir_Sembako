package com.example.kasirsembako

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class ProductSelectionDialog(private val onProductAdd: (CartItem) -> Unit) : BottomSheetDialogFragment() {

    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.bottom_sheet_product_selection, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getInstance(requireContext())

        val rvProductSelect = view.findViewById<RecyclerView>(R.id.rvProductSelect)
        rvProductSelect.layoutManager = LinearLayoutManager(requireContext())

        lifecycleScope.launch {
            val products = db.productDao().getAll()
            val adapter = ProductSelectionAdapter(products) { product ->
                showQtyDialog(product)
            }
            rvProductSelect.adapter = adapter
        }
    }

    private fun showQtyDialog(product: Product) {
        val input = EditText(requireContext())
        input.hint = "Masukkan Qty (default: 1)"
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        AlertDialog.Builder(requireContext())
            .setTitle("Berapa qty?")
            .setView(input)
            .setPositiveButton("Tambah") { _, _ ->
                val qty = input.text.toString().toIntOrNull() ?: 1
                if (qty > 0) {
                    val cartItem = CartItem(
                        productId = product.id,
                        productCode = product.productCode,
                        productName = product.name,
                        imagePath = product.imagePath,
                        qty = qty,
                        sellingPrice = product.sellingPrice,
                        costPrice = product.costPrice,
                        subtotal = qty * product.sellingPrice
                    )
                    onProductAdd(cartItem)
                    dismiss()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
