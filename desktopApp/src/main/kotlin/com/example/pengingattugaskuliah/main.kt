package com.example.pengingattugaskuliah

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory
import java.io.File
import java.util.Properties

private fun muatGeminiApiKeyDesktop(): String {
    val dariEnv = System.getenv("GEMINI_API_KEY")?.trim().orEmpty()
    if (dariEnv.isNotBlank()) return dariEnv

    val kandidatFile = listOf(
        File("local.properties"),
        File("../local.properties")
    )
    for (berkas in kandidatFile) {
        if (berkas.exists()) {
            val props = Properties()
            berkas.inputStream().use { props.load(it) }
            val nilai = props.getProperty("GEMINI_API_KEY", "").trim()
            if (nilai.isNotBlank()) return nilai
        }
    }
    return ""
}

fun main() = application {
    val driverFactory = DatabaseDriverFactory()
    val apiKey = muatGeminiApiKeyDesktop()
    Window(
        onCloseRequest = ::exitApplication,
        title = "PengingatTugasKuliah",
    ) {
        App(
            apiKey = apiKey,
            driverFactory = driverFactory
        )
    }
}
