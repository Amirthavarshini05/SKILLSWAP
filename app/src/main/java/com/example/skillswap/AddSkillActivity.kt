/*package com.example.skillswap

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
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap

            if (bitmap != null) {
                processCertificateWithCV(bitmap)
            } else {
                Toast.makeText(this, "Camera returned no image", Toast.LENGTH_SHORT).show()
            }

        } else {
            Toast.makeText(this, "Camera cancelled", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(this, "Scan clicked", Toast.LENGTH_SHORT).show()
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
        try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Camera failed to open", Toast.LENGTH_SHORT).show()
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
*/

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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class AddSkillActivity : AppCompatActivity() {

    private lateinit var etSkillName: TextInputEditText
    private lateinit var etSkillDesc: TextInputEditText
    private lateinit var btnScan: MaterialButton

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required to scan certificates",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val bitmap = result.data?.extras?.get("data") as? Bitmap
                if (bitmap != null) {
                    processCertificateWithCV(bitmap)
                } else {
                    Toast.makeText(this, "Camera returned no image", Toast.LENGTH_SHORT).show()
                    resetScanButton()
                }
            } else {
                Toast.makeText(this, "Camera cancelled", Toast.LENGTH_SHORT).show()
                resetScanButton()
            }
        }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                val bitmap = uriToBitmap(uri)
                if (bitmap != null) {
                    processCertificateWithCV(bitmap)
                } else {
                    Toast.makeText(this, "Unable to read selected file", Toast.LENGTH_SHORT).show()
                    resetScanButton()
                }
            } else {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
                resetScanButton()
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
            val skillName = etSkillName.text.toString().trim()
            if (skillName.isEmpty()) {
                Toast.makeText(this, "Please enter skill name first", Toast.LENGTH_SHORT).show()
            } else {
                showScanOptions()
            }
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

    private fun showScanOptions() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Choose Verification Method")
            .setItems(arrayOf("Use Camera", "Upload from Gallery/File")) { _, which ->
                when (which) {
                    0 -> checkPermissionAndOpenCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun checkPermissionAndOpenCamera() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        try {
            btnScan.text = "Opening Camera..."
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Camera failed to open", Toast.LENGTH_SHORT).show()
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

        MLCVUtils.verifySkillFromImage(bitmap, skillName) { result ->
            runOnUiThread {
                btnScan.isEnabled = true

                if (result.isVerified) {
                    btnScan.text = "VERIFIED"
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    etSkillDesc.setText("Verified text: ${result.extractedText}")
                } else {
                    btnScan.text = "Retry Scan"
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
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            } else {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            }
        } catch (e: Exception) {
            null
        }
    }
}