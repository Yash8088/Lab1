package com.example.lab1

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout

class MainActivity : AppCompatActivity() {

    private var count = 0
    private var tapIncrement = 1
    private var currentGoal = 10
    private var isDarkTheme = false

    private val PREF_KEY_COUNT = "tap_count"
    private val PREF_KEY_INCREMENT = "tap_increment"
    private val PREF_KEY_GOAL = "tap_goal"
    private val PREF_KEY_THEME = "is_dark_theme"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Load saved states
        val prefs = getPreferences(Context.MODE_PRIVATE)
        count = prefs.getInt(PREF_KEY_COUNT, 0)
        tapIncrement = prefs.getInt(PREF_KEY_INCREMENT, 1)
        currentGoal = prefs.getInt(PREF_KEY_GOAL, 10)
        isDarkTheme = prefs.getBoolean(PREF_KEY_THEME, false)

        val mainLayout = findViewById<ConstraintLayout>(R.id.mainLayout)
        val tvCount = findViewById<TextView>(R.id.tvCount)
        val tvGoal = findViewById<TextView>(R.id.tvGoal)
        val btnTap = findViewById<Button>(R.id.btnTap)
        val btnUpgrade = findViewById<Button>(R.id.btnUpgrade)
        val btnChangeTheme = findViewById<Button>(R.id.btnChangeTheme)
        val btnReset = findViewById<Button>(R.id.btnReset)

        fun applyTheme() {
            if (isDarkTheme) {
                mainLayout.setBackgroundColor(Color.DKGRAY)
                tvCount.setTextColor(Color.WHITE)
                tvGoal.setTextColor(Color.WHITE)
            } else {
                mainLayout.setBackgroundColor(Color.WHITE)
                tvCount.setTextColor(Color.BLACK)
                tvGoal.setTextColor(Color.BLACK)
            }
        }

        fun refresh() {
            tvCount.text = "Taps: $count"
            tvGoal.text = "Goal: $currentGoal"

            // Show upgrade button only if we have enough taps and haven't upgraded yet
            if (count >= 100 && tapIncrement == 1) {
                btnUpgrade.visibility = View.VISIBLE
            } else {
                btnUpgrade.visibility = View.GONE
            }

            // Check if goal reached
            if (count >= currentGoal) {
                Toast.makeText(this, "Goal Reached! New Goal set.", Toast.LENGTH_SHORT).show()
                currentGoal *= 2 // Increasingly difficult
                tvGoal.text = "Goal: $currentGoal"

                // Save new goal
                prefs.edit().putInt(PREF_KEY_GOAL, currentGoal).apply()
            }
        }

        applyTheme()
        refresh()

        btnTap.setOnClickListener {
            count += tapIncrement
            refresh()
            prefs.edit().putInt(PREF_KEY_COUNT, count).apply()
        }

        btnUpgrade.setOnClickListener {
            if (count >= 100) {
                count -= 100
                tapIncrement = 2
                Toast.makeText(this, "Upgraded! Each tap now counts as 2.", Toast.LENGTH_SHORT).show()
                refresh()

                val editor = prefs.edit()
                editor.putInt(PREF_KEY_COUNT, count)
                editor.putInt(PREF_KEY_INCREMENT, tapIncrement)
                editor.apply()
            }
        }

        btnChangeTheme.setOnClickListener {
            isDarkTheme = !isDarkTheme
            applyTheme()
            prefs.edit().putBoolean(PREF_KEY_THEME, isDarkTheme).apply()
        }

        btnReset.setOnClickListener {
            count = 0
            tapIncrement = 1
            currentGoal = 10
            isDarkTheme = false

            val editor = prefs.edit()
            editor.putInt(PREF_KEY_COUNT, count)
            editor.putInt(PREF_KEY_INCREMENT, tapIncrement)
            editor.putInt(PREF_KEY_GOAL, currentGoal)
            editor.putBoolean(PREF_KEY_THEME, isDarkTheme)
            editor.apply()

            applyTheme()
            refresh()
        }
    }
}
