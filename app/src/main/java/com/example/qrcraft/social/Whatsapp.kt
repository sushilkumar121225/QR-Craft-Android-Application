package com.example.qrcraft.social

import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.qrcraft.MainActivity
import com.example.qrcraft.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import android.app.AlertDialog
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.print.PrintHelper
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class Whatsapp : AppCompatActivity() {

    private lateinit var etNumber: EditText
    private lateinit var qrImage: ImageView
    private lateinit var btnGenerate: Button
    private lateinit var btnOpen: Button
    private lateinit var dateTimeBox: TextView
    private var qrBitmap: Bitmap? = null
    private var selectedColor = Color.BLACK

    private lateinit var btnLogo: ImageView
    private var currentLogoIndex = 0
    private val logos = arrayOf(
        R.drawable.wlogo1,
        R.drawable.wlogo2,
        R.drawable.wlogo3,
        R.drawable.wlogo4,
        R.drawable.wlogo5
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_whatsapp)

        // Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

        etNumber = findViewById(R.id.etNumber)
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

        // Toggle logo overlay on QR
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

        // Generate QR code
        btnGenerate.setOnClickListener {
            val number = etNumber.text.toString().trim()

            if (number.length != 10 || !number.all { it.isDigit() }) {
                Toast.makeText(this, "Enter valid 10-digit mobile number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            qrImage.post {
                try {
                    qrBitmap = generateQRCode(number, selectedColor, qrImage.width, qrImage.height)
                    qrImage.setImageBitmap(qrBitmap)
                } catch (e: WriterException) {
                    e.printStackTrace()
                }
            }

            // Always show current Date & Time
            val sdf = SimpleDateFormat("dd/MM/yyyy , hh:mm:ss a", Locale.getDefault())
            val currentDateTime = sdf.format(Date())
            dateTimeBox.text = currentDateTime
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
                val photoPrinter = PrintHelper(this@Whatsapp)
                photoPrinter.scaleMode = PrintHelper.SCALE_MODE_FIT
                photoPrinter.printBitmap("QR_Code", bitmap)
                Toast.makeText(this@Whatsapp, "Sending QR to printer...", Toast.LENGTH_SHORT).show()
            } ?: Toast.makeText(this@Whatsapp, "No QR available to print", Toast.LENGTH_SHORT).show()
        }

        // Change QR color (open color picker)
        btnColor.setOnClickListener {
            openColorPicker()
        }

        // Open WhatsApp with number
        btnOpen.setOnClickListener {
            val number = etNumber.text.toString().trim()

            if (number.length != 10 || !number.all { it.isDigit() }) {
                Toast.makeText(this, "Enter valid 10-digit number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val uri = Uri.parse("https://wa.me/91$number") // Default +91
                val intent = Intent(Intent.ACTION_VIEW, uri)
                intent.setPackage("com.whatsapp")
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Generate QR function (dynamic size)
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

    // Add Logo in center of QR
    private fun addLogoToQr(qrBitmap: Bitmap, logoResId: Int): Bitmap {
        val overlay = BitmapFactory.decodeResource(resources, logoResId)
        val size = (20 * resources.displayMetrics.density).toInt() // 20dp → px
        val scaledLogo = Bitmap.createScaledBitmap(overlay, size, size, true)

//        val canvas = Canvas(qrBitmap.copy(Bitmap.Config.ARGB_8888, true))
//        val centerX = (canvas.width - scaledLogo.width) / 2f
//        val centerY = (canvas.height - scaledLogo.height) / 2f
//        canvas.drawBitmap(scaledLogo, centerX, centerY, null)
//
//        return canvas.bitmap
        // Make a mutable copy of QR bitmap
        val combinedBitmap = qrBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(combinedBitmap)

        val centerX = (canvas.width - scaledLogo.width) / 2f
        val centerY = (canvas.height - scaledLogo.height) / 2f
        canvas.drawBitmap(scaledLogo, centerX, centerY, null)

        return combinedBitmap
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
