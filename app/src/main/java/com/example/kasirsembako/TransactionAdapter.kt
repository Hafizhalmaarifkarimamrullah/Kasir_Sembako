package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val items: MutableList<TransactionEntity>,
    private val onItemClick: (Long) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTrxTitle: TextView = view.findViewById(R.id.tvTrxTitle)
        val tvTrxMeta: TextView = view.findViewById(R.id.tvTrxMeta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val trx = items[position]
        val code = "TRX-${trx.id}"
        holder.tvTrxTitle.text = code

        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val dateStr = java.text.SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(java.util.Date(trx.date))
        val meta = "$dateStr — ${if (trx.payment >= trx.total) "Tunai" else "Hutang"} — ${formatter.format(trx.total)}"
        holder.tvTrxMeta.text = meta

        holder.itemView.setOnClickListener { onItemClick(trx.id) }
    }

    override fun getItemCount(): Int = items.size

    fun update(list: List<TransactionEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
}
