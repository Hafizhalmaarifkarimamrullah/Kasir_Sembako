package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val items: MutableList<CartItem>,
    private val isEditable: Boolean = true,
    private val onQtyChanged: (Int, Int) -> Unit = { _, _ -> },
    private val onRemoveClick: (Int) -> Unit = { _ -> }
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProductCart: ImageView = view.findViewById(R.id.ivProductCart)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvPriceInfo: TextView = view.findViewById(R.id.tvPriceInfo)
        val tvQty: TextView = view.findViewById(R.id.tvQty)
        val tvSubtotal: TextView = view.findViewById(R.id.tvSubtotal)
        val btnPlus: ImageButton = view.findViewById(R.id.btnPlus)
        val btnMinus: ImageButton = view.findViewById(R.id.btnMinus)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemove)
        val layoutQtyControls: View = view.findViewById(R.id.layoutQtyControls)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        holder.tvProductName.text = item.productName
        holder.tvQty.text = item.qty.toString()
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.tvPriceInfo.text = formatter.format(item.sellingPrice)
        holder.tvSubtotal.text = formatter.format(item.subtotal)

        if (!item.imagePath.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(item.imagePath)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.ivProductCart)
        } else {
            holder.ivProductCart.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        if (isEditable) {
            holder.layoutQtyControls.visibility = View.VISIBLE
            holder.btnRemove.visibility = View.VISIBLE
            
            holder.btnPlus.setOnClickListener { onQtyChanged(holder.adapterPosition, item.qty + 1) }
            holder.btnMinus.setOnClickListener { if (item.qty > 1) onQtyChanged(holder.adapterPosition, item.qty - 1) }
            holder.btnRemove.setOnClickListener { onRemoveClick(holder.adapterPosition) }
        } else {
            holder.layoutQtyControls.visibility = View.GONE
            holder.btnRemove.visibility = View.GONE
        }
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<CartItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
