package com.example.qrcraft.barcode

import android.os.Bundle
import android.text.Html
import android.view.ScaleGestureDetector
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.qrcraft.R

class Instruct : AppCompatActivity() {

    private lateinit var instructionText: TextView
    private lateinit var scrollView: ScrollView
    private lateinit var scaleGestureDetector: ScaleGestureDetector
    private var textSize = 16f // default text size in sp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instruct)

        // Toolbar
        val pageHeader = findViewById<TextView>(R.id.textView2)
        pageHeader.text = "Instructions"

        // ScrollView & Instruction Text
        scrollView = findViewById(R.id.scrollView)
        instructionText = findViewById(R.id.instructionText)

        // Use HTML formatting for bold headers
        instructionText.text = Html.fromHtml("""
            <b>📌 EAN-13 Barcode Instructions:</b><br><br>
            1. EAN-13 is a 13-digit barcode standard.<br>
            2. The first 12 digits are data digits (country + manufacturer + product).<br>
            3. The last digit is a check digit calculated from the first 12 digits.<br>
            4. To generate a valid EAN-13, always include the correct check digit.<br>
            5. Only digits (0–9) are allowed, no letters or symbols.<br><br>

            <b>📌 EAN-8 Barcode Instructions:</b><br><br>
            1. EAN-8 (European Article Number-8) is a short version of the EAN-13 barcode, designed for small products where space is limited.<br>
            2. It contains 8 numeric digits only (0–9) — no letters or symbols.<br>
            3. Digits 1–7 → Product or manufacturer code; Digit 8 → Checksum (used to verify correctness).<br>
            4. Exactly 8 digits (e.g., 96385074).<br><br>

            <b>📌 UPC E Barcode Instructions:</b><br><br>
            1. UPC-E is a compressed version of the standard UPC-A barcode.<br>
            2. It is used when there’s limited space on the product (e.g., small packages).<br>
            3. It suppresses zeros in the manufacturer and product codes to shorten the barcode.<br>
            4. UPC-E always encodes 6 digits (instead of 12 in UPC-A).<br><br>

            <b>📌 UPC A (Universal Product Code – A) Barcode Instructions:</b><br><br>
            1. Used mainly for retail products in the United States.<br>
            2. Encodes 12 numeric digits only (0–9).<br>
            3. The first digit is a number system digit (identifies product type).<br>
            4. Next 5 digits represent the manufacturer code.<br>
            5. Following 5 digits represent the product code.<br>
            6. The last digit is a check digit (automatically calculated). Example: 012345678905<br><br>

            <b>📌 CODE 128 Barcode Instructions:</b><br><br>
            1. A high-density alphanumeric barcode.<br>
            2. Can encode all 128 ASCII characters (numbers, letters, and symbols).<br>
            3. Supports three character sets (A, B, and C) for efficient encoding.<br>
            4. Commonly used in shipping, logistics, and inventory systems.<br>
            5. Used by GS1-128 for international product and shipment identification. Example: AB1234ZX<br><br>

            <b>📌 ITF (Interleaved 2 of 5) Barcode Instructions:</b><br><br>
            1. A numeric-only barcode (encodes digits 0–9).<br>
            2. Used primarily for cartons and shipping boxes.<br>
            3. Encodes pairs of digits — one digit in bars, one in spaces (interleaved).<br>
            4. Ideal for high-speed printing and scanning.<br>
            5. Often used with ITF-14 format (14-digit global trade identification). Example: 12345670<br><br>

            <b>📌 PDF 417 Barcode Instructions:</b><br><br>
            1. A 2D stacked barcode that can store large amounts of data.<br>
            2. Name means: Portable Data File (PDF) + 417 pattern (4 bars + 17 modules).<br>
            3. Can store text, numbers, binary data, and even images.<br>
            4. Commonly used on ID cards, transport tickets, and shipping labels.<br>
            5. Can store over 1,000 characters in a small space.<br>
            6. Used in government IDs, boarding passes, and postal services. Example: Name: John Doe, ID: 987654321, DOB: 10/10/1998<br><br>

            <b>📌 DATA MATRIX Barcode Instructions:</b><br><br>
            1. A 2D square or rectangular barcode made up of black and white cells.<br>
            2. Can encode alphanumeric text and binary data.<br>
            3. Extremely compact — ideal for small product labeling.<br>
            4. Readable in any orientation (360° readability).<br>
            5. Used widely in electronics, medical devices, and aerospace parts. Example: ITEM12345<br><br>

            <center><i>➡️ Instruction Provider: QR Craft</i></center>
        """.trimIndent(), Html.FROM_HTML_MODE_LEGACY)

        instructionText.textSize = textSize

        // Tap to zoom in
        instructionText.setOnClickListener {
            textSize += 2f
            textSize = textSize.coerceIn(12f, 50f)
            instructionText.textSize = textSize
        }

        // Long press to zoom out
        instructionText.setOnLongClickListener {
            textSize -= 2f
            textSize = textSize.coerceIn(12f, 50f)
            instructionText.textSize = textSize
            true
        }

        // Pinch zoom support
        scaleGestureDetector = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                textSize *= detector.scaleFactor
                textSize = textSize.coerceIn(12f, 50f)
                instructionText.textSize = textSize
                return true
            }
        })

        // Pass touch to scroll and pinch
        scrollView.setOnTouchListener { _, event ->
            scaleGestureDetector.onTouchEvent(event)
            false
        }
    }
}
