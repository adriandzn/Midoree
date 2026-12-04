package com.example.midori

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MenuAdapter(
    private var itemList: List<MenuItem>,
    private val onItemClick: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemDescription: TextView = itemView.findViewById(R.id.tvItemDescription)
        val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        val btnAdd: Button = itemView.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = itemList[position]
        holder.tvItemName.text = item.foodName
        holder.tvItemDescription.text = item.description

        // Format price
        val price = item.priceAsDouble
        val priceStr = if (price % 1.0 == 0.0) {
            "₱ ${price.toInt()}.00"
        } else {
            "₱ $price"
        }
        holder.tvItemPrice.text = priceStr

        // Resolve drawable image resource name
        val context = holder.itemView.context
        val imageResId = context.resources.getIdentifier(item.image, "drawable", context.packageName)
        if (imageResId != 0) {
            holder.ivItemImage.setImageResource(imageResId)
        } else {
            holder.ivItemImage.setImageResource(R.drawable.matcha_latte) // fallback
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        holder.btnAdd.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = itemList.size

    fun updateData(newItems: List<MenuItem>) {
        itemList = newItems
        notifyDataSetChanged()
    }
}
