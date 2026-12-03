package com.example.pengingattugaskuliah

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.BeforeTest
import kotlin.test.AfterTest
import com.example.pengingattugaskuliah.data.RepositoriTugasPalsu

class TugasViewModelTest {
    @BeforeTest
    fun mulai() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun selesai() {
        Dispatchers.resetMain()
    }

    @Test
    fun formDapatDibukaDanDitutup() {
        val viewModel = TugasViewModel(
    sumber = RepositoriTugasPalsu()
)

        viewModel.bukaForm()
        assertTrue(viewModel.uiState.value.tampilkanForm)

        viewModel.tutupForm()
        assertFalse(viewModel.uiState.value.tampilkanForm)
    }

    @Test
    fun judulKosongMenampilkanError() {
        val viewModel = TugasViewModel(
    sumber = RepositoriTugasPalsu()
)

        viewModel.bukaForm()
        viewModel.ubahJudul("")
        viewModel.ubahMataKuliah("Basis Data")
        viewModel.ubahTenggat("2026-11-05")
        viewModel.simpanTugas()

        assertNotNull(viewModel.uiState.value.pesanError)
    }

    @Test
    fun mataKuliahKosongMenampilkanError() {
        val viewModel = TugasViewModel(
    sumber = RepositoriTugasPalsu()
)

        viewModel.bukaForm()
        viewModel.ubahJudul("Laporan Praktikum")
        viewModel.ubahMataKuliah("")
        viewModel.ubahTenggat("2026-11-05")
        viewModel.simpanTugas()

        assertNotNull(viewModel.uiState.value.pesanError)
    }

    @Test
    fun formatTenggatSalahMenampilkanError() {
        val viewModel = TugasViewModel(
    sumber = RepositoriTugasPalsu()
)

        viewModel.bukaForm()
        viewModel.ubahJudul("Laporan Praktikum")
        viewModel.ubahMataKuliah("Basis Data")
        viewModel.ubahTenggat("05-11-2026")
        viewModel.simpanTugas()

        assertEquals("Tenggat harus berformat YYYY-MM-DD.", viewModel.uiState.value.pesanError)
    }

    @Test
    fun tugasBaruBerhasilDitambahkanDanFormDireset() = runTest {
        val viewModel = TugasViewModel(
    sumber = RepositoriTugasPalsu()
)
        val stateAwal = viewModel.uiState.first { it.keadaan is KeadaanDaftar.Berhasil }
        val jumlahAwal = stateAwal.daftarTugas.size

        viewModel.bukaForm()
        viewModel.ubahJudul("Tugas Pengujian MVVM")
        viewModel.ubahMataKuliah("Pengembangan Aplikasi Mobile")
        viewModel.ubahTenggat("2026-11-05")
        viewModel.simpanTugas()
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.pesanKirim == "Tugas terkirim" }
        assertEquals(jumlahAwal + 1, state.daftarTugas.size)
        assertTrue(state.daftarTugas.any { it.judul == "Tugas Pengujian MVVM" })
        assertEquals("", state.judul)
        assertEquals("", state.mataKuliah)
        assertEquals("", state.tenggat)
        assertNull(state.pesanError)
        assertFalse(state.tampilkanForm)
        assertFalse(state.bisaSimpan)
    }

    @Test
    fun bisaSimpanHanyaAktifJikaSemuaDataValid() {
        val viewModel = TugasViewModel(
    sumber = RepositoriTugasPalsu()
)
        viewModel.bukaForm()
        assertFalse(viewModel.uiState.value.bisaSimpan)

        viewModel.ubahJudul("Tugas PAM Minggu 4")
        assertFalse(viewModel.uiState.value.bisaSimpan)

        viewModel.ubahMataKuliah("Pengembangan Aplikasi Mobile")
        assertFalse(viewModel.uiState.value.bisaSimpan)

        viewModel.ubahTenggat("format-salah")
        assertFalse(viewModel.uiState.value.bisaSimpan)

        viewModel.ubahTenggat("2026-11-05")
        assertTrue(viewModel.uiState.value.bisaSimpan)
    }
}