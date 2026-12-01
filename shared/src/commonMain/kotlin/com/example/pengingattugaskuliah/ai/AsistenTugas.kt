package com.example.pengingattugaskuliah.ai

interface AsistenTugas {

    suspend fun sarankan(
        judul: String,
        mataKuliah: String,
        tenggat: String
    ): SaranTugas
}
