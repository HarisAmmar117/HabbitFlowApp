package com.example.habbitflow

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

// -------------------------------
// Adapter for onboarding ViewPager2
// -------------------------------
class OnboardingAdapter(private val layouts: List<Int>) :
    RecyclerView.Adapter<OnboardingAdapter.OnboardViewHolder>() {

    // -------------------------------
    // ViewHolder for each onboarding screen
    // -------------------------------
    inner class OnboardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    // -------------------------------
    // Create a ViewHolder by inflating the layout for the current position
    // -------------------------------
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardViewHolder {
        // Inflate the layout for the current page
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return OnboardViewHolder(view)
    }

    // -------------------------------
    // Bind data to ViewHolder
    // -------------------------------
    override fun onBindViewHolder(holder: OnboardViewHolder, position: Int) {
        // No dynamic binding needed, layouts are static
    }

    // -------------------------------
    // Return total number of onboarding screens
    // -------------------------------
    override fun getItemCount(): Int = layouts.size

    // -------------------------------
    // Return the layout resource ID for the current position
    // Used by onCreateViewHolder to inflate correct layout
    // -------------------------------
    override fun getItemViewType(position: Int): Int = layouts[position]
}
