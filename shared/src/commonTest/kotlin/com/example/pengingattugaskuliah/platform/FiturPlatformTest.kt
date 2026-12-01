package com.example.pengingattugaskuliah.platform

import com.example.pengingattugaskuliah.TugasViewModel
import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FiturPlatformTest {

    @Test
    fun ambilFotoBerhasilMengisiLampiranDanDapatDihapus() {
        val viewModel = TugasViewModel()
        val fakeFoto = PengambilFotoFake(
            hasilBerikutnya = HasilAmbilFoto.Berhasil(
                namaFile = "soal_uas_pam.jpg",
                ukuranByte = 40_960
            )
        )

        viewModel.bukaForm()
        viewModel.mintaLampiranFoto(fakeFoto)

        assertEquals(1, fakeFoto.jumlahDipanggil)
        assertEquals("soal_uas_pam.jpg", viewModel.uiState.value.namaLampiranFoto)
        assertEquals(40_960, viewModel.uiState.value.ukuranLampiranFotoByte)
        assertFalse(viewModel.uiState.value.izinKameraDitolak)
        assertNotNull(viewModel.uiState.value.pesanLampiran)

        viewModel.hapusLampiranFoto()
        assertNull(viewModel.uiState.value.namaLampiranFoto)
        assertNull(viewModel.uiState.value.pesanLampiran)
    }

    @Test
    fun izinKameraDitolakTetapMemungkinkanSimpanTanpaFoto() {
        val viewModel = TugasViewModel()
        val fakeFoto = PengambilFotoFake(
            hasilBerikutnya = HasilAmbilFoto.IzinDitolak()
        )

        viewModel.bukaForm()
        viewModel.ubahJudul("Ringkasan Materi KMP")
        viewModel.ubahMataKuliah("Pengembangan Aplikasi Mobile")
        viewModel.ubahTenggat("2026-12-10")
        viewModel.mintaLampiranFoto(fakeFoto)

        val state = viewModel.uiState.value
        assertTrue(state.izinKameraDitolak)
        assertNull(state.namaLampiranFoto)
        assertTrue(state.pesanLampiran?.contains("tanpa foto") == true)
        assertTrue(state.bisaSimpan)
    }

    @Test
    fun pengingatNotifikasiBerhasilMencatatRiwayatDanPesan() {
        val viewModel = TugasViewModel()
        val fakeNotifikasi = PengingatNotifikasiFake()
        val tugas = Tugas(
            id = 10,
            judul = "Tugas Fitur Platform",
            mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
            tenggat = "2026-12-15",
            catatan = null,
            status = StatusTugas.BelumDikerjakan
        )

        viewModel.kirimPengingatTugas(tugas, fakeNotifikasi)

        assertEquals(1, fakeNotifikasi.riwayatPanggilan.size)
        assertTrue(fakeNotifikasi.riwayatPanggilan.first().contains("Tugas Fitur Platform"))
        assertFalse(viewModel.uiState.value.izinNotifikasiDitolak)
        assertNotNull(viewModel.uiState.value.pesanNotifikasi)
    }

    @Test
    fun izinNotifikasiDitolakMenampilkanJalurFallback() {
        val viewModel = TugasViewModel()
        val fakeNotifikasi = PengingatNotifikasiFake(
            hasilBerikutnya = HasilNotifikasi.IzinDitolak()
        )
        val tugas = Tugas(
            id = 11,
            judul = "Laporan Praktikum",
            mataKuliah = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
            tenggat = "2026-12-18",
            catatan = null,
            status = StatusTugas.BelumDikerjakan
        )

        viewModel.kirimPengingatTugas(tugas, fakeNotifikasi)

        assertTrue(viewModel.uiState.value.izinNotifikasiDitolak)
        assertTrue(viewModel.uiState.value.pesanNotifikasi?.contains("daftar tugas") == true)

        viewModel.resetPesanNotifikasi()
        assertNull(viewModel.uiState.value.pesanNotifikasi)
        assertFalse(viewModel.uiState.value.izinNotifikasiDitolak)
    }
}
