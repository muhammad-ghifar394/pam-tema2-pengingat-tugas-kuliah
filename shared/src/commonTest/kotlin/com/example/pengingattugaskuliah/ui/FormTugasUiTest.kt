package com.example.pengingattugaskuliah.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.example.pengingattugaskuliah.FormTambahTugas
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FormTugasUiTest {

    @Test
    fun tombolSimpanAktifSetelahSemuaKolomDiisi() = runComposeUiTest {

        var judul by mutableStateOf("")
        var mataKuliah by mutableStateOf("")
        var tenggat by mutableStateOf("")

        setContent {
            MaterialTheme {
                FormTambahTugas(
                    judul = judul,
                    mataKuliah = mataKuliah,
                    tenggat = tenggat,
                    pesanError = null,

                    bisaSimpan = judul.isNotBlank() &&
                            mataKuliah.isNotBlank() &&
                            Regex("""\d{4}-\d{2}-\d{2}""").matches(tenggat),

                    onJudulBerubah = { judul = it },
                    onMataKuliahBerubah = { mataKuliah = it },
                    onTenggatBerubah = { tenggat = it },

                    onSimpan = {},
                    onBatal = {}
                )
            }
        }

        // Tombol belum aktif saat form kosong.
        onNodeWithText("Simpan Tugas").assertIsNotEnabled()

        // Mengisi seluruh kolom.
        onNodeWithText("Judul tugas")
            .performTextInput("Tugas PAM Minggu 10")

        onNodeWithText("Mata kuliah")
            .performTextInput("Pengembangan Aplikasi Mobile")

        onNodeWithText("Tenggat (YYYY-MM-DD)")
            .performTextInput("2026-12-10")

        // Tombol harus aktif setelah semua data valid.
        onNodeWithText("Simpan Tugas").assertIsEnabled()
    }
}