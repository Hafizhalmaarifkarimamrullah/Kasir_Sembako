package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class AddStockPurchaseItemAdapter(
    private val items: MutableList<StockPurchaseItem>,
    private val onRemoveClick: (Int) -> Unit
) : RecyclerView.Adapter<AddStockPurchaseItemAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvItemName)
        val tvDetails: TextView = view.findViewById(R.id.tvItemDetails)
        val tvSubtotal: TextView = view.findViewById(R.id.tvItemSubtotal)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemoveItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_add_stock_purchase, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvName.text = item.productName
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.tvDetails.text = "${item.qty} x ${formatter.format(item.costPrice)}"
        holder.tvSubtotal.text = formatter.format(item.subtotal)
        
        holder.btnRemove.setOnClickListener { onRemoveClick(position) }
    }

    override fun getItemCount(): Int = items.size

    fun addItem(item: StockPurchaseItem) {
        items.add(item)
        notifyItemInserted(items.size - 1)
    }

    fun removeItem(position: Int) {
        items.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, items.size)
    }
}
