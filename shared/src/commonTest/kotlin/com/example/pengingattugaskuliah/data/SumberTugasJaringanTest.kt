package com.example.pengingattugaskuliah.data

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SumberTugasJaringanTest {
    @Test
    fun ujiAmbilDanPesanError404() = runTest {
        val client = buatClient()
        try {
            val sumber = SumberTugasJaringan(TugasApi(client))

            val tugas1 = sumber.ambil(1)
            assertEquals(1, tugas1.id)
            assertTrue(tugas1.judul.isNotBlank())
            println("keTugas(): $tugas1")

            val semua = sumber.ambilSemua()
            assertEquals(200, semua.size)
            println("ambilSemua(): ${semua.size} tugas")

            val pesan404 = try {
                sumber.ambil(999999)
                ""
            } catch (e: Exception) {
                pesanUntuk(e)
            }
            assertEquals("Data tugas tidak ditemukan.", pesan404)
            println("pesanUntuk(404): $pesan404")
        } finally {
            client.close()
        }
    }
}