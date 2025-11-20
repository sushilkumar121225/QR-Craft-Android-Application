package com.example.qrcraft

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Hide action bar
        supportActionBar?.hide()

        // Find views
        val logo = findViewById<ImageView>(R.id.logo)
        val appName = findViewById<TextView>(R.id.appName)
        val poweredBy = findViewById<TextView>(R.id.poweredBy)

        // Load animation
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        // Start animation
        logo.startAnimation(fadeIn)
        appName.startAnimation(fadeIn)
        poweredBy.startAnimation(fadeIn)

        // Delay for 2.5 seconds before moving to MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }, 2500)
    }
}
