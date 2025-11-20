package com.example.qrcraft.social

import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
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
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class Linkdin : AppCompatActivity() {

    private lateinit var etUserName: EditText
    private lateinit var btnGenerate: Button
    private lateinit var qrImage: ImageView
    private lateinit var btnOpen: Button
    private lateinit var dateTimeBox: TextView

    private var selectedColor = Color.BLACK
    private var qrBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_linkdin)

        // 🔹 Toolbar Buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        val btnLogo = findViewById<ImageButton>(R.id.btnLogo)

        // 🔹 Main Views
        etUserName = findViewById(R.id.etUserName)
        btnGenerate = findViewById(R.id.btnGenerate)
        qrImage = findViewById(R.id.qrImage)
        btnOpen = findViewById(R.id.btnOpen)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        // 🔹 Back Button
        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // 🔹 Home Button
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // 🔹 Generate QR
        btnGenerate.setOnClickListener {
            val input = etUserName.text.toString().trim()

            if (input.isEmpty()) {
                Toast.makeText(this, "Enter your LinkedIn URL", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Basic LinkedIn URL validation
            if (!input.startsWith("http://") && !input.startsWith("https://")) {
                Toast.makeText(
                    this,
                    "Invalid URL! It should start with http:// or https://",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            try {
                qrBitmap = generateQRCode(input)
                qrImage.setImageBitmap(qrBitmap)
                Toast.makeText(this, "QR Code Generated Successfully!", Toast.LENGTH_SHORT).show()

                // ✅ Set date and time
                val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
                dateTimeBox.text = sdf.format(Date())

            } catch (e: Exception) {
                Toast.makeText(this, "Error generating QR: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // 🔹 Open in LinkedIn
        btnOpen.setOnClickListener {
            val url = etUserName.text.toString().trim()
            if (url.isNotEmpty() && (url.startsWith("http://") || url.startsWith("https://"))) {
                val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(openIntent)
            } else {
                Toast.makeText(this, "Enter a valid LinkedIn URL first", Toast.LENGTH_SHORT).show()
            }
        }

        // 🔹 Save QR
        btnSave.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "Saved to Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No QR to save", Toast.LENGTH_SHORT).show()
        }

        // 🔹 Share QR
        btnShare.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share LinkedIn QR"))
            } ?: Toast.makeText(this, "No QR to share", Toast.LENGTH_SHORT).show()
        }

        // 🔹 Print QR
        btnPrint.setOnClickListener {
            qrBitmap?.let {
                val printer = PrintHelper(this)
                printer.scaleMode = PrintHelper.SCALE_MODE_FIT
                printer.printBitmap("LinkedIn_QR", it)
                Toast.makeText(this, "Sending to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No QR to print", Toast.LENGTH_SHORT).show()
        }

        // 🔹 Color Picker
        btnColor.setOnClickListener {
            openColorPicker()
        }

        // 🔹 Logo Button (same as Generate action)
        btnLogo.setOnClickListener {
            Toast.makeText(this, "LinkedIn QR Creator - QrCraft", Toast.LENGTH_SHORT).show()
        }
    }

    // 🔹 Generate QR Code
    private fun generateQRCode(content: String): Bitmap {
        val bitMatrix: BitMatrix =
            MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, 500, 500)

        val width = bitMatrix.width
        val height = bitMatrix.height
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) selectedColor else Color.WHITE)
            }
        }
        return bmp
    }

    // 🔹 Save Image to Downloads
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "LinkedIn_${System.currentTimeMillis()}.png"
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
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val imageFile = File(downloadsDir, filename)
            fos = FileOutputStream(imageFile)
            imageUri = Uri.fromFile(imageFile)
        }

        fos?.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        return imageUri
    }

    // 🔹 Color Picker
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
}
