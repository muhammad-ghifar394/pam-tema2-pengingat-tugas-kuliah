package com.example.pengingattugaskuliah.platform

import androidx.compose.runtime.Composable

sealed interface HasilAmbilFoto {
    data class Berhasil(
        val namaFile: String,
        val ukuranByte: Int
    ) : HasilAmbilFoto

    data class IzinDitolak(
        val pesan: String = "Izin kamera ditolak. Tugas tetap bisa disimpan tanpa foto lampiran."
    ) : HasilAmbilFoto

    data object Dibatalkan : HasilAmbilFoto

    data class Gagal(
        val pesan: String
    ) : HasilAmbilFoto
}

fun interface PengambilFoto {
    fun ambil(onHasil: (HasilAmbilFoto) -> Unit)
}

@Composable
expect fun rememberAmbilFoto(): PengambilFoto

class PengambilFotoFake(
    var hasilBerikutnya: HasilAmbilFoto = HasilAmbilFoto.Berhasil(
        namaFile = "soal_tugas_fake.jpg",
        ukuranByte = 24_576
    )
) : PengambilFoto {
    var jumlahDipanggil: Int = 0
        private set

    override fun ambil(onHasil: (HasilAmbilFoto) -> Unit) {
        jumlahDipanggil++
        onHasil(hasilBerikutnya)
    }
}
