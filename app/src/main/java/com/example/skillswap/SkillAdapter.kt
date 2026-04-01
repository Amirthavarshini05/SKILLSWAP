package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class SkillAdapter(private val skillList: List<Skill>) :
    RecyclerView.Adapter<SkillAdapter.SkillViewHolder>() {

    class SkillViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvSkillName: TextView = itemView.findViewById(R.id.tvSkillName)
        val tvSkillDesc: TextView = itemView.findViewById(R.id.tvSkillDesc)
        val btnRequest: Button = itemView.findViewById(R.id.btnRequest)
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

        holder.btnRequest.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Request sent to ${skill.userName}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int = skillList.size
}