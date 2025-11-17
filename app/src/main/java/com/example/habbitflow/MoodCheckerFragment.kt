package com.example.habbitflow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class MoodCheckerFragment : Fragment() {

    private lateinit var dbManager: DatabaseManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var moodAdapter: MoodAdapter
    private val moodList = mutableListOf<Mood>()

    private var selectedMood: String? = null

    private lateinit var btnAddMood: Button
    private lateinit var btnClearMoods: Button
    private lateinit var emojiHappy: TextView
    private lateinit var emojiSad: TextView
    private lateinit var emojiAngry: TextView
    private lateinit var emojiTired: TextView
    private lateinit var emojiSurprised: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood_checker, container, false)

        dbManager = DatabaseManager(requireContext())

        recyclerView = view.findViewById(R.id.recyclerViewMoods)
        btnAddMood = view.findViewById(R.id.btnAddMood)
        btnClearMoods = view.findViewById(R.id.btnClearMoods)
        emojiHappy = view.findViewById(R.id.emojiHappy)
        emojiSad = view.findViewById(R.id.emojiSad)
        emojiAngry = view.findViewById(R.id.emojiAngry)
        emojiTired = view.findViewById(R.id.emojiTired)
        emojiSurprised = view.findViewById(R.id.emojiSurprised)

        moodAdapter = MoodAdapter(moodList)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = moodAdapter

        loadMoods() // Load existing moods from DB

        // ---------------- Emoji click listener ----------------
        val emojiClickListener = View.OnClickListener { v ->
            resetEmojiSelection()
            when (v.id) {
                R.id.emojiHappy -> selectEmoji(emojiHappy, "😊 Happy")
                R.id.emojiSad -> selectEmoji(emojiSad, "😔 Sad")
                R.id.emojiAngry -> selectEmoji(emojiAngry, "😡 Angry")
                R.id.emojiTired -> selectEmoji(emojiTired, "😴 Tired")
                R.id.emojiSurprised -> selectEmoji(emojiSurprised, "😱 Surprised")
            }
        }

        emojiHappy.setOnClickListener(emojiClickListener)
        emojiSad.setOnClickListener(emojiClickListener)
        emojiAngry.setOnClickListener(emojiClickListener)
        emojiTired.setOnClickListener(emojiClickListener)
        emojiSurprised.setOnClickListener(emojiClickListener)

        // ---------------- Add Mood ----------------
        btnAddMood.setOnClickListener {
            if (selectedMood.isNullOrEmpty()) {
                (activity as? MainActivity)?.showCustomToast("Please select an emoji")
                return@setOnClickListener
            }

            val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            val mood = Mood(0, selectedMood!!, date)

            CoroutineScope(Dispatchers.IO).launch {
                dbManager.addMood(mood) // Insert into DB
                withContext(Dispatchers.Main) {
                    moodList.add(0, mood)
                    moodAdapter.notifyItemInserted(0)
                    recyclerView.scrollToPosition(0)
                    (activity as? MainActivity)?.showCustomToast("Mood added!")
                    resetEmojiSelection()
                }
            }
        }

        // ---------------- Clear All Moods ----------------
        btnClearMoods.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val allMoods = dbManager.getAllMoods()
                allMoods.forEach { dbManager.deleteMood(it.id) }

                withContext(Dispatchers.Main) {
                    moodList.clear()
                    moodAdapter.notifyDataSetChanged()
                    (activity as? MainActivity)?.showCustomToast("All moods cleared!")
                }
            }
        }

        return view
    }

    private fun selectEmoji(emoji: TextView, moodType: String) {
        selectedMood = moodType
        emoji.alpha = 1.0f
    }

    private fun resetEmojiSelection() {
        selectedMood = null
        val defaultAlpha = 0.5f
        emojiHappy.alpha = defaultAlpha
        emojiSad.alpha = defaultAlpha
        emojiAngry.alpha = defaultAlpha
        emojiTired.alpha = defaultAlpha
        emojiSurprised.alpha = defaultAlpha
    }

    private fun loadMoods() {
        CoroutineScope(Dispatchers.IO).launch {
            val moodsFromDB = dbManager.getAllMoods()
            withContext(Dispatchers.Main) {
                moodList.clear()
                moodList.addAll(moodsFromDB.reversed())
                moodAdapter.notifyDataSetChanged()
            }
        }
    }
}
