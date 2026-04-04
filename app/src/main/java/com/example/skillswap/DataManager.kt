package com.example.skillswap

data class Recommendation(
    val userName: String,
    val skillName: String,
    val matchScore: String
)

data class UserProfile(
    var name: String = "",
    var email: String = "user@example.com",
    var age: String = "",
    var profession: String = "",
    var bio: String = "",
    var interests: List<String> = emptyList(),
    var points: Int = 150,
    var badges: List<String> = listOf("Fast Learner", "Community Star")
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
        Category("Music", android.R.drawable.ic_lock_silent_mode),
        Category("Cooking", android.R.drawable.ic_menu_set_as),
        Category("Business", android.R.drawable.ic_menu_agenda),
        Category("Art", android.R.drawable.ic_menu_compass)
    )

    val skillList: MutableList<Skill> = mutableListOf(
        Skill("Priya", "Java", "Can teach Java basics and OOP", "Tech", "Expert", 4.8f, 12, "1.2 km"),
        Skill("Arun", "Guitar", "Beginner guitar lessons", "Music", "Intermediate", 4.5f, 8, "0.5 km"),
        Skill("Meena", "UI/UX", "Can teach Figma and wireframing", "Design", "Expert", 4.9f, 25, "3.0 km"),
        Skill("Rahul", "Python", "Python programming for beginners", "Tech", "Intermediate", 4.2f, 5, "2.1 km"),
        Skill("Divya", "Math", "School-level and aptitude math", "General", "Expert", 5.0f, 18, "0.8 km")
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