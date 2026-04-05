package com.example.skillswap

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class AddSkillActivity : AppCompatActivity() {

    private lateinit var etSkillName: TextInputEditText
    private lateinit var etSkillDesc: TextInputEditText
    private lateinit var btnScan: MaterialButton

    // Permission Launcher
    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission is required to scan certificates", Toast.LENGTH_LONG).show()
        }
    }

    // Camera Launcher
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                processCertificateWithCV(bitmap)
            } else {
                Toast.makeText(this, "Failed to capture image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_skill)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etSkillName = findViewById(R.id.etSkillName)
        etSkillDesc = findViewById(R.id.etSkillDesc)
        val btnSaveSkill = findViewById<MaterialButton>(R.id.btnSaveSkill)
        btnScan = findViewById(R.id.btnScanCertificate)

        btnScan.setOnClickListener {
            checkPermissionAndOpenFile()
        }

        btnSaveSkill.setOnClickListener {
            val skillName = etSkillName.text.toString().trim()
            val skillDesc = etSkillDesc.text.toString().trim()

            if (skillName.isEmpty()) {
                Toast.makeText(this, "Please enter a skill name first", Toast.LENGTH_SHORT).show()
            } else {
                DataManager.addSkill(Skill("You", skillName, skillDesc))
                Toast.makeText(this, "Skill published with AI verification!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun checkPermissionAndOpenFile() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            takePictureLauncher.launch(intent)
        } else {
            // Fallback for some devices where resolveActivity returns null but intent still works
            try {
                takePictureLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No camera app found on this device", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun processCertificateWithCV(bitmap: Bitmap) {
        btnScan.text = "AI Scanning..."
        btnScan.isEnabled = false

        MLCVUtils.verifySkillFromImage(bitmap, etSkillName.text.toString()) { isVerified, text ->
            runOnUiThread {
                btnScan.text = if (isVerified) "VERIFIED" else "Retry Scan"
                btnScan.isEnabled = true
                if (isVerified) {
                    Toast.makeText(this, "AI: Certificate Verified!", Toast.LENGTH_LONG).show()
                    etSkillDesc.setText("Certified Skills detected: $text")
                } else {
                    Toast.makeText(this, "AI: No matching keywords found on image.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
