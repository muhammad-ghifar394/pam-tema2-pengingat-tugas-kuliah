package com.example.pengingattugaskuliah.di

import com.example.pengingattugaskuliah.TugasViewModel
import com.example.pengingattugaskuliah.ai.AsistenTugas
import com.example.pengingattugaskuliah.data.RepositoriTugas
import com.example.pengingattugaskuliah.data.SumberTugasOffline
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

val uiModule = module {

    viewModel { (apiKey: String, driverFactory: DatabaseDriverFactory?) ->

        TugasViewModel(
            sumber = get<RepositoriTugas>(),

            sumberOffline = driverFactory?.let {
                get<SumberTugasOffline> {
                    parametersOf(it)
                }
            },

            asistenTugas = get<AsistenTugas> {
                parametersOf(apiKey)
            }
        )
    }
}