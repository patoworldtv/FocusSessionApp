package com.example.focussessionapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SummaryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)

        val topic = intent.getStringExtra("EXTRA_TOPIC") ?: "No Topic"
        val seconds = intent.getIntExtra("EXTRA_SECONDS", 0)
        val notes = intent.getStringExtra("EXTRA_NOTES") ?: "No Notes"

        findViewById<TextView>(R.id.tvSummaryTopic).text = topic
        findViewById<TextView>(R.id.tvSummaryTime).text = formatTime(seconds)
        findViewById<TextView>(R.id.tvSummaryNotes).text = notes
    }

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}