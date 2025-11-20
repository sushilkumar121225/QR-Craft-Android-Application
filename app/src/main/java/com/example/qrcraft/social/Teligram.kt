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

class Teligram : AppCompatActivity() {

    private lateinit var etUserName: EditText
    private lateinit var btnGenerate: Button
    private lateinit var btnOpen: Button
    private lateinit var qrImage: ImageView
    private lateinit var dateTimeBox: TextView

    private var qrBitmap: Bitmap? = null
    private var selectedColor = Color.BLACK  // Default color for QR code

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teligram)

        // Initialize UI elements
        etUserName = findViewById(R.id.etUserName)
        btnGenerate = findViewById(R.id.btnGenerate)
        btnOpen = findViewById(R.id.btnOpen)
        qrImage = findViewById(R.id.qrImage)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        val btnLogo = findViewById<ImageButton>(R.id.btnLogo)

        // 🧾 Generate Telegram QR code
        btnGenerate.setOnClickListener {
            val username = etUserName.text.toString().trim()

            if (username.isEmpty()) {
                Toast.makeText(this, "Enter Telegram username or number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                // 🔹 Telegram URL format
                val teligramUrl = if (username.startsWith("+")) {
                    "https://t.me/$username"
                } else {
                    "https://t.me/$username"
                }

                qrBitmap = generateQRCode(teligramUrl)
                qrImage.setImageBitmap(qrBitmap)

                val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
                dateTimeBox.text = sdf.format(Date())

                Toast.makeText(this, "QR Code Generated Successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error generating QR: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // 📲 Open Telegram
        btnOpen.setOnClickListener {
            val username = etUserName.text.toString().trim()
            if (username.isEmpty()) {
                Toast.makeText(this, "Enter Telegram username to open", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val telegramIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username"))
            try {
                startActivity(telegramIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "Telegram app not found", Toast.LENGTH_SHORT).show()
            }
        }

        // ⬅️ Back
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // 🏠 Home
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // 💾 Save QR
        btnSave.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "Saved to Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "Generate QR first!", Toast.LENGTH_SHORT).show()
        }

        // 📤 Share QR
        btnShare.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share Telegram QR"))
            } ?: Toast.makeText(this, "Generate QR first!", Toast.LENGTH_SHORT).show()
        }

        // 🖨️ Print QR
        btnPrint.setOnClickListener {
            qrBitmap?.let {
                val printer = PrintHelper(this)
                printer.scaleMode = PrintHelper.SCALE_MODE_FIT
                printer.printBitmap("Telegram_QR", it)
            } ?: Toast.makeText(this, "Generate QR first!", Toast.LENGTH_SHORT).show()
        }

        // 🎨 Color Picker
        btnColor.setOnClickListener { openColorPicker() }

        // 🪪 Logo Button
        btnLogo.setOnClickListener {
            Toast.makeText(this, "QR Craft – Telegram Generator", Toast.LENGTH_SHORT).show()
        }
    }

    // 🔹 Generate QR Code
    private fun generateQRCode(text: String): Bitmap {
        val bitMatrix: BitMatrix = MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, 500, 500)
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

    // 💾 Save QR image
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "Telegram_${System.currentTimeMillis()}.png"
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

    // 🎨 Color Picker Dialog
    private fun openColorPicker() {
        val colors = arrayOf("Black", "Blue", "Red", "Green", "Magenta")
        val values = arrayOf(Color.BLACK, Color.BLUE, Color.RED, Color.GREEN, Color.MAGENTA)

        AlertDialog.Builder(this)
            .setTitle("Choose QR Color")
            .setItems(colors) { _, which ->
                selectedColor = values[which]
                Toast.makeText(this, "Color selected! Regenerate QR.", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
