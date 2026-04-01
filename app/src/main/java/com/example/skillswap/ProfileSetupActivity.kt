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

        val etBio = findViewById<TextInputEditText>(R.id.etBio)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupInterests)
        val btnFinish = findViewById<MaterialButton>(R.id.btnFinishSetup)

        btnFinish.setOnClickListener {
            val bio = etBio.text.toString().trim()
            val selectedInterests = mutableListOf<String>()

            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (chip.isChecked) {
                    selectedInterests.add(chip.text.toString())
                }
            }

            if (selectedInterests.isEmpty()) {
                Toast.makeText(this, "Please select at least one interest", Toast.LENGTH_SHORT).show()
            } else {
                btnFinish.text = "AI Analyzing Interests..."
                btnFinish.isEnabled = false

                // Simulate AI recommendation generation based on interests
                Handler(Looper.getMainLooper()).postDelayed({
                    generateSmartRecommendations(selectedInterests)
                    Toast.makeText(this, "AI: Profile optimized and recommendations generated!", Toast.LENGTH_LONG).show()
                    
                    val intent = Intent(this, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, 2000)
            }
        }
    }

    private fun generateSmartRecommendations(interests: List<String>) {
        // In a real app, this would call an AI backend.
        // For now, we update the global recommendations list based on selections.
        val newRecs = mutableListOf<Recommendation>()
        
        if (interests.contains("Kotlin") || interests.contains("AI/ML")) {
            newRecs.add(Recommendation("AI Mentor", "Deep Learning with Kotlin", "99% MATCH"))
        }
        if (interests.contains("UI/UX Design")) {
            newRecs.add(Recommendation("DesignBot", "Generative UI Patterns", "96% MATCH"))
        }
        if (interests.contains("Music")) {
            newRecs.add(Recommendation("Laya", "AI Music Composition", "94% MATCH"))
        }
        
        // Add defaults if list is small
        if (newRecs.size < 3) {
            newRecs.add(Recommendation("SkillSwap AI", "Smart Networking 101", "90% MATCH"))
        }

        DataManager.recommendations.clear()
        DataManager.recommendations.addAll(newRecs)
    }
}