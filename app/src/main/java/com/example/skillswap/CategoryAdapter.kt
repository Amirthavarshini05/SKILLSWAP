package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CategoryAdapter(private val categories: List<Category>) :
    RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivIcon: ImageView = itemView.findViewById(R.id.ivCategoryIcon)
        val tvName: TextView = itemView.findViewById(R.id.tvCategoryName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.tvName.text = category.name
        holder.ivIcon.setImageResource(category.iconRes)

        holder.itemView.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("${category.name} Exploration")
                .setMessage("Our AI suggests exploring ${category.name} based on current local trends. There are 25+ mentors available nearby in this category.")
                .setPositiveButton("Browse", null)
                .show()
        }
    }

    override fun getItemCount(): Int = categories.size
}
