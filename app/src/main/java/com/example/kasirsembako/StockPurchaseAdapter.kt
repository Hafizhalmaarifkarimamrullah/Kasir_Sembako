package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class StockPurchaseAdapter(private val purchases: List<StockPurchase>) :
    RecyclerView.Adapter<StockPurchaseAdapter.PurchaseViewHolder>() {

    class PurchaseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPurchaseCode: TextView = view.findViewById(R.id.tvPurchaseCode)
        val tvPurchaseDate: TextView = view.findViewById(R.id.tvPurchaseDate)
        val tvSupplierName: TextView = view.findViewById(R.id.tvSupplierName)
        val tvTotalAmount: TextView = view.findViewById(R.id.tvTotalAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PurchaseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stock_purchase, parent, false)
        return PurchaseViewHolder(view)
    }

    override fun onBindViewHolder(holder: PurchaseViewHolder, position: Int) {
        val purchase = purchases[position]
        holder.tvPurchaseCode.text = purchase.purchaseCode
        holder.tvPurchaseDate.text = purchase.date
        holder.tvSupplierName.text = purchase.supplierName
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        holder.tvTotalAmount.text = formatter.format(purchase.totalAmount)
    }

    override fun getItemCount() = purchases.size
}
