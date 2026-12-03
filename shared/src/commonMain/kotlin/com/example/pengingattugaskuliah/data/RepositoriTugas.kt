package com.example.pengingattugaskuliah.data

import com.example.pengingattugaskuliah.model.Tugas

interface RepositoriTugas : Sumber<Tugas> {

    suspend fun ambilSemua(): List<Tugas>

    suspend fun kirim(tugas: Tugas): Tugas
}