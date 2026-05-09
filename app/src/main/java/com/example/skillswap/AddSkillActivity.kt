package com.example.skillswap

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AddSkillActivity : AppCompatActivity() {

    private lateinit var etSkillName: TextInputEditText
    private lateinit var etSkillDesc: TextInputEditText
    private lateinit var tilSkillName: TextInputLayout
    private lateinit var btnScan: MaterialButton
    private lateinit var autoCategory: AutoCompleteTextView
    private lateinit var autoLevel: AutoCompleteTextView
    private var isCertificateVerified = false // State tracker for AI verification

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission is required to scan certificates", Toast.LENGTH_LONG).show()
            }
        }

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val bitmap = result.data?.extras?.get("data") as? Bitmap
                bitmap?.let { processCertificateWithCV(it) } ?: resetScanButton()
            } else {
                resetScanButton()
            }
        }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                val bitmap = uriToBitmap(it)
                bitmap?.let { b -> processCertificateWithCV(b) } ?: resetScanButton()
            } ?: resetScanButton()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_skill)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etSkillName = findViewById(R.id.etSkillName)
        etSkillDesc = findViewById(R.id.etSkillDesc)
        tilSkillName = findViewById(R.id.tilSkillName)
        val btnSaveSkill = findViewById<MaterialButton>(R.id.btnSaveSkill)
        btnScan = findViewById(R.id.btnScanCertificate)
        autoCategory = findViewById(R.id.autoCompleteCategory)
        autoLevel = findViewById(R.id.autoCompleteLevel)

        setupDropdowns()

        btnScan.setOnClickListener {
            if (etSkillName.text.toString().trim().isEmpty()) {
                Toast.makeText(this, "Please enter skill name first", Toast.LENGTH_SHORT).show()
            } else {
                showScanOptions()
            }
        }

        btnSaveSkill.setOnClickListener {
            val skillName = etSkillName.text.toString().trim()
            val skillDesc = etSkillDesc.text.toString().trim()
            val category = autoCategory.text.toString()
            val level = autoLevel.text.toString()

            if (!isCertificateVerified) {
                Toast.makeText(this, "AI verification is required. Please scan your certificate first.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (skillName.isEmpty() || category.isEmpty() || level.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            } else {
                DataManager.addMySkill(
                    Skill(
                        userName = "You",
                        skillName = skillName,
                        description = skillDesc,
                        category = category,
                        level = level,
                        isVerified = true
                    )
                )
                Toast.makeText(this, "Skill published with AI verification!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun setupDropdowns() {
        val categories = arrayOf("Tech", "Design", "Music", "Cooking", "Business", "Art", "General")
        val levels = arrayOf("Beginner", "Intermediate", "Expert")
        autoCategory.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, categories))
        autoLevel.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, levels))
    }

    private fun showScanOptions() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Choose Verification Method")
            .setItems(arrayOf("Use Camera", "Upload from Gallery")) { _, which ->
                if (which == 0) checkPermissionAndOpenCamera() else openGallery()
            }.show()
    }

    private fun checkPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        try {
            btnScan.text = "Opening Camera..."
            takePictureLauncher.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
        } catch (e: Exception) {
            Toast.makeText(this, "Camera failed", Toast.LENGTH_SHORT).show()
            resetScanButton()
        }
    }

    private fun openGallery() {
        btnScan.text = "Opening Files..."
        pickImageLauncher.launch("image/*")
    }

    private fun processCertificateWithCV(bitmap: Bitmap) {
        btnScan.text = "AI Scanning..."
        btnScan.isEnabled = false
        val skillName = etSkillName.text.toString().trim()
        val profileName = DataManager.userProfile.name

        MLCVUtils.verifySkillFromImage(bitmap, skillName, profileName) { result ->
            runOnUiThread {
                btnScan.isEnabled = true
                isCertificateVerified = result.isVerified
                if (result.isVerified) {
                    btnScan.text = "VERIFIED"
                    tilSkillName.setEndIconVisible(true)
                    tilSkillName.setEndIconDrawable(android.R.drawable.checkbox_on_background)
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    if (etSkillDesc.text.isNullOrEmpty()) {
                        etSkillDesc.setText("Verified Certificate Data: ${result.extractedText}")
                    }
                } else {
                    btnScan.text = "Retry Scan"
                    tilSkillName.setEndIconVisible(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun resetScanButton() {
        btnScan.text = "AI Scan Certificate"
        btnScan.isEnabled = true
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT < 28) {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            } else {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri))
            }
        } catch (e: Exception) { null }
    }
}
