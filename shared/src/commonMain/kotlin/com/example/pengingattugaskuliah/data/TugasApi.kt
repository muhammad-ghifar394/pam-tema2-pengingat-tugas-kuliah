package com.example.pengingattugaskuliah.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun buatClient(): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
            }
        )
    }
}

class TugasApi(
    private val client: HttpClient = buatClient(),
    private val baseUrl: String = "https://jsonplaceholder.typicode.com"
) {
    suspend fun ambilSemua(): List<TugasDto> =
        client.get("$baseUrl/todos").body()

    suspend fun ambilSatu(id: Int): TugasDto =
        client.get("$baseUrl/todos/$id").body()

    suspend fun kirim(tugas: TugasDto): TugasDto =
        client.post("$baseUrl/todos") {
            contentType(ContentType.Application.Json)
            setBody(tugas)
        }.body()
}