package com.example.qrcraft.history

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.qrcraft.R
import com.example.qrcraft.create.CreateActivity
import com.example.qrcraft.home.QrScannerActivity

class CreateFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_create, container, false)

        // Find TextView and set text
        val scannedTextView: TextView = view.findViewById(R.id.tvScannedData)
        scannedTextView.text = "Your created data..."

        // Bottom navigation buttons (use view, not findViewById directly)
        val btnScan = view.findViewById<ImageView>(R.id.btnScan)
        val btnCreate = view.findViewById<ImageView>(R.id.btnCreate)
        //val btnHistory = view.findViewById<ImageView>(R.id.btnHistory)

        btnScan.setOnClickListener {
            val intent = Intent(requireContext(), QrScannerActivity::class.java)
            startActivity(intent)
        }
        btnCreate.setOnClickListener {
            val intent = Intent(requireContext(), CreateActivity::class.java)
            startActivity(intent)
        }
        return view
    }
}