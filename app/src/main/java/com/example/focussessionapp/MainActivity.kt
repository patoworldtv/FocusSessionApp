package com.example.focussessionapp

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val viewModel: FocusViewModel by viewModels()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    private lateinit var etTopic: EditText
    private lateinit var etNotes: EditText
    private lateinit var tvTimer: TextView
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTopic = findViewById(R.id.etTopic)
        etNotes = findViewById(R.id.etNotes)
        tvTimer = findViewById(R.id.tvTimer)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnViewSummary = findViewById<Button>(R.id.btnViewSummary)

        sharedPreferences = getSharedPreferences("FocusPrefs", Context.MODE_PRIVATE)

        // If ViewModel is empty (fresh app launch), try restoring from local storage
        if (viewModel.secondsElapsed == 0 && !viewModel.isRunning) {
            loadFromLocalStorage()
        }

        // Populate UI with state from ViewModel
        etTopic.setText(viewModel.topic)
        etNotes.setText(viewModel.notes)
        updateTimerUI()

        // Setup Timer handler loop
        runnable = object : Runnable {
            override fun run() {
                if (viewModel.isRunning) {
                    viewModel.secondsElapsed++
                    updateTimerUI()
                    handler.postDelayed(this, 1000)
                }
            }
        }

        btnReset.setOnClickListener {
            resetSession()
        }

        btnViewSummary.setOnClickListener {
            saveToLocalStorage()
            val intent = Intent(this, SummaryActivity::class.java).apply {
                putExtra("EXTRA_TOPIC", etTopic.text.toString())
                putExtra("EXTRA_SECONDS", viewModel.secondsElapsed)
                putExtra("EXTRA_NOTES", etNotes.text.toString())
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Resume timer only when the activity is actively in the foreground
        viewModel.isRunning = true
        handler.post(runnable)
    }

    override fun onPause() {
        super.onPause()
        // Pause timer immediately when user leaves the screen/app
        viewModel.isRunning = false
        handler.removeCallbacks(runnable)

        // Sync view inputs back to ViewModel and save locally
        viewModel.topic = etTopic.text.toString()
        viewModel.notes = etNotes.text.toString()
        saveToLocalStorage()
    }

    private fun updateTimerUI() {
        val minutes = viewModel.secondsElapsed / 60
        val seconds = viewModel.secondsElapsed % 60
        tvTimer.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun resetSession() {
        viewModel.secondsElapsed = 0
        viewModel.topic = ""
        viewModel.notes = ""
        etTopic.setText("")
        etNotes.setText("")
        updateTimerUI()
        sharedPreferences.edit().clear().apply()
    }

    private fun saveToLocalStorage() {
        val editor = sharedPreferences.edit()
        editor.putString("PREF_TOPIC", etTopic.text.toString())
        editor.putString("PREF_NOTES", etNotes.text.toString())
        editor.putInt("PREF_SECONDS", viewModel.secondsElapsed)
        editor.apply()
    }

    private fun loadFromLocalStorage() {
        viewModel.topic = sharedPreferences.getString("PREF_TOPIC", "") ?: ""
        viewModel.notes = sharedPreferences.getString("PREF_NOTES", "") ?: ""
        viewModel.secondsElapsed = sharedPreferences.getInt("PREF_SECONDS", 0)
    }
}