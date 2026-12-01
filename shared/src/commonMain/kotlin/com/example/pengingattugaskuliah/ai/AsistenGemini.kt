package com.example.pengingattugaskuliah.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val jsonParser = Json {
    ignoreUnknownKeys = true
    encodeDefaults = false
}

class AsistenGemini(
    private val apiKey: String,
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(jsonParser)
        }
    }
) : AsistenTugas {

    override suspend fun sarankan(
        judul: String,
        mataKuliah: String,
        tenggat: String
    ): SaranTugas {
        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "GEMINI_API_KEY belum diatur di local.properties."
            )
        }

        val prompt = susunPromptTugas(judul, mataKuliah, tenggat)

        val httpResponse = client.post(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
        ) {
            header("x-goog-api-key", apiKey)
            contentType(ContentType.Application.Json)

            setBody(
                GeminiRequest(
                    contents = listOf(
                        GeminiContent(
                            parts = listOf(
                                GeminiPart(text = prompt)
                            )
                        )
                    ),
                    generationConfig = GeminiGenerationConfig(
                        responseMimeType = "application/json",
                        responseSchema = buatSkemaGemini(),
                        temperature = 0.2
                    )
                )
            )
        }

        if (!httpResponse.status.isSuccess()) {
            val detail = httpResponse.bodyAsText().take(200)
            throw IllegalStateException(
                "Permintaan ke Gemini gagal (HTTP ${httpResponse.status.value}): $detail"
            )
        }

        val response = httpResponse.body<GeminiResponse>()

        val teksJawaban = response.candidates
            .firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?: throw IllegalStateException(
                "Gemini tidak memberikan jawaban."
            )

        return parseSaranTugasJson(teksJawaban)
    }

    private fun buatSkemaGemini(): GeminiSchema = GeminiSchema(
        type = "OBJECT",
        properties = mapOf(
            SkemaSaran.NAMA_FIELD_KATEGORI to GeminiSchema(
                type = "STRING",
                enum = SkemaSaran.kategori
            ),
            SkemaSaran.NAMA_FIELD_URGENSI to GeminiSchema(
                type = "STRING",
                enum = SkemaSaran.urgensi
            ),
            SkemaSaran.NAMA_FIELD_ALASAN to GeminiSchema(
                type = "STRING"
            )
        ),
        required = listOf(
            SkemaSaran.NAMA_FIELD_KATEGORI,
            SkemaSaran.NAMA_FIELD_URGENSI,
            SkemaSaran.NAMA_FIELD_ALASAN
        )
    )
}

fun parseSaranTugasJson(jsonTeks: String): SaranTugas {
    val hasil = jsonParser.decodeFromString<SaranTugas>(jsonTeks.trim())
    require(hasil.kategori in SkemaSaran.kategori) {
        "Kategori tidak sesuai skema: ${hasil.kategori}"
    }
    require(hasil.urgensi in SkemaSaran.urgensi) {
        "Urgensi tidak sesuai skema: ${hasil.urgensi}"
    }
    require(hasil.alasan.isNotBlank()) {
        "Alasan saran AI tidak boleh kosong."
    }
    return hasil
}

@Serializable
private data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig
)

@Serializable
private data class GeminiContent(
    val parts: List<GeminiPart>
)

@Serializable
private data class GeminiPart(
    val text: String
)

@Serializable
private data class GeminiGenerationConfig(
    val responseMimeType: String,
    val responseSchema: GeminiSchema,
    val temperature: Double
)

@Serializable
private data class GeminiSchema(
    val type: String,
    val enum: List<String>? = null,
    val properties: Map<String, GeminiSchema>? = null,
    val required: List<String>? = null
)

@Serializable
private data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList()
)

@Serializable
private data class GeminiCandidate(
    val content: GeminiContentResponse? = null
)

@Serializable
private data class GeminiContentResponse(
    val parts: List<GeminiPart> = emptyList()
)
