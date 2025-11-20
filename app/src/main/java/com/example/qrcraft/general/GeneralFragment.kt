package com.example.qrcraft.general

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.qrcraft.R
import com.example.qrcraft.history.HistoryActivity
import com.example.qrcraft.home.QrScannerActivity
import com.google.zxing.client.android.Intents

class GeneralFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_general, container, false)

        // Open Text.kt
        view.findViewById<View>(R.id.btnText13).setOnClickListener {
            val intent = Intent(requireContext(), Text::class.java)
            startActivity(intent)
        }

        // Event
        view.findViewById<View>(R.id.btnEvent).setOnClickListener {
            val intent = Intent(requireContext(), Event::class.java)
            startActivity(intent)
        }

        // Contact
        view.findViewById<View>(R.id.btnContact).setOnClickListener {
            val intent = Intent(requireContext(), Contact::class.java)
            startActivity(intent)
        }

        // Phone
        view.findViewById<View>(R.id.btnPhone).setOnClickListener {
            val intent = Intent(requireContext(), Phone::class.java)
            startActivity(intent)
        }

        // Email
        view.findViewById<View>(R.id.btnEmail).setOnClickListener {
            val intent = Intent(requireContext(), Email::class.java)
            startActivity(intent)
        }

        // Location
        view.findViewById<View>(R.id.btnLocation).setOnClickListener {
            val intent = Intent(requireContext(), Location::class.java)
            startActivity(intent)
        }


        // Bottom navigation buttons
        val btnScan = view.findViewById<ImageView>(R.id.btnScan)
        val btnHistory = view.findViewById<ImageView>(R.id.btnHistory)

        btnScan.setOnClickListener {
            val intent = Intent(requireContext(), QrScannerActivity::class.java)
            startActivity(intent)
        }

        btnHistory.setOnClickListener {
            val intent = Intent(requireContext(), HistoryActivity::class.java)
            startActivity(intent)
        }

        return view
    }
}