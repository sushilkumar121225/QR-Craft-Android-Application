package com.example.qrcraft.barcode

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

class BarcodeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_barcode, container, false)

        // General buttons
        view.findViewById<View>(R.id.btnText13).setOnClickListener {
            val intent = Intent(requireContext(), Ean13::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnText8).setOnClickListener {
            val intent = Intent(requireContext(), Ean8::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnTextE).setOnClickListener {
            val intent = Intent(requireContext(), UpcE::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnTextA).setOnClickListener {
            val intent = Intent(requireContext(), UpcA::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnText128).setOnClickListener {
            val intent = Intent(requireContext(), Code::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnTextITF).setOnClickListener {
            val intent = Intent(requireContext(), Itf::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnTextPDF).setOnClickListener {
            val intent = Intent(requireContext(), Pdf::class.java)
            startActivity(intent)
        }
        view.findViewById<View>(R.id.btnTextDM).setOnClickListener {
            val intent = Intent(requireContext(), DataM::class.java)
            startActivity(intent)
        }

        // Bottom navigation buttons (use view, not findViewById directly)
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