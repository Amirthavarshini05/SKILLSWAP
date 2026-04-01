package com.example.skillswap

data class Recommendation(
    val userName: String,
    val skillName: String,
    val matchScore: String
)

object DataManager {
    val skillList: MutableList<Skill> = mutableListOf(
        Skill("Priya", "Java", "Can teach Java basics and OOP"),
        Skill("Arun", "Guitar", "Beginner guitar lessons"),
        Skill("Meena", "UI/UX", "Can teach Figma and wireframing"),
        Skill("Rahul", "Python", "Python programming for beginners"),
        Skill("Divya", "Math", "School-level and aptitude math")
    )

    val requestList: MutableList<RequestItem> = mutableListOf(
        RequestItem("Arun", "Requested to learn Java", "Pending"),
        RequestItem("Meena", "Requested to learn Guitar", "Accepted"),
        RequestItem("Divya", "Requested UI/UX exchange", "Rejected")
    )

    val recommendations: MutableList<Recommendation> = mutableListOf(
        Recommendation("Dr. Smith", "Machine Learning", "98% MATCH"),
        Recommendation("Sarah J.", "Digital Marketing", "92% MATCH"),
        Recommendation("Mike Ross", "Legal Research", "85% MATCH"),
        Recommendation("Elena", "French Language", "80% MATCH")
    )

    fun addSkill(skill: Skill) {
        skillList.add(0, skill)
    }

    fun updateRequestStatus(position: Int, status: String) {
        if (position in requestList.indices) {
            val item = requestList[position]
            requestList[position] = item.copy(status = status)
        }
    }
}