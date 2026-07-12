package com.example.kasirsembako

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SupplierAdapter(
    private var suppliers: List<Supplier>,
    private val onEditClick: (Supplier) -> Unit,
    private val onDeleteClick: (Supplier) -> Unit
) : RecyclerView.Adapter<SupplierAdapter.SupplierViewHolder>() {

    class SupplierViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSupplierName: TextView = view.findViewById(R.id.tvSupplierName)
        val tvSupplierContact: TextView = view.findViewById(R.id.tvSupplierContact)
        val tvSupplierAddress: TextView = view.findViewById(R.id.tvSupplierAddress)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditSupplier)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteSupplier)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupplierViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_supplier, parent, false)
        return SupplierViewHolder(view)
    }

    override fun onBindViewHolder(holder: SupplierViewHolder, position: Int) {
        val supplier = suppliers[position]
        holder.tvSupplierName.text = supplier.name
        holder.tvSupplierContact.text = supplier.phone // Changed from contact to phone
        holder.tvSupplierAddress.text = supplier.address

        holder.btnEdit.setOnClickListener { onEditClick(supplier) }
        holder.btnDelete.setOnClickListener { onDeleteClick(supplier) }
    }

    override fun getItemCount() = suppliers.size

    fun updateList(newList: List<Supplier>) {
        suppliers = newList
        notifyDataSetChanged()
    }
}
