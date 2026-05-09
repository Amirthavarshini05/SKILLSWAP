package com.example.skillswap

data class Recommendation(
    val userName: String,
    val skillName: String,
    val matchScore: String,
    val reason: String = "Matched based on your interests"
)

data class UserProfile(
    var name: String = "",
    var email: String = "user@example.com",
    var age: String = "",
    var profession: String = "",
    var locationString: String = "",
    var bio: String = "",
    var interests: List<String> = emptyList(),
    var points: Int = 150,
    var badges: List<String> = listOf("Fast Learner", "Community Star"),
    var lat: Double = 13.0827,
    var lng: Double = 80.2707
)

data class Category(
    val name: String,
    val iconRes: Int
)

object DataManager {
    var userProfile: UserProfile = UserProfile()

    val categories = listOf(
        Category("Tech", android.R.drawable.ic_menu_gallery),
        Category("Design", android.R.drawable.ic_menu_edit),
        Category("Music", android.R.drawable.ic_lock_power_off), // Darker icon
        Category("Cooking", android.R.drawable.ic_menu_set_as),
        Category("Business", android.R.drawable.ic_menu_agenda),
        Category("Art", android.R.drawable.ic_menu_compass)
    )

    // Skills from OTHERS
    val skillList: MutableList<Skill> = mutableListOf(
        Skill("Arun", "Guitar", "Beginner guitar lessons", "Music", "Intermediate", "0.5 km away", 12.9716, 77.5946),
        Skill("Divya", "Math", "School-level and aptitude math", "General", "Expert", "0.8 km away", 13.0100, 80.2000),
        Skill("Priya", "Java", "Can teach Java basics and OOP", "Tech", "Expert", "1.2 km away", 13.0500, 80.2500),
        Skill("Rahul", "Python", "Python programming for beginners", "Tech", "Intermediate", "2.1 km away", 19.0760, 72.8777),
        Skill("AI Mentor", "Kotlin", "Master Kotlin with AI-driven learning paths", "Tech", "Expert", "Remote", 28.6139, 77.2090),
        Skill("Meena", "UI/UX", "Can teach Figma and wireframing", "Design", "Expert", "3.0 km away", 11.0168, 76.9558)
    )

    val mySkills: MutableList<Skill> = mutableListOf()

    val requestList: MutableList<RequestItem> = mutableListOf(
        RequestItem("Arun", "Requested to learn Java", "Pending"),
        RequestItem("Meena", "Requested to learn Guitar", "Accepted"),
        RequestItem("Divya", "Requested UI/UX exchange", "Rejected")
    )

    val sentRequests: MutableList<RequestItem> = mutableListOf()

    val recommendations: MutableList<Recommendation> = mutableListOf()

    fun addMySkill(skill: Skill) {
        mySkills.add(0, skill)
    }

    fun deleteMySkill(position: Int) {
        if (position in mySkills.indices) {
            mySkills.removeAt(position)
        }
    }

    fun updateMySkill(position: Int, updatedSkill: Skill) {
        if (position in mySkills.indices) {
            mySkills[position] = updatedSkill
        }
    }

    fun updateRequestStatus(position: Int, status: String) {
        if (position in requestList.indices) {
            val item = requestList[position]
            requestList[position] = item.copy(status = status)
        }
    }
}
