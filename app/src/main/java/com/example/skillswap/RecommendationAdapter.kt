package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecommendationAdapter(private val recList: List<Recommendation>) :
    RecyclerView.Adapter<RecommendationAdapter.RecViewHolder>() {

    class RecViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMatchScore: TextView = itemView.findViewById(R.id.tvMatchScore)
        val tvRecSkill: TextView = itemView.findViewById(R.id.tvRecSkill)
        val tvRecUser: TextView = itemView.findViewById(R.id.tvRecUser)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recommendation, parent, false)
        return RecViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecViewHolder, position: Int) {
        val rec = recList[position]
        holder.tvMatchScore.text = rec.matchScore
        holder.tvRecSkill.text = rec.skillName
        holder.tvRecUser.text = rec.userName
    }

    override fun getItemCount(): Int = recList.size
}