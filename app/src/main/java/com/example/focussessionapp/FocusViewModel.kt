package com.example.focussessionapp

import androidx.lifecycle.ViewModel

class FocusViewModel : ViewModel() {
    var secondsElapsed: Int = 0
    var topic: String = ""
    var notes: String = ""
    var isRunning: Boolean = false
}