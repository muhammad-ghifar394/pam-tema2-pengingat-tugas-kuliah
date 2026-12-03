package com.example.pengingattugaskuliah.di

import com.example.pengingattugaskuliah.KeadaanDaftar
import com.example.pengingattugaskuliah.TugasViewModel
import com.example.pengingattugaskuliah.ai.AsistenTugas
import com.example.pengingattugaskuliah.ai.AsistenTugasPalsu
import com.example.pengingattugaskuliah.data.RepositoriTugas
import com.example.pengingattugaskuliah.data.RepositoriTugasPalsu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

private val modulUji = module {
    single<RepositoriTugas> {
        RepositoriTugasPalsu()
    }

    single<AsistenTugas> {
        AsistenTugasPalsu()
    }
}

class KoinModuleTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun tugasViewModelBerhasilDirakitDenganModulUji() = runTest {

        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val koinApp = startKoin {
                modules(uiModule, modulUji)
            }

            val viewModel = koinApp.koin.get<TugasViewModel> {
                parametersOf("", null)
            }

            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.keadaan is KeadaanDaftar.Berhasil
            )

            assertEquals(
                1,
                viewModel.uiState.value.daftarTugas.size
            )

        } finally {
            stopKoin()
            Dispatchers.resetMain()
        }
    }
}