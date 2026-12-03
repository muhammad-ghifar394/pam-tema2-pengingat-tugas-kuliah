package com.example.pengingattugaskuliah.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import kotlin.test.assertTrue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.example.pengingattugaskuliah.LayarFormTugas
import com.example.pengingattugaskuliah.TugasUiState
import com.example.pengingattugaskuliah.ai.SaranTugas
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SaranAIUiTest {

    @Test
    fun saranAITampilDanBisaDiabaikan() = runComposeUiTest {

        var uiState by mutableStateOf(
            TugasUiState(
                judul = "Tugas Ujian Akhir Semester",
                mataKuliah = "Pengembangan Aplikasi Mobile",
                tenggat = "2026-12-10",
                bisaSimpan = true,
                saranAI = SaranTugas(
                    kategori = "Akademik",
                    urgensi = "Tinggi",
                    alasan = "Tugas berkaitan dengan ujian akhir semester."
                )
            )
        )

        setContent {
            MaterialTheme {
                LayarFormTugas(
                    uiState = uiState,
                    onJudulBerubah = {},
                    onMataKuliahBerubah = {},
                    onTenggatBerubah = {},
                    onSimpanDanKembali = {},
                    onBatal = {},
                    onAbaikanSaran = {
                        uiState = uiState.copy(saranAI = null)
                    }
                )
            }
        }

        // Memastikan saran AI tampil.
        onNodeWithText(
            "Saran AI (belum tersimpan, bisa diubah atau diabaikan)"
        ).assertIsDisplayed()

        // Memeriksa isi saran.
        onNodeWithText("Kategori: Akademik")
            .assertIsDisplayed()

        onNodeWithText("Urgensi: Tinggi")
            .assertIsDisplayed()

        // Memastikan tombol tersedia.
        onNodeWithText("Gunakan Saran")
            .assertIsDisplayed()

        // Mengabaikan saran AI.
        onNodeWithText("Abaikan")
            .performClick()

        // Memastikan kartu saran sudah hilang.
        assertTrue(
            onAllNodesWithText(
                "Saran AI (belum tersimpan, bisa diubah atau diabaikan)"
            ).fetchSemanticsNodes().isEmpty()
        )
    }
}