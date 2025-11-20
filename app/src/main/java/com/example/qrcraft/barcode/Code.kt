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

class Code : AppCompatActivity() {

    private lateinit var editTextCode: EditText
    private lateinit var btnGenerateCode: Button
    private lateinit var imageViewCode: ImageView
    private lateinit var btnInstruction: ImageButton
    private lateinit var dateTimeBox: TextView

    private var selectedColor = Color.BLACK
    private var barcodeBitmap: Bitmap? = null // Stores generated barcode bitmap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_code)

        // 🔹 Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        btnInstruction = findViewById(R.id.btnInstruction)

        // 🔹 Main layout elements
        editTextCode = findViewById(R.id.editTextCode)
        btnGenerateCode = findViewById(R.id.btnGenerateCode)
        imageViewCode = findViewById(R.id.imageViewCode)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        // ✨ Hint example in EditText
        editTextCode.hint = "Enter in ASCII"

        // 🧾 Generate Code128 Barcode
        btnGenerateCode.setOnClickListener {
            var inputText = editTextCode.text.toString().trim()

            // ✅ Check empty input
            if (inputText.isEmpty()) {
                inputText = "AB1234ZX"
                Toast.makeText(
                    this,
                    "No input found. Example 'AB1234ZX' used.",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // ✅ Validate: Allow A–Z, a–z, 0–9 (letters and numbers only)
            val validPattern = "^[A-Za-z0-9]+$".toRegex()
            if (!validPattern.matches(inputText)) {
                Toast.makeText(
                    this,
                    "Invalid input! Only alphabets (A–Z, a–z) and numbers (0–9) allowed.\nExample: AB1234ZX",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            try {
                barcodeBitmap = generateCode128(inputText)
                imageViewCode.setImageBitmap(barcodeBitmap)
                Toast.makeText(this, "Code 128 generated successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error generating Code 128: ${e.message}", Toast.LENGTH_SHORT).show()
            }

            // 📅 Show current date & time
            val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
            val currentDateTime = sdf.format(Date())
            dateTimeBox.text = currentDateTime
        }

        // 🔙 Back button
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // 🏠 Home button
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // 💾 Save barcode
        btnSave.setOnClickListener {
            barcodeBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "Saved in Downloads: $uri", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode to save", Toast.LENGTH_SHORT).show()
        }

        // 📤 Share barcode
        btnShare.setOnClickListener {
            barcodeBitmap?.let {
                val uri = saveImage(it)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                }
                startActivity(Intent.createChooser(shareIntent, "Share Code 128"))
            } ?: Toast.makeText(this, "No barcode to share", Toast.LENGTH_SHORT).show()
        }

        // 🖨️ Print barcode
        btnPrint.setOnClickListener {
            barcodeBitmap?.let { bitmap ->
                val photoPrinter = PrintHelper(this)
                photoPrinter.scaleMode = PrintHelper.SCALE_MODE_FIT
                photoPrinter.printBitmap("Code_128_Barcode", bitmap)
                Toast.makeText(this, "Sending to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this, "No barcode to print", Toast.LENGTH_SHORT).show()
        }

        // 🎨 Color Picker
        btnColor.setOnClickListener {
            openColorPicker()
        }

        // 📘 Instruction page
        btnInstruction.setOnClickListener {
            val intent = Intent(this, Instruct::class.java)
            startActivity(intent)
        }
    }

    // ✅ Generate Code 128 Barcode
    private fun generateCode128(contents: String): Bitmap {
        val bitMatrix: BitMatrix =
            MultiFormatWriter().encode(contents, BarcodeFormat.CODE_128, 800, 250)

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

    // 💾 Save Image to Downloads
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "Code128_${System.currentTimeMillis()}.png"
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

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Choose Barcode Color")
        builder.setItems(colors) { _, which ->
            selectedColor = values[which]
            Toast.makeText(this, "Color selected! Regenerate barcode.", Toast.LENGTH_SHORT).show()
        }
        builder.show()
    }
}
