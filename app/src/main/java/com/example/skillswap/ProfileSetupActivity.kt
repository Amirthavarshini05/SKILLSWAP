package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText

class ProfileSetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etAge = findViewById<TextInputEditText>(R.id.etAge)
        val etProfession = findViewById<TextInputEditText>(R.id.etProfession)
        val etBio = findViewById<TextInputEditText>(R.id.etBio)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupInterests)
        val btnFinish = findViewById<MaterialButton>(R.id.btnFinishSetup)

        btnFinish.setOnClickListener {
            val name = etName.text.toString().trim()
            val age = etAge.text.toString().trim()
            val profession = etProfession.text.toString().trim()
            val bio = etBio.text.toString().trim()
            
            val selectedInterests = mutableListOf<String>()
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (chip.isChecked) {
                    selectedInterests.add(chip.text.toString())
                }
            }

            if (name.isEmpty() || age.isEmpty() || profession.isEmpty() || selectedInterests.isEmpty()) {
                Toast.makeText(this, "Please fill all details and select at least one interest", Toast.LENGTH_SHORT).show()
            } else {
                // Save profile data
                DataManager.userProfile = UserProfile(
                    name = name,
                    age = age,
                    profession = profession,
                    bio = bio,
                    interests = selectedInterests
                )

                btnFinish.text = "AI Analyzing Interests..."
                btnFinish.isEnabled = false

                // Simulate AI recommendation generation
                Handler(Looper.getMainLooper()).postDelayed({
                    generateSmartRecommendations(selectedInterests)
                    Toast.makeText(this, "Profile setup complete!", Toast.LENGTH_LONG).show()
                    
                    val intent = Intent(this, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, 1500)
            }
        }
    }

    private fun generateSmartRecommendations(interests: List<String>) {
        val newRecs = mutableListOf<Recommendation>()
        
        if (interests.contains("Kotlin") || interests.contains("AI/ML")) {
            newRecs.add(Recommendation("AI Mentor", "Deep Learning with Kotlin", "99% MATCH"))
        }
        if (interests.contains("UI/UX")) {
            newRecs.add(Recommendation("DesignBot", "Generative UI Patterns", "96% MATCH"))
        }
        if (interests.contains("Music")) {
            newRecs.add(Recommendation("Laya", "AI Music Composition", "94% MATCH"))
        }
        if (interests.contains("Photography")) {
            newRecs.add(Recommendation("CapturAI", "Computational Photography", "91% MATCH"))
        }
        
        if (newRecs.size < 3) {
            newRecs.add(Recommendation("SkillSwap AI", "Smart Networking 101", "90% MATCH"))
        }

        DataManager.recommendations.clear()
        DataManager.recommendations.addAll(newRecs)
    }
}