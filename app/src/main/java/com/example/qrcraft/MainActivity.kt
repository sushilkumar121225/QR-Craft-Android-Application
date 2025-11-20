package com.example.qrcraft

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.qrcraft.create.CreateActivity
//import com.example.qrcraft.idcard.GenerateActivity
import com.example.qrcraft.history.HistoryActivity
import com.example.qrcraft.home.QrScannerActivity
import com.example.qrcraft.home.ResultActivity
import com.example.qrcraft.settings.SettingsActivity
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

class MainActivity : AppCompatActivity() {

    private val cameraRequestCode = 101

    // Launcher for picking image from gallery
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            uri?.let { scanImageFromGallery(it) }
        }
    }

    private lateinit var navScan: LinearLayout
    private lateinit var navCreate: LinearLayout
    private lateinit var navHistory: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.hide()

        // Load camera GIF
        val imgCamera = findViewById<ImageView>(R.id.imgCamera)
        Glide.with(this).asGif().load(R.drawable.scancam3).into(imgCamera)

        // Top buttons
        val btnSettings = findViewById<ImageButton>(R.id.btnSettings)
//        val btnGenID = findViewById<ImageButton>(R.id.btnGenID)

        // Middle buttons
        findViewById<android.widget.Button>(R.id.btnScanQr).setOnClickListener {
            checkAndOpenCameraScanner()
        }
        findViewById<android.widget.Button>(R.id.btnScanIm).setOnClickListener {
            openImagePicker()
        }

        // Bottom nav parent layouts
        navScan = findViewById(R.id.navScan)
        navCreate = findViewById(R.id.navCreate)
        navHistory = findViewById(R.id.navHistory)

        val btnScan = findViewById<ImageView>(R.id.btnScan)
        val btnCreate = findViewById<ImageView>(R.id.btnCreate)
        val btnHistory = findViewById<ImageView>(R.id.btnHistory)

        // Click listeners
        btnScan.setOnClickListener {
            highlightNav(R.id.navScan)
            checkAndOpenCameraScanner()
        }

        btnCreate.setOnClickListener {
            highlightNav(R.id.navCreate)
            startActivity(Intent(this, CreateActivity::class.java))
        }

        btnHistory.setOnClickListener {
            highlightNav(R.id.navHistory)
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

//        btnGenID.setOnClickListener {
//            startActivity(Intent(this, GenerateActivity::class.java))
//        }
    }

    // ✅ Highlight bottom nav
    private fun highlightNav(selectedId: Int) {
        val highlightColor = 0x2F1140E0.toInt() // Light Blue
        val transparent = android.graphics.Color.TRANSPARENT

        navScan.setBackgroundColor(if (selectedId == R.id.navScan) highlightColor else transparent)
        navCreate.setBackgroundColor(if (selectedId == R.id.navCreate) highlightColor else transparent)
        navHistory.setBackgroundColor(if (selectedId == R.id.navHistory) highlightColor else transparent)
    }

    // Reusable function for camera scan
    private fun checkAndOpenCameraScanner() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.CAMERA), cameraRequestCode
            )
        } else {
            openCameraScanner()
        }
    }

    private fun openCameraScanner() {
        startActivity(Intent(this, QrScannerActivity::class.java))
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
        pickImageLauncher.launch(intent)
    }

    private fun scanImageFromGallery(uri: Uri) {
        try {
            val stream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(stream)
            val image = InputImage.fromBitmap(bitmap, 0)
            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    if (barcodes.isEmpty()) {
                        Toast.makeText(this, "No QR/Barcode found", Toast.LENGTH_SHORT).show()
                    } else {
                        val text = barcodes.first().rawValue ?: "No result"
                        val intent = Intent(this, ResultActivity::class.java)
                        intent.putExtra("scan_result", text)
                        startActivity(intent)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to scan image", Toast.LENGTH_SHORT).show()
                }
        } catch (e: Exception) {
            Toast.makeText(this, "Error reading image", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == cameraRequestCode &&
            grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCameraScanner()
        } else {
            Toast.makeText(
                this, "Camera permission is required to scan QR codes",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
