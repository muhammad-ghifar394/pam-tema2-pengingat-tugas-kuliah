package com.example.pengingattugaskuliah.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.example.pengingattugaskuliah.KeadaanDaftar
import com.example.pengingattugaskuliah.LayarDaftarTugas
import com.example.pengingattugaskuliah.data.daftarTugasPalsu
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DaftarTugasUiTest {

    @Test
    fun daftarTugasMenampilkanDataDariSumberPalsu() = runComposeUiTest {

        val daftar = daftarTugasPalsu.take(2)

        setContent {
            MaterialTheme {
                LayarDaftarTugas(
                    keadaan = KeadaanDaftar.Berhasil(daftar),
                    onCobaLagi = {},
                    onBukaDetail = {}
                )
            }
        }

        // Memastikan judul halaman tampil.
        onNodeWithText("PENGINGAT TUGAS KULIAH")
            .assertIsDisplayed()

        // Memastikan jumlah tugas sesuai.
        onNodeWithText("Daftar Tugas (2 item)")
            .assertIsDisplayed()

        // Memastikan kedua tugas tampil.
        onNodeWithText("Checkpoint model data")
            .assertIsDisplayed()

        onNodeWithText("Laporan praktikum")
            .assertIsDisplayed()
    }
}