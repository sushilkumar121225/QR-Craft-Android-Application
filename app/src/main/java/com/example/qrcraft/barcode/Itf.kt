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

class Itf : AppCompatActivity() {

    private lateinit var editTextItf: EditText
    private lateinit var btnGenerateItf: Button
    private lateinit var imageViewItf: ImageView
    private lateinit var btnInstruction: ImageButton
    private lateinit var dateTimeBox: TextView

    private var selectedColor = Color.BLACK
    private var itfBitmap: Bitmap? = null   // Holds generated barcode

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_itf)

        // Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        btnInstruction = findViewById(R.id.btnInstruction)

        // Main views
        editTextItf = findViewById(R.id.editTextItf)
        btnGenerateItf = findViewById(R.id.btnGenerateItf)
        imageViewItf = findViewById(R.id.imageViewItf)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        // ✅ Generate ITF barcode
        btnGenerateItf.setOnClickListener {
            val input = editTextItf.text.toString().trim()

            // ITF requires even number of digits
            if (input.isEmpty() || !input.all { it.isDigit() } || input.length % 2 != 0) {
                Toast.makeText(this, "Enter even number of digits (0–9)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                itfBitmap = generateITF(input)
                imageViewItf.setImageBitmap(itfBitmap)
                Toast.makeText(this, "ITF Barcode Generated Successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Invalid ITF format", Toast.LENGTH_SHORT).show()
            }

            // Show current Date & Time
            val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
            dateTimeBox.text = sdf.format(Date())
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
            itfBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "Saved in Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode to save", Toast.LENGTH_SHORT).show()
        }

        // 📤 Share barcode
        btnShare.setOnClickListener {
            itfBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share ITF Barcode"))
            } ?: Toast.makeText(this, "No barcode to share", Toast.LENGTH_SHORT).show()
        }

        // 🖨️ Print barcode
        btnPrint.setOnClickListener {
            itfBitmap?.let { bitmap ->
                val printer = PrintHelper(this)
                printer.scaleMode = PrintHelper.SCALE_MODE_FIT
                printer.printBitmap("ITF_Barcode", bitmap)
                Toast.makeText(this, "Sending to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode available to print", Toast.LENGTH_SHORT).show()
        }

        // 🎨 Color picker
        btnColor.setOnClickListener {
            openColorPicker()
        }

        // 📘 Instruction page
        btnInstruction.setOnClickListener {
            val intent = Intent(this, Instruct::class.java)
            startActivity(intent)
        }
    }

    // 🧾 Generate ITF barcode
    private fun generateITF(contents: String): Bitmap {
        val bitMatrix: BitMatrix =
            MultiFormatWriter().encode(contents, BarcodeFormat.ITF, 700, 250)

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

    // 💾 Save barcode image to Downloads
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "ITF_${System.currentTimeMillis()}.png"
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
