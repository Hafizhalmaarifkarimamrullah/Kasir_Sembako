package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private val products: MutableList<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProduct: ImageView = view.findViewById(R.id.ivProduct)
        val tvNamaBarang: TextView = view.findViewById(R.id.tvNamaBarang)
        val tvKodeBarang: TextView = view.findViewById(R.id.tvKodeBarang)
        val tvStok: TextView = view.findViewById(R.id.tvStok)
        val tvHargaJual: TextView = view.findViewById(R.id.tvHargaJual)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.tvNamaBarang.text = product.name
        holder.tvKodeBarang.text = product.productCode
        holder.tvStok.text = "Stok: ${product.stock}"
        
        // Simuasi Kategori
        holder.tvCategory.text = "Sembako"

        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        holder.tvHargaJual.text = formatter.format(product.sellingPrice)

        // Indikator Stok Menipis
        if (product.stock <= 5) {
            holder.tvStok.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
            holder.tvStok.setBackgroundColor(holder.itemView.context.getColor(android.R.color.white)) // Or some alert color
        } else {
            holder.tvStok.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
        }

        if (product.imagePath != null) {
            holder.ivProduct.clearColorFilter()
        } else {
            holder.ivProduct.setImageResource(android.R.drawable.ic_menu_gallery)
            holder.ivProduct.setColorFilter(holder.itemView.context.getColor(android.R.color.darker_gray))
        }

        holder.itemView.setOnClickListener { onItemClick(product) }
    }

    override fun getItemCount() = products.size

    fun updateList(newList: List<Product>) {
        products.clear()
        products.addAll(newList)
        notifyDataSetChanged()
    }

    fun getItem(position: Int): Product = products[position]

    fun removeAt(position: Int): Product {
        val removed = products.removeAt(position)
        notifyItemRemoved(position)
        return removed
    }

    fun addAt(position: Int, product: Product) {
        products.add(position, product)
        notifyItemInserted(position)
    }
}
