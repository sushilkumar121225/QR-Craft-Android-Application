package com.example.qrcraft.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.bumptech.glide.Glide
import com.example.qrcraft.MainActivity
import com.example.qrcraft.R

class SettingsActivity : AppCompatActivity() {

    private lateinit var darkModeSwitch: Switch
    private lateinit var clearHistory: TextView
    private lateinit var shareApp: TextView
    private lateinit var rateUs: TextView
    private lateinit var feedback: TextView
    private lateinit var contactUs: TextView
    private lateinit var privacyPolicy: TextView
    private lateinit var versionText: TextView
    private lateinit var developer: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        supportActionBar?.hide()

        // Find views
        darkModeSwitch = findViewById(R.id.switchDarkMode)
        clearHistory = findViewById(R.id.txtClear)
        shareApp = findViewById(R.id.txtShare)
        rateUs = findViewById(R.id.txtRate)
        feedback = findViewById(R.id.txtFeed)
        contactUs = findViewById(R.id.txtContact)
        privacyPolicy = findViewById(R.id.txtPolicy)
        developer = findViewById(R.id.txtDeveloper)
        versionText = findViewById(R.id.txtVersion)

        // App version
        versionText.text = "Version " + packageManager.getPackageInfo(packageName, 0).versionName

        // Dark Mode
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        // Toolbar buttons
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val btnAbout: ImageButton = findViewById(R.id.btnAbout)

        // Navigation
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // Clear history
        clearHistory.setOnClickListener {
            Toast.makeText(this, "Scan history cleared!", Toast.LENGTH_SHORT).show()
        }

        // Share app
        shareApp.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out this awesome QR app: https://play.google.com/store/apps/details?id=$packageName"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }

        // Rate us
        rateUs.setOnClickListener {
            val uri = Uri.parse("market://details?id=$packageName")
            val goToMarket = Intent(Intent.ACTION_VIEW, uri)
            startActivity(goToMarket)
        }

        // Feedback
        feedback.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:developer@example.com")
                putExtra(Intent.EXTRA_SUBJECT, "Feedback for QR Craft App")
                putExtra(Intent.EXTRA_TEXT, "Hello, I would like to share my feedback...")
            }
            startActivity(emailIntent)
        }

        // Contact Us
        contactUs.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:+1234567890")
            startActivity(intent)
        }

        // Privacy Policy
        privacyPolicy.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://yourapp.com/privacy"))
            startActivity(intent)
        }

        // Developer Page
        developer.setOnClickListener {
            val intent = Intent(this, Developer::class.java)
            startActivity(intent)
        }

        // Load GIF into About button
        Glide.with(this)
            .asGif()
            .load(R.drawable.appname1)
            .into(btnAbout)

        btnAbout.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }
    }
}
