package com.example.kasirsembako

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DebtAdapter(
    private var debts: List<Debt>,
    private val onItemClick: (Debt) -> Unit
) : RecyclerView.Adapter<DebtAdapter.DebtViewHolder>() {

    class DebtViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvDebtStatus: TextView = view.findViewById(R.id.tvDebtStatus)
        val tvDueDate: TextView = view.findViewById(R.id.tvDueDate)
        val tvDebtAmount: TextView = view.findViewById(R.id.tvDebtAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DebtViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_debt, parent, false)
        return DebtViewHolder(view)
    }

    override fun onBindViewHolder(holder: DebtViewHolder, position: Int) {
        val debt = debts[position]
        holder.tvCustomerName.text = debt.customerName
        holder.tvDebtStatus.text = debt.status
        
        if (debt.status == "Lunas") {
            holder.tvDebtStatus.setTextColor(Color.parseColor("#16A34A"))
        } else {
            holder.tvDebtStatus.setTextColor(Color.parseColor("#DC2626"))
        }

        if (debt.dueDate != null) {
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            holder.tvDueDate.text = "Jatuh Tempo: ${sdf.format(Date(debt.dueDate))}"
            holder.tvDueDate.visibility = View.VISIBLE
        } else {
            holder.tvDueDate.visibility = View.GONE
        }
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.tvDebtAmount.text = formatter.format(debt.remainingDebt)

        holder.itemView.setOnClickListener { onItemClick(debt) }
    }

    override fun getItemCount() = debts.size

    fun updateList(newList: List<Debt>) {
        debts = newList
        notifyDataSetChanged()
    }
}
