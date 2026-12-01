package com.example.pengingattugaskuliah

import androidx.compose.ui.window.ComposeUIViewController
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory

fun MainViewController() = ComposeUIViewController {
    App(driverFactory = DatabaseDriverFactory())
}