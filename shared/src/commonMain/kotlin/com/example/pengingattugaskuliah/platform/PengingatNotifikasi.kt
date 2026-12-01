package com.example.pengingattugaskuliah.platform

import androidx.compose.runtime.Composable

sealed interface HasilNotifikasi {
    data class Terkirim(
        val pesan: String
    ) : HasilNotifikasi

    data class IzinDitolak(
        val pesan: String = "Izin notifikasi ditolak. Tugas tetap tersimpan dan bisa dipantau di daftar tugas."
    ) : HasilNotifikasi

    data class Gagal(
        val pesan: String
    ) : HasilNotifikasi
}

fun interface PengingatNotifikasi {
    fun kirimPengingat(
        judulTugas: String,
        mataKuliah: String,
        tenggat: String,
        onHasil: (HasilNotifikasi) -> Unit
    )
}

@Composable
expect fun rememberPengingatNotifikasi(): PengingatNotifikasi

class PengingatNotifikasiFake(
    var hasilBerikutnya: HasilNotifikasi = HasilNotifikasi.Terkirim(
        pesan = "Pengingat notifikasi aktif (simulasi fake)."
    )
) : PengingatNotifikasi {
    val riwayatPanggilan = mutableListOf<String>()

    override fun kirimPengingat(
        judulTugas: String,
        mataKuliah: String,
        tenggat: String,
        onHasil: (HasilNotifikasi) -> Unit
    ) {
        riwayatPanggilan.add("$judulTugas | $mataKuliah | $tenggat")
        onHasil(hasilBerikutnya)
    }
}
