package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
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
        
        // Tampilkan kategori asli dari database
        holder.tvCategory.text = product.category

        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.tvHargaJual.text = formatter.format(product.sellingPrice)

        // Indikator Stok Menipis
        if (product.stock <= 5) {
            holder.tvStok.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
        } else {
            holder.tvStok.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
        }

        // Load Gambar dengan Glide
        Glide.with(holder.itemView.context)
            .load(product.imagePath)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .centerCrop()
            .into(holder.ivProduct)
        
        // Hapus color filter jika ada gambar, berikan jika tidak ada
        if (product.imagePath.isNullOrEmpty()) {
            holder.ivProduct.setColorFilter(holder.itemView.context.getColor(android.R.color.darker_gray))
        } else {
            holder.ivProduct.clearColorFilter()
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
