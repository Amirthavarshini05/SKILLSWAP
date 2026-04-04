package com.example.skillswap

data class Skill(
    val userName: String,
    val skillName: String,
    val description: String,
    val category: String = "General",
    val level: String = "Intermediate",
    val rating: Float = 4.5f,
    val reviewsCount: Int = 0,
    val distance: String = "2.5 km away"
)