package com.example.qrcraft.settings

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.qrcraft.R

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val gifImage: ImageView = findViewById(R.id.imgGif)
        val txtAbout: TextView = findViewById(R.id.txtAboutDetails)

        // Load GIF
        Glide.with(this)
            .asGif()
            .load(R.drawable.logoanim) // same gif or different
            .into(gifImage)

        // Set about text dynamically
        txtAbout.text = "✨ QR Craft ✨\n\n" +
                "This app allows you to generate and scan QR codes with style! " +
                "Enjoy dark mode, beautiful UI, and powerful features.\n\n" +
                "💡 QR Craft is a smart and easy-to-use app that helps you create, scan, and share QR codes instantly.\n" +
                "💡 QR Craft – Scan. Create. Share.\n"+
                "📧 Contact: support@qrcraft.com"
    }
}