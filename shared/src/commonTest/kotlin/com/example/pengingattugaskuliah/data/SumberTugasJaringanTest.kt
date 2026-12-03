package com.example.pengingattugaskuliah.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SumberTugasJaringanTest {

    @Test
    fun ujiAmbilDanPesanError404() = runTest {

        // Menyiapkan 200 data tugas tiruan.
        val semuaJson = (1..200).joinToString(
            separator = ",",
            prefix = "[",
            postfix = "]"
        ) { id ->
            """{"userId":1,"id":$id,"title":"Tugas $id","completed":false}"""
        }

        // Membuat server HTTP tiruan.
        val engine = MockEngine { request ->

            when (request.url.encodedPath) {

                "/todos/1" -> respond(
                    content = """
                        {
                            "userId": 1,
                            "id": 1,
                            "title": "Tugas Pertama",
                            "completed": false
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString()
                    )
                )

                "/todos" -> respond(
                    content = semuaJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString()
                    )
                )

                "/todos/999999" -> respond(
                    content = """{"message":"Not Found"}""",
                    status = HttpStatusCode.NotFound,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString()
                    )
                )

                else -> respond(
                    content = "{}",
                    status = HttpStatusCode.NotFound
                )
            }
        }

        // Membuat HttpClient menggunakan MockEngine.
        val client = HttpClient(engine) {
            expectSuccess = true

            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    }
                )
            }
        }

        try {
            val api = TugasApi(
                client = client,
                baseUrl = "https://test.local"
            )

            val sumber = SumberTugasJaringan(api)

            // Menguji pengambilan satu tugas.
            val tugas1 = sumber.ambil(1)

            assertEquals(1, tugas1.id)
            assertEquals("Tugas Pertama", tugas1.judul)

            println("keTugas(): $tugas1")

            // Menguji pengambilan seluruh tugas.
            val semua = sumber.ambilSemua()

            assertEquals(200, semua.size)

            println("ambilSemua(): ${semua.size} tugas")

            // Menguji penanganan HTTP 404.
            val pesan404 = try {
                sumber.ambil(999999)
                ""
            } catch (e: Exception) {
                pesanUntuk(e)
            }

            assertEquals(
                "Data tugas tidak ditemukan.",
                pesan404
            )

            println("pesanUntuk(404): $pesan404")

        } finally {
            client.close()
        }
    }
}