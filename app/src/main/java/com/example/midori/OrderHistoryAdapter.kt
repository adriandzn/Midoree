package com.example.midori

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OrderHistoryAdapter(
    private var orderList: List<OrderHistoryItem>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderNumberOH: TextView = itemView.findViewById(R.id.tvOrderNumberOH)
        val tvOrderBadgeOH: TextView = itemView.findViewById(R.id.tvOrderBadgeOH)
        val tvOrderDateOH: TextView = itemView.findViewById(R.id.tvOrderDateOH)
        val tvOrderItemOH: TextView = itemView.findViewById(R.id.tvOrderItemOH)
        val btnViewDetailsOH: TextView = itemView.findViewById(R.id.btnViewDetailsOH)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_history, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val item = orderList[position]

        val shortId = item.orderId.takeLast(6).uppercase()
        holder.tvOrderNumberOH.text = "#$shortId"
        holder.tvOrderDateOH.text = item.orderDate

        val isRedeem = item.orderType.lowercase() == "redeem"

        // Build items summary text
        if (item.items.isNotEmpty()) {
            // Displays the first item of the order
            val firstItem = item.items.first()
            val firstName = firstItem["foodName"] as? String ?: "Item"
            val firstQty = (firstItem["quantity"] as? Number)?.toInt() ?: 1

            val itemSummary = if (item.items.size == 1) {
                "$firstQty × $firstName"
            } else {
                "$firstQty × $firstName + ${item.items.size - 1} more"
            }
            holder.tvOrderItemOH.text = itemSummary
        } else {
            holder.tvOrderItemOH.text = "Order Items"
        }

        if (isRedeem) {
            val pts = if (item.pointsUsed.isNotEmpty()) item.pointsUsed else "0"
            holder.tvOrderBadgeOH.text = "$pts pts"

            // Redeem orders cannot be viewed in full details
            holder.btnViewDetailsOH.visibility = View.GONE
            holder.itemView.setOnClickListener(null)
            holder.itemView.isClickable = false
        } else {
            holder.tvOrderBadgeOH.text = "₱${"%.2f".format(item.totalAmount)}"

            // Regular orders can be viewed in full details
            holder.btnViewDetailsOH.visibility = View.VISIBLE

            holder.itemView.setOnClickListener { onItemClick(item.orderId) }
            holder.btnViewDetailsOH.setOnClickListener { onItemClick(item.orderId) }
        }
    }

    override fun getItemCount(): Int = orderList.size

    fun updateData(newOrders: List<OrderHistoryItem>) {
        orderList = newOrders
        notifyDataSetChanged()
    }
}
