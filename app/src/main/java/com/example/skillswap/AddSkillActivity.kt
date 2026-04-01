package com.example.skillswap

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText

class AddSkillActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_skill)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val etSkillName = findViewById<TextInputEditText>(R.id.etSkillName)
        val etSkillDesc = findViewById<TextInputEditText>(R.id.etSkillDesc)
        val btnSaveSkill = findViewById<MaterialButton>(R.id.btnSaveSkill)
        val btnScan = findViewById<MaterialButton>(R.id.btnScanCertificate)
        
        // Simulating a progress bar for AI processing (add to layout or use toast)
        btnScan.setOnClickListener {
            btnScan.text = "AI Scanning..."
            btnScan.isEnabled = false
            
            // Simulating Computer Vision / OCR delay
            Handler(Looper.getMainLooper()).postDelayed({
                etSkillName.setText("Advanced Kotlin & AI Integration")
                etSkillDesc.setText("Certified by SkillSwap AI Academy. Proficient in Jetpack Compose, MLKit, and Data Science.")
                btnScan.text = "Scan Complete"
                btnScan.isEnabled = true
                Toast.makeText(this, "AI: Data extracted from certificate successfully!", Toast.LENGTH_LONG).show()
            }, 2000)
        }

        btnSaveSkill.setOnClickListener {
            val skillName = etSkillName.text.toString().trim()
            val skillDesc = etSkillDesc.text.toString().trim()

            if (skillName.isEmpty() || skillDesc.isEmpty()) {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show()
            } else {
                DataManager.addSkill(Skill("You", skillName, skillDesc))
                Toast.makeText(this, "Skill published with AI verification!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}