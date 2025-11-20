package com.example.qrcraft.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.qrcraft.R

class Developer : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_developer)
        supportActionBar?.hide()
    }
}
