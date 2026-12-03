package com.example.pengingattugaskuliah.data

import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.Tugas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class RepositoriTugasPalsu : RepositoriTugas {

    private val daftar = mutableListOf(
        Tugas(
            id = 1,
            judul = "Tugas Contoh",
            mataKuliah = MataKuliah(
                kode = "IF25-22017",
                nama = "Pengembangan Aplikasi Mobile",
                sks = 3
            ),
            tenggat = "2026-12-10",
            catatan = null
        )
    )

    override suspend fun ambilSemua(): List<Tugas> {
        return daftar.toList()
    }

    override suspend fun ambil(id: Int): Tugas {
        return daftar.first { it.id == id }
    }

    override fun pantau(id: Int): Flow<Tugas> = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(tugas: Tugas): Tugas {
        val idBaru = (daftar.maxOfOrNull { it.id } ?: 0) + 1
        val tersimpan = tugas.copy(id = idBaru)

        daftar.add(tersimpan)

        return tersimpan
    }
}