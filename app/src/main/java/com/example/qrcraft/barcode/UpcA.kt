package com.example.qrcraft.barcode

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

class UpcA : AppCompatActivity() {

    private lateinit var editTextUpcA: EditText
    private lateinit var btnGenerateUpcA: Button
    private lateinit var imageViewUpcA: ImageView
    private lateinit var btnInstruction: ImageButton
    private lateinit var dateTimeBox: TextView

    private var selectedColor = Color.BLACK
    private var upcBitmap: Bitmap? = null // Generated barcode bitmap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upca)

        // Toolbar and main controls
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        btnInstruction = findViewById(R.id.btnInstruction)

        editTextUpcA = findViewById(R.id.editTextUpcA)
        btnGenerateUpcA = findViewById(R.id.btnGenerateUpcA)
        imageViewUpcA = findViewById(R.id.imageViewUpcA)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        // 🧾 Generate UPC-A Barcode
        btnGenerateUpcA.setOnClickListener {
            val input = editTextUpcA.text.toString().trim()

            if (input.length != 12 || !input.all { it.isDigit() }) {
                Toast.makeText(this, "Enter exactly 12 digits (UPC-A)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                upcBitmap = generateUpcA(input)
                imageViewUpcA.setImageBitmap(upcBitmap)
                Toast.makeText(this, "UPC-A Generated Successfully!", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Invalid UPC-A format", Toast.LENGTH_SHORT).show()
            }

            // Show Date & Time
            val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
            val currentDateTime = sdf.format(Date())
            dateTimeBox.text = currentDateTime
        }

        // 🔙 Back Button
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // 🏠 Home Button
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // 💾 Save Barcode
        btnSave.setOnClickListener {
            upcBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "Saved in Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode to save", Toast.LENGTH_SHORT).show()
        }

        // 📤 Share Barcode
        btnShare.setOnClickListener {
            upcBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share UPC-A Code"))
            } ?: Toast.makeText(this, "No barcode to share", Toast.LENGTH_SHORT).show()
        }

        // 🖨️ Print Barcode
        btnPrint.setOnClickListener {
            upcBitmap?.let { bitmap ->
                val photoPrinter = PrintHelper(this)
                photoPrinter.scaleMode = PrintHelper.SCALE_MODE_FIT
                photoPrinter.printBitmap("UPC_A_Code", bitmap)
                Toast.makeText(this, "Sending to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode available to print", Toast.LENGTH_SHORT).show()
        }

        // 🎨 Color Picker
        btnColor.setOnClickListener { openColorPicker() }

        // 📘 Instructions
        btnInstruction.setOnClickListener {
            val intent = Intent(this, Instruct::class.java)
            startActivity(intent)
        }
    }

    // 💾 Save barcode image to Downloads folder
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "UPC_A_${System.currentTimeMillis()}.png"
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

    // 🧾 Generate UPC-A Barcode using ZXing
    private fun generateUpcA(contents: String): Bitmap {
        val bitMatrix: BitMatrix =
            MultiFormatWriter().encode(contents, BarcodeFormat.UPC_A, 700, 250)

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

    // 🎨 Color Picker Dialog
    private fun openColorPicker() {
        val colors = arrayOf("Black", "Blue", "Red", "Green", "Magenta")
        val values = arrayOf(Color.BLACK, Color.BLUE, Color.RED, Color.GREEN, Color.MAGENTA)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Choose Barcode Color")
        builder.setItems(colors) { _, which ->
            selectedColor = values[which]
            Toast.makeText(this, "Color selected! Regenerate barcode.", Toast.LENGTH_SHORT).show()
        }
        builder.show()
    }
}
