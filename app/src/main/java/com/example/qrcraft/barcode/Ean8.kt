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

class Ean8 : AppCompatActivity() {

    private lateinit var editTextEan8: EditText
    private lateinit var btnGenerateEan: Button
    private lateinit var imageViewEan8: ImageView
    private lateinit var btnInstruction: ImageButton
    private lateinit var dateTimeBox: TextView

    private var selectedColor = Color.BLACK
    private var eanBitmap: Bitmap? = null   // Stores generated barcode

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ean8)

        // Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        btnInstruction = findViewById(R.id.btnInstruction)

        // Main views
        editTextEan8 = findViewById(R.id.editTextUpcE)
        btnGenerateEan = findViewById(R.id.btnGenerateUpcE)
        imageViewEan8 = findViewById(R.id.imageViewEan13)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        // ✅ Generate EAN-8 barcode
        btnGenerateEan.setOnClickListener {
            val input = editTextEan8.text.toString().trim()

            if (input.length != 8 || !input.all { it.isDigit() }) {
                Toast.makeText(this, "Enter exactly 8 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                eanBitmap = generateEAN8(input)
                imageViewEan8.setImageBitmap(eanBitmap)
                Toast.makeText(this, "EAN-8 Generated Successfully!", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Invalid EAN-8 format", Toast.LENGTH_SHORT).show()
            }

            // Show current Date & Time
            val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
            val currentDateTime = sdf.format(Date())
            dateTimeBox.text = currentDateTime
        }

        // 🏠 Navigation
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // 💾 Save barcode
        btnSave.setOnClickListener {
            eanBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "Saved in Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode to save", Toast.LENGTH_SHORT).show()
        }

        // 📤 Share barcode
        btnShare.setOnClickListener {
            eanBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share EAN-8 Code"))
            } ?: Toast.makeText(this, "No barcode to share", Toast.LENGTH_SHORT).show()
        }

        //  Print barcode
        btnPrint.setOnClickListener {
            eanBitmap?.let { bitmap ->
                val photoPrinter = PrintHelper(this)
                photoPrinter.scaleMode = PrintHelper.SCALE_MODE_FIT
                photoPrinter.printBitmap("EAN_8_Code", bitmap)
                Toast.makeText(this, "Sending to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode available to print", Toast.LENGTH_SHORT).show()
        }

        //  Color picker
        btnColor.setOnClickListener {
            openColorPicker()
        }

        // Instruction page
        btnInstruction.setOnClickListener {
            val intent = Intent(this, Instruct::class.java)
            startActivity(intent)
        }
    }

    // Save barcode image to Downloads
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "EAN8_${System.currentTimeMillis()}.png"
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

    //  Generate EAN-8 barcode
    private fun generateEAN8(contents: String): Bitmap {
        val bitMatrix: BitMatrix =
            MultiFormatWriter().encode(contents, BarcodeFormat.EAN_8, 700, 250)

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

    //  Color Picker Dialog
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
