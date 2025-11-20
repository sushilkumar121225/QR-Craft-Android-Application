package com.example.qrcraft.create

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.qrcraft.create.CreatePagerAdapter
import com.example.qrcraft.MainActivity
import com.example.qrcraft.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class CreateActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create)
        supportActionBar?.hide()

        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)

        val adapter = CreatePagerAdapter(this)
        viewPager.adapter = adapter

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

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "General"
                1 -> tab.text = "Barcode"
                2 -> tab.text = "Social"
            }
        }.attach()
    }
}