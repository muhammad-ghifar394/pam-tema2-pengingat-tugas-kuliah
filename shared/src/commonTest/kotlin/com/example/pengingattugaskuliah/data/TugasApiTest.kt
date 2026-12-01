package com.example.pengingattugaskuliah.data

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TugasApiTest {
    @Test
    fun ujiGetSemuaGetSatuDanPost() = runTest {
        val client = buatClient()
        try {
            val api = TugasApi(client)

            val semua = api.ambilSemua()
            assertTrue(semua.isNotEmpty())

            val satu = api.ambilSatu(1)
            assertEquals(1, satu.id)

            val terkirim = api.kirim(TugasDto(judul = "Praktikum Ktor", idMataKuliah = 1))
            assertEquals("Praktikum Ktor", terkirim.judul)

            println("GET semua: ${semua.size} item")
            println("GET satu: $satu")
            println("POST: $terkirim")
        } finally {
            client.close()
        }
    }
}