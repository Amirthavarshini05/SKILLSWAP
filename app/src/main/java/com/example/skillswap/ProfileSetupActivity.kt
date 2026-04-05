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

                // Use the smart recommendation algorithm immediately
                Handler(Looper.getMainLooper()).postDelayed({
                    val smartRecs = MLCVUtils.getSmartRecommendations(
                        DataManager.skillList,
                        selectedInterests
                    )
                    
                    DataManager.recommendations.clear()
                    DataManager.recommendations.addAll(smartRecs)
                    
                    Toast.makeText(this, "Profile setup complete!", Toast.LENGTH_LONG).show()
                    
                    val intent = Intent(this, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, 1500)
            }
        }
    }
}
