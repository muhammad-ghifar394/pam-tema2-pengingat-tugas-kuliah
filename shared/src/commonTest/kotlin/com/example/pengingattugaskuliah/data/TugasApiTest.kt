package com.example.pengingattugaskuliah.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TugasApiTest {

    @Test
    fun ujiGetSemuaGetSatuDanPost() = runTest {

        // Membuat server tiruan.
        val engine = MockEngine { request ->

            when {
                request.method == HttpMethod.Get &&
                        request.url.encodedPath == "/todos" -> {

                    respond(
                        content = """
                            [
                                {
                                    "userId": 1,
                                    "id": 1,
                                    "title": "Tugas Pertama",
                                    "completed": false
                                },
                                {
                                    "userId": 1,
                                    "id": 2,
                                    "title": "Tugas Kedua",
                                    "completed": true
                                }
                            ]
                        """.trimIndent(),
                        status = HttpStatusCode.OK,
                        headers = headersOf(
                            HttpHeaders.ContentType,
                            ContentType.Application.Json.toString()
                        )
                    )
                }

                request.method == HttpMethod.Get &&
                        request.url.encodedPath == "/todos/1" -> {

                    respond(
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
                }

                request.method == HttpMethod.Post &&
                        request.url.encodedPath == "/todos" -> {

                    respond(
                        content = """
                            {
                                "userId": 1,
                                "id": 201,
                                "title": "Praktikum Ktor",
                                "completed": false
                            }
                        """.trimIndent(),
                        status = HttpStatusCode.Created,
                        headers = headersOf(
                            HttpHeaders.ContentType,
                            ContentType.Application.Json.toString()
                        )
                    )
                }

                else -> respond(
                    content = "{}",
                    status = HttpStatusCode.NotFound
                )
            }
        }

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

            // Menguji GET semua tugas.
            val semua = api.ambilSemua()
            assertTrue(semua.isNotEmpty())

            // Menguji GET satu tugas.
            val satu = api.ambilSatu(1)
            assertEquals(1, satu.id)

            // Menguji POST tugas.
            val terkirim = api.kirim(
                TugasDto(
                    judul = "Praktikum Ktor",
                    idMataKuliah = 1
                )
            )

            assertEquals("Praktikum Ktor", terkirim.judul)
            assertEquals(201, terkirim.id)

            println("GET semua: ${semua.size} item")
            println("GET satu: $satu")
            println("POST: $terkirim")

        } finally {
            client.close()
        }
    }
}