package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

class SkillAdapter(private val skillList: List<Skill>) :
    RecyclerView.Adapter<SkillAdapter.SkillViewHolder>() {

    class SkillViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvSkillName: TextView = itemView.findViewById(R.id.tvSkillName)
        val tvSkillDesc: TextView = itemView.findViewById(R.id.tvSkillDesc)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvLevel: TextView = itemView.findViewById(R.id.tvLevel)
        val chipCategory: Chip = itemView.findViewById(R.id.chipCategory)
        val btnRequest: MaterialButton = itemView.findViewById(R.id.btnRequest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_skill, parent, false)
        return SkillViewHolder(view)
    }

    override fun onBindViewHolder(holder: SkillViewHolder, position: Int) {
        val skill = skillList[position]
        holder.tvUserName.text = skill.userName
        holder.tvSkillName.text = skill.skillName
        holder.tvSkillDesc.text = skill.description
        holder.tvDistance.text = skill.distance
        holder.tvRating.text = "★ ${skill.rating}"
        holder.tvLevel.text = "Level: ${skill.level}"
        holder.chipCategory.text = skill.category

        holder.btnRequest.setOnClickListener {
            DataManager.requestList.add(0, RequestItem(skill.userName, "Requested to learn ${skill.skillName}", "Pending"))
            Toast.makeText(
                holder.itemView.context,
                "Request sent to ${skill.userName}",
                Toast.LENGTH_SHORT
            ).show()
        }
        
        holder.itemView.setOnClickListener {
            // Future: Open Detail Screen
            Toast.makeText(holder.itemView.context, "Opening ${skill.skillName} details...", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = skillList.size
}