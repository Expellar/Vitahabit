//package com.example.sleeptrackermealplan
//
//import androidx.fragment.app.Fragment
//import androidx.viewpager2.adapter.FragmentStateAdapter
//
//class ProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
//
//    override fun getItemCount(): Int = 2 // "My Posts" and "Likes"
//
//    override fun createFragment(position: Int): Fragment {
//        return when (position) {
//            0 -> PostListFragment.newInstance("my_posts")
//            1 -> PostListFragment.newInstance("liked_posts")
//            else -> throw IllegalStateException("Invalid position $position")
//        }
//    }
//}
//
