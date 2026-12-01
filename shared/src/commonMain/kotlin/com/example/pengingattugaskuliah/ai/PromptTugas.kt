package com.example.pengingattugaskuliah.ai

fun susunPromptTugas(
    judul: String,
    mataKuliah: String,
    tenggat: String
): String {
    return """
        PERAN:
        Kamu adalah asisten AI untuk aplikasi
        Pengingat Tugas Kuliah.

        KONTEKS:
        Analisis informasi tugas mahasiswa berikut:
        Judul: $judul
        Mata Kuliah: $mataKuliah
        Tenggat: $tenggat

        Tentukan kategori dan tingkat urgensi
        berdasarkan informasi yang tersedia.

        KATEGORI YANG DIPERBOLEHKAN:
        ${SkemaSaran.kategori.joinToString(", ")}

        URGENSI YANG DIPERBOLEHKAN:
        ${SkemaSaran.urgensi.joinToString(", ")}

        FORMAT:
        Jawaban wajib berupa JSON dengan tiga field:
        - kategori: String
        - urgensi: String
        - alasan: String

        CONTOH:
        Input:
        Judul: Laporan praktikum
        Mata Kuliah: Pemrograman Mobile
        Tenggat: Besok

        Output:
        {
          "kategori": "Akademik",
          "urgensi": "Tinggi",
          "alasan": "Tenggat tugas sudah dekat."
        }

        ATURAN:
        1. Jangan menambahkan field lain.
        2. Gunakan hanya kategori dan urgensi yang tersedia.
        3. Berikan alasan singkat dan relevan.
        4. Jangan mengambil keputusan untuk pengguna.
        5. Jangan membuat informasi yang tidak tersedia.

        Keluarkan hanya JSON yang valid.
    """.trimIndent()
}
