package com.example.qrcraft.create

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.qrcraft.barcode.BarcodeFragment
import com.example.qrcraft.general.GeneralFragment
import com.example.qrcraft.social.SocialFragment

class CreatePagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> GeneralFragment()
            1 -> BarcodeFragment()
            2 -> SocialFragment()
            else -> GeneralFragment()
        }
    }
}