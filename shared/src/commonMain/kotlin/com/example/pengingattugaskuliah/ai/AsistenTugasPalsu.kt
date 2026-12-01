package com.example.pengingattugaskuliah.ai

class AsistenTugasPalsu : AsistenTugas {

    override suspend fun sarankan(
        judul: String,
        mataKuliah: String,
        tenggat: String
    ): SaranTugas {

        val kategori = when {
            mataKuliah.contains(
                "administrasi",
                ignoreCase = true
            ) -> "Administrasi"

            mataKuliah.contains(
                "organisasi",
                ignoreCase = true
            ) -> "Organisasi"

            else -> "Akademik"
        }

        val urgensi = when {
            tenggat.contains(
                "besok",
                ignoreCase = true
            ) -> "Tinggi"

            else -> "Sedang"
        }

        return SaranTugas(
            kategori = kategori,
            urgensi = urgensi,
            alasan = "Ini merupakan rekomendasi " +
                    "dari asisten AI palsu untuk pengujian."
        )
    }
}
