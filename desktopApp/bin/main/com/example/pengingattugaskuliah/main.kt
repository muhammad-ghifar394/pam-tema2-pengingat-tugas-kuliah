package com.example.pengingattugaskuliah

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory

fun main() = application {
    val driverFactory = DatabaseDriverFactory()
    Window(
        onCloseRequest = ::exitApplication,
        title = "PengingatTugasKuliah",
    ) {
        App(driverFactory = driverFactory)
    }
}