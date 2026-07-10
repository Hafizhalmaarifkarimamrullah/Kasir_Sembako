package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val transactions: List<Transaction>,
    private val onItemClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTransactionCode: TextView = view.findViewById(R.id.tvPurchaseCode)
        val tvTransactionDate: TextView = view.findViewById(R.id.tvPurchaseDate)
        val tvTotalAmount: TextView = view.findViewById(R.id.tvTotalAmount)
        val tvStatus: TextView = view.findViewById(R.id.tvSupplierName) // Reusing field for status
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stock_purchase, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.tvTransactionCode.text = transaction.transactionCode
        holder.tvTransactionDate.text = transaction.date
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        holder.tvTotalAmount.text = formatter.format(transaction.totalAmount)

        if (transaction.isVoided) {
            holder.tvStatus.text = "DIBATALKAN (VOID)"
            holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
        } else {
            holder.tvStatus.text = "Pembayaran: ${transaction.paymentType}"
            holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
        }

        holder.itemView.setOnClickListener { onItemClick(transaction) }
    }

    override fun getItemCount() = transactions.size
}
