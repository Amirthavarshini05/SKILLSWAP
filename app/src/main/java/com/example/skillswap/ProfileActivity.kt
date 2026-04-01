package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val tvProfileName = findViewById<TextView>(R.id.tvProfileName)
        val tvProfileEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupSkills)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)

        // Static data for user profile
        tvProfileName.text = "Amirthavarshini"
        tvProfileEmail.text = "amirtha@skillswap.com"

        // Dynamically add chips for user's skills
        val mySkills = DataManager.skillList.filter { it.userName == "You" }
        chipGroup.removeAllViews()
        if (mySkills.isEmpty()) {
            val chip = Chip(this)
            chip.text = "No skills added yet"
            chipGroup.addView(chip)
        } else {
            for (skill in mySkills) {
                val chip = Chip(this)
                chip.text = skill.skillName
                chip.isCloseIconVisible = false
                chipGroup.addView(chip)
            }
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}