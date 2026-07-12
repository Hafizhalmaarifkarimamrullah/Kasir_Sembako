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

class ProductSelectionAdapter(
    private val products: List<Product>,
    private val onAddClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductSelectionAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivProduct: ImageView = view.findViewById(R.id.ivProduct)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvProductPrice: TextView = view.findViewById(R.id.tvProductPrice)
        val tvProductStock: TextView = view.findViewById(R.id.tvProductStock)
        val btnAddToCart: View = view.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_product_select, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val product = products[position]
        holder.tvProductName.text = product.name
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.tvProductPrice.text = formatter.format(product.sellingPrice)
        holder.tvProductStock.text = "Stok: ${product.stock}"

        Glide.with(holder.itemView.context)
            .load(product.imagePath)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(holder.ivProduct)
        
        holder.btnAddToCart.setOnClickListener { onAddClick(product) }
        holder.itemView.setOnClickListener { onAddClick(product) }
    }

    override fun getItemCount(): Int = products.size
}
