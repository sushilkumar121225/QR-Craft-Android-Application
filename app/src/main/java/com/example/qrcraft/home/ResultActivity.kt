package com.example.qrcraft.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.qrcraft.MainActivity
import com.example.qrcraft.R
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultActivity : AppCompatActivity() {
    private var currentFontIndex = 0
    private var currentColorIndex = 0

    // Fonts and colors list
    private val fonts = arrayOf(
        "sans-serif",
        "serif",
        "monospace",
        "sans-serif-condensed",
        "casual",
        "times-new-roman"
    )
    private val colors = arrayOf(
        Color.BLACK,
        Color.RED,
        Color.BLUE,
        Color.GREEN,
        Color.MAGENTA
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // Views
        val resultText = intent.getStringExtra("scan_result") ?: ""
        val txtResult = findViewById<TextView>(R.id.txtResult)
        val txtCount = findViewById<TextView>(R.id.txtCount)
        val txtDateTime = findViewById<TextView>(R.id.txtDateTime)
        val imgQrCode = findViewById<ImageView>(R.id.imgQrCode)

        val btnCopy = findViewById<ImageButton>(R.id.btnCopy)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        val btnFont = findViewById<ImageButton>(R.id.btnFont)
        val btnStar = findViewById<ImageButton>(R.id.btnStar)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)

        // Show scanned text
        txtResult.text = resultText
        txtResult.textSize = 14f

        // Character count
        txtCount.text = "${resultText.length}/10000"

        // Current date-time
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        txtDateTime.text = "Scanned on: ${sdf.format(Date())}"

        // Copy button
        btnCopy.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("QR Result", txtResult.text.toString())
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show()
        }

        // Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

// Navigation
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // Search button
        btnSearch.setOnClickListener {
            val searchIntent = Intent(Intent.ACTION_VIEW)
            searchIntent.data = Uri.parse("https://www.google.com/search?q=${txtResult.text}")
            startActivity(searchIntent)
        }

        // Share button
        btnShare.setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, txtResult.text.toString())
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }

        // Font style button
        btnFont.setOnClickListener {
            currentFontIndex = (currentFontIndex + 1) % fonts.size
//            txtResult.typeface = Typeface.create(fonts[currentFontIndex], Typeface.NORMAL)
            val selectedFont = fonts[currentFontIndex]
            txtResult.typeface = Typeface.create(selectedFont, Typeface.NORMAL)
            // Show toast
            Toast.makeText(this, "Font: $selectedFont", Toast.LENGTH_SHORT).show()
        }

        // Text color button
        btnColor.setOnClickListener {
            currentColorIndex = (currentColorIndex + 1) % colors.size
            txtResult.setTextColor(colors[currentColorIndex])
        }

        // Star button
        btnStar.setOnClickListener {
            Toast.makeText(this, "Your text starred...", Toast.LENGTH_SHORT).show()
        }

        // Show QR code preview
        if (resultText.isNotEmpty()) {
            val encoder = BarcodeEncoder()
            val bitmap = encoder.encodeBitmap(resultText, BarcodeFormat.QR_CODE, 400, 400)
            imgQrCode.setImageBitmap(bitmap)
        }
    }
}