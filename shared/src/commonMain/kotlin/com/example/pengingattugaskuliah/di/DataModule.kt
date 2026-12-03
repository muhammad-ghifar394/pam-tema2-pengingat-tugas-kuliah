package com.example.pengingattugaskuliah.di

import com.example.pengingattugaskuliah.ai.AsistenGemini
import com.example.pengingattugaskuliah.ai.AsistenTugas
import com.example.pengingattugaskuliah.data.RepositoriTugas
import com.example.pengingattugaskuliah.data.SumberTugasJaringan
import com.example.pengingattugaskuliah.data.SumberTugasOffline
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory
import org.koin.dsl.module

val dataModule = module {

    // Implementasi sumber data jaringan.
    single {
        SumberTugasJaringan()
    }

    // Mendaftarkan sumber jaringan melalui interface.
    single<RepositoriTugas> {
        get<SumberTugasJaringan>()
    }

    // Sumber data offline.
    factory { (driverFactory: DatabaseDriverFactory) ->
        SumberTugasOffline(
            driverFactory = driverFactory,
            jaringan = get()
        )
    }

    // Asisten AI Gemini.
    factory<AsistenTugas> { (apiKey: String) ->
        AsistenGemini(apiKey)
    }
}