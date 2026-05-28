package com.unipad.app.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.unipad.app.fragments.LandlordListingsFragment
import com.unipad.app.fragments.LandlordReservationsFragment

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LandlordListingsFragment()
            else -> LandlordReservationsFragment()
        }
    }
}