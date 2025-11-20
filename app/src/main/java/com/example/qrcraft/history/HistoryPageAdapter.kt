package com.example.qrcraft.history

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.qrcraft.history.ScanFragment
import com.example.qrcraft.history.CreateFragment

class HistoryPageAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ScanFragment()
            1 -> CreateFragment()
            else -> ScanFragment()
        }
    }
}