package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class DebtAdapter(private val debts: List<Debt>) :
    RecyclerView.Adapter<DebtAdapter.DebtViewHolder>() {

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
        holder.tvDueDate.text = "Jatuh Tempo: ${debt.dueDate}"
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        holder.tvDebtAmount.text = formatter.format(debt.amount)
    }

    override fun getItemCount() = debts.size
}
