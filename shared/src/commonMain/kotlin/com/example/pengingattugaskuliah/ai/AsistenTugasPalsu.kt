package com.example.pengingattugaskuliah.ai

class AsistenTugasPalsu : AsistenTugas {

    override suspend fun sarankan(
        judul: String,
        mataKuliah: String,
        tenggat: String
    ): SaranTugas {
        val gabungan = "$judul $mataKuliah".lowercase()

        val kategori = when {
            gabungan.contains("administrasi") ||
                gabungan.contains("krs") ||
                gabungan.contains("ukt") ||
                gabungan.contains("beasiswa") ||
                gabungan.contains("surat") -> "Administrasi"

            gabungan.contains("organisasi") ||
                gabungan.contains("himpunan") ||
                gabungan.contains("rapat") ||
                gabungan.contains("panitia") ||
                gabungan.contains("ukm") -> "Organisasi"

            gabungan.contains("pribadi") ||
                gabungan.contains("olahraga") ||
                gabungan.contains("keluarga") ||
                gabungan.contains("belajar mandiri") -> "Pribadi"

            gabungan.contains("lain") ||
                gabungan.contains("umum") -> "Lainnya"

            else -> "Akademik"
        }

        val teksTenggat = tenggat.lowercase()
        val adaUjianBesar = Regex("""\b(uas|uts)\b""").containsMatchIn(gabungan)
        val urgensi = when {
            teksTenggat.contains("besok") ||
                teksTenggat.contains("hari ini") ||
                adaUjianBesar ||
                gabungan.contains("revisi akhir") ||
                gabungan.contains("presentasi final") -> "Tinggi"

            gabungan.contains("catatan") ||
                gabungan.contains("bacaan") ||
                gabungan.contains("opsional") ||
                gabungan.contains("mandiri") -> "Rendah"

            else -> "Sedang"
        }

        return SaranTugas(
            kategori = kategori,
            urgensi = urgensi,
            alasan = "Saran kategori $kategori dengan urgensi $urgensi berdasarkan judul, mata kuliah, dan tenggat ($tenggat)."
        )
    }
}
