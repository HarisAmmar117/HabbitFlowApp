package com.example.habbitflow

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class MoodAdapter(private val moods: MutableList<Mood>) :
    RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    // ViewHolder class
    class MoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmoji: TextView = view.findViewById(R.id.tvEmoji)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]
        holder.tvEmoji.text = mood.moodText
        holder.tvDate.text = mood.date

        // Assign background color safely
        val color = when {
            mood.moodText.contains("Happy", ignoreCase = true) ->
                ContextCompat.getColor(holder.itemView.context, R.color.moodHappy)
            mood.moodText.contains("Sad", ignoreCase = true) ->
                ContextCompat.getColor(holder.itemView.context, R.color.moodSad)
            mood.moodText.contains("Angry", ignoreCase = true) ->
                ContextCompat.getColor(holder.itemView.context, R.color.moodAngry)
            mood.moodText.contains("Tired", ignoreCase = true) ->
                ContextCompat.getColor(holder.itemView.context, R.color.moodTired)
            mood.moodText.contains("Surprised", ignoreCase = true) ->
                ContextCompat.getColor(holder.itemView.context, R.color.moodSurprised)
            else ->
                ContextCompat.getColor(holder.itemView.context, R.color.cardBackground)
        }

        // If root layout is a simple View or LinearLayout
        holder.itemView.setBackgroundColor(color)
    }

    override fun getItemCount(): Int = moods.size

    // ---------------------- Helper Functions ----------------------
    fun addMood(mood: Mood) {
        moods.add(mood)
        notifyItemInserted(moods.size - 1)
    }

    fun removeMood(position: Int) {
        if (position in moods.indices) {
            moods.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun updateMoods(newMoods: List<Mood>) {
        moods.clear()
        moods.addAll(newMoods)
        notifyDataSetChanged()
    }
}
