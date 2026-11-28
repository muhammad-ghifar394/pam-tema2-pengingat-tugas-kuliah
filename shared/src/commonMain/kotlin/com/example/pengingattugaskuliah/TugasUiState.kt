package com.example.pengingattugaskuliah

import com.example.pengingattugaskuliah.model.Tugas

sealed interface KeadaanDaftar {
    data object Memuat : KeadaanDaftar
    data class Berhasil(val daftar: List<Tugas>) : KeadaanDaftar
    data class Gagal(val pesan: String) : KeadaanDaftar
    data object Kosong : KeadaanDaftar
}

data class TugasUiState(
    val keadaan: KeadaanDaftar = KeadaanDaftar.Memuat,
    val daftarTugas: List<Tugas> = emptyList(),
    val judul: String = "",
    val mataKuliah: String = "",
    val tenggat: String = "",
    val pesanError: String? = null,
    val pesanKirim: String? = null,
    val pesanSinkronisasi: String? = null,
    val sedangMenyegarkan: Boolean = false,
    val sedangMengirim: Boolean = false,
    val tampilkanForm: Boolean = false,
    val bisaSimpan: Boolean = false
)