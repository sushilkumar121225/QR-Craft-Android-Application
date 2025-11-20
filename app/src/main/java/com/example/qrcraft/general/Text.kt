package com.example.qrcraft.general

import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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

class Text : AppCompatActivity() {

    private lateinit var editText: EditText
    private lateinit var wordCounter: TextView
    private lateinit var qrImage: ImageView
    private lateinit var dateTimeBox: TextView
    private lateinit var btnLogo: ImageButton
    private lateinit var logoScrollBox: HorizontalScrollView

    private lateinit var logo1: ImageView
    private lateinit var logo2: ImageView
    private lateinit var logo3: ImageView
    private lateinit var logo4: ImageView
    private lateinit var logo5: ImageView
    private lateinit var logo6: ImageView

    private var qrBitmap: Bitmap? = null
    private var selectedColor = Color.BLACK
    private var selectedLogo: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_text)

        // Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

        // UI elements
        editText = findViewById(R.id.editText)
        wordCounter = findViewById(R.id.wordCounter)
        val btnGenerate = findViewById<Button>(R.id.btnGenerate)
        qrImage = findViewById(R.id.qrImage)
        dateTimeBox = findViewById(R.id.dateTimeBox)

        val btnSave = findViewById<ImageButton>(R.id.btnSave)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        btnLogo = findViewById(R.id.btnLogo)

        logoScrollBox = findViewById(R.id.scrollBoxHzl)

        // Logo references
        logo1 = findViewById(R.id.img1)
        logo2 = findViewById(R.id.img2)
        logo3 = findViewById(R.id.img3)
        logo4 = findViewById(R.id.img4)
        logo5 = findViewById(R.id.img5)
        logo6 = findViewById(R.id.img6)

        // Navigation
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // Toggle logo box
        btnLogo.setOnClickListener {
            logoScrollBox.visibility =
                if (logoScrollBox.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        // Handle logo selection
        setLogoClickListener(logo1, R.drawable.logo1)
        setLogoClickListener(logo2, R.drawable.logo2)
        setLogoClickListener(logo3, R.drawable.logo3)
        setLogoClickListener(logo4, R.drawable.logo4)
        setLogoClickListener(logo5, R.drawable.logo5)
        setLogoClickListener(logo6, R.drawable.logo6)

        // Letter counter
        editText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val count = s?.length ?: 0
                wordCounter.text = "$count/10000"
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Generate QR
        btnGenerate.setOnClickListener {
            val text = editText.text.toString()
            if (text.isNotEmpty()) {
                qrBitmap = generateQRCode(text, selectedColor)
                qrImage.setImageBitmap(qrBitmap)

                // Show current Date & Time
                val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
                val currentDateTime = sdf.format(Date())
                dateTimeBox.text = currentDateTime

            } else {
                Toast.makeText(this, "Enter text to generate QR", Toast.LENGTH_SHORT).show()
            }
        }

        // Save QR
        btnSave.setOnClickListener {
            qrBitmap?.let {
                val uri = saveImage(it)
                Toast.makeText(this, "QR Saved in Downloads: $uri", Toast.LENGTH_SHORT).show()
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
                val photoPrinter = PrintHelper(this@Text)
                photoPrinter.scaleMode = PrintHelper.SCALE_MODE_FIT
                photoPrinter.printBitmap("QR_Code", bitmap)
                Toast.makeText(this@Text, "Sending QR to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this@Text, "No QR available to print", Toast.LENGTH_SHORT).show()
        }

        // Change QR color (open color picker)
        btnColor.setOnClickListener {
            openColorPicker()
        }
    }

    // Set logo click listener
    private fun setLogoClickListener(logoView: ImageView, logoRes: Int) {
        logoView.setOnClickListener {
            logoScrollBox.visibility = View.GONE
            val drawable = ContextCompat.getDrawable(this, logoRes)
            if (drawable is BitmapDrawable) {
                val clickedLogo = drawable.bitmap

                // If the same logo is clicked again -> deselect
                if (selectedLogo != null && selectedLogo!!.sameAs(clickedLogo)) {
                    selectedLogo = null
                    Toast.makeText(this, "Logo deselected! Please regenerate QR.", Toast.LENGTH_SHORT).show()
                } else {
                    selectedLogo = clickedLogo
                    Toast.makeText(this, "Logo selected! Please regenerate QR.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Generate QR function
    private fun generateQRCode(text: String, color: Int): Bitmap {
        val matrix: BitMatrix = MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, 500, 500)
        val width = matrix.width
        val height = matrix.height
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (matrix[x, y]) color else Color.WHITE)
            }
        }

        // Add logo in center if selected
        selectedLogo?.let { logo ->
            val canvas = Canvas(bmp)
            val scaledLogo = Bitmap.createScaledBitmap(logo, width / 20, height / 20, false)
            val centerX = (width - scaledLogo.width) / 2.2
            val centerY = (height - scaledLogo.height) / 2.2
            canvas.drawBitmap(scaledLogo, centerX.toFloat(), centerY.toFloat(), null)
        }
        return bmp
    }

    // Open Color Picker Dialog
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

    // Save image
    private fun saveImage(bitmap: Bitmap): Uri? {
        val filename = "QR_${System.currentTimeMillis()}.png"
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
}
