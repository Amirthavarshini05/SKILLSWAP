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
        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val etBio = findViewById<TextInputEditText>(R.id.etBio)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupInterests)
        val btnFinish = findViewById<MaterialButton>(R.id.btnFinishSetup)

        // PRE-FILL LOGIC: Show previously entered details when editing
        val profile = DataManager.userProfile
        if (profile.name.isNotEmpty()) {
            etName.setText(profile.name)
            etAge.setText(profile.age)
            etProfession.setText(profile.profession)
            etLocation.setText(profile.locationString)
            etBio.setText(profile.bio)
            
            // Pre-select interest chips
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (profile.interests.contains(chip.text.toString())) {
                    chip.isChecked = true
                }
            }
        }

        btnFinish.setOnClickListener {
            val name = etName.text.toString().trim()
            val age = etAge.text.toString().trim()
            val profession = etProfession.text.toString().trim()
            val locationStr = etLocation.text.toString().trim()
            val bio = etBio.text.toString().trim()
            
            val selectedInterests = mutableListOf<String>()
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (chip.isChecked) {
                    selectedInterests.add(chip.text.toString())
                }
            }

            if (name.isEmpty() || age.isEmpty() || profession.isEmpty() || locationStr.isEmpty() || selectedInterests.isEmpty()) {
                Toast.makeText(this, "Please fill all details and select at least one interest", Toast.LENGTH_SHORT).show()
            } else {
                val coords = LocationUtils.getCoordinates(locationStr)
                
                DataManager.userProfile = UserProfile(
                    name = name,
                    age = age,
                    profession = profession,
                    locationString = locationStr,
                    bio = bio,
                    interests = selectedInterests,
                    lat = coords.first,
                    lng = coords.second
                )

                btnFinish.text = "AI Optimizing Profile..."
                btnFinish.isEnabled = false

                Handler(Looper.getMainLooper()).postDelayed({
                    val smartRecs = MLCVUtils.getSmartRecommendations(
                        DataManager.skillList,
                        selectedInterests
                    )
                    
                    DataManager.recommendations.clear()
                    DataManager.recommendations.addAll(smartRecs)
                    
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_LONG).show()
                    
                    val intent = Intent(this, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, 1500)
            }
        }
    }
}
