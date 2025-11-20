package com.example.qrcraft.social

import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.print.PrintHelper
import com.example.qrcraft.MainActivity
import com.example.qrcraft.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class Instagram : AppCompatActivity() {

    private lateinit var etUserName: EditText
    private lateinit var qrImage: ImageView
    private lateinit var btnGenerate: Button
    private lateinit var btnOpen: Button
    private lateinit var dateTimeBox: TextView
    private var qrBitmap: Bitmap? = null
    private var selectedColor = Color.BLACK

    private lateinit var btnLogo: ImageView
    private var currentLogoIndex = 0
    private val logos = arrayOf(
        R.drawable.ilogo1,
        R.drawable.ilogo2,
        R.drawable.ilogo3
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instagram)

        // Toolbar
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

        etUserName = findViewById(R.id.etUserName)
        qrImage = findViewById(R.id.qrImage)
        btnGenerate = findViewById(R.id.btnGenerate)
        btnOpen = findViewById(R.id.btnOpen)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        btnLogo = findViewById(R.id.btnLogo)

        // Navigation
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // Logo cycle
        btnLogo.setOnClickListener {
            if (qrBitmap == null) {
                Toast.makeText(this, "Generate QR first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            currentLogoIndex = (currentLogoIndex + 1) % logos.size
            qrBitmap = addLogoToQr(qrBitmap!!, logos[currentLogoIndex])
            qrImage.setImageBitmap(qrBitmap)
            Toast.makeText(this, "Logo applied on QR", Toast.LENGTH_SHORT).show()
        }

        // Generate QR
        btnGenerate.setOnClickListener {
            val username = etUserName.text.toString().trim()

            if (username.isEmpty() || !username.matches("^[A-Za-z0-9._]+$".toRegex())) {
                Toast.makeText(
                    this,
                    "Enter valid Instagram username (letters, numbers, . or _)",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val instaUrl = "https://www.instagram.com/$username/"

            qrImage.post {
                try {
                    qrBitmap = generateQRCode(instaUrl, selectedColor, qrImage.width, qrImage.height)
                    qrImage.setImageBitmap(qrBitmap)
                } catch (e: WriterException) {
                    e.printStackTrace()
                }
            }

            // Show Date & Time
            val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
            dateTimeBox.text = sdf.format(Date())
        }

        // Save QR
        btnSave.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "QR saved in Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No QR to save", Toast.LENGTH_SHORT).show()
        }

        // Share QR
        btnShare.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share QR Code"))
            } ?: Toast.makeText(this, "No QR to share", Toast.LENGTH_SHORT).show()
        }

        // Print QR
        btnPrint.setOnClickListener {
            qrBitmap?.let { bitmap ->
                val printer = PrintHelper(this)
                printer.scaleMode = PrintHelper.SCALE_MODE_FIT
                printer.printBitmap("Instagram_QR", bitmap)
                Toast.makeText(this, "Sending QR to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No QR available to print", Toast.LENGTH_SHORT).show()
        }

        // Color picker
        btnColor.setOnClickListener { openColorPicker() }

        // Open Instagram profile
        btnOpen.setOnClickListener {
            val username = etUserName.text.toString().trim()

            if (username.isEmpty() || !username.matches("^[A-Za-z0-9._]+$".toRegex())) {
                Toast.makeText(this, "Enter valid Instagram username", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val uri = Uri.parse("https://www.instagram.com/$username/")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                intent.setPackage("com.instagram.android")
                startActivity(intent)
            } catch (e: Exception) {
                // fallback to browser
                val uri = Uri.parse("https://www.instagram.com/$username/")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                startActivity(intent)
            }
        }
    }

    // ✅ Generate QR dynamically
    private fun generateQRCode(text: String, color: Int, width: Int, height: Int): Bitmap {
        val matrix: BitMatrix = MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, width, height)
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (matrix[x, y]) color else Color.WHITE)
            }
        }
        return bmp
    }

    // ✅ Add logo on QR
    private fun addLogoToQr(qrBitmap: Bitmap, logoResId: Int): Bitmap {
        val overlay = BitmapFactory.decodeResource(resources, logoResId)
        val size = (25 * resources.displayMetrics.density).toInt()
        val scaledLogo = Bitmap.createScaledBitmap(overlay, size, size, true)

        val combinedBitmap = qrBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(combinedBitmap)

        val centerX = (canvas.width - scaledLogo.width) / 2f
        val centerY = (canvas.height - scaledLogo.height) / 2f
        canvas.drawBitmap(scaledLogo, centerX, centerY, null)

        return combinedBitmap
    }

    // ✅ Color picker dialog
    private fun openColorPicker() {
        val colors = arrayOf("Black", "Blue", "Red", "Green", "Magenta")
        val values = arrayOf(Color.BLACK, Color.BLUE, Color.RED, Color.GREEN, Color.MAGENTA)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Choose QR Color")
        builder.setItems(colors) { _, which ->
            selectedColor = values[which]
            Toast.makeText(this, "Color selected! Regenerate QR.", Toast.LENGTH_SHORT).show()
        }
        builder.show()
    }

    // ✅ Save QR to Downloads
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "InstagramQR_${System.currentTimeMillis()}.png"
        var fos: OutputStream? = null
        var imageUri: Uri? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = contentResolver
            imageUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            fos = imageUri?.let { resolver.openOutputStream(it) }
        } else {
            val downloadsDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val imageFile = File(downloadsDir, filename)
            fos = FileOutputStream(imageFile)
            imageUri = Uri.fromFile(imageFile)
        }

        fos?.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        return imageUri
    }
}
