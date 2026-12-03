package com.example.pengingattugaskuliah.data

import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.serialization.JsonConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

fun pesanUntuk(e: Throwable): String = when (e) {
    is CancellationException -> throw e
    is RedirectResponseException -> "Permintaan dialihkan (${e.response.status.value})."
    is ClientRequestException -> when (e.response.status.value) {
        401, 403 -> "Akses ditolak."
        404 -> "Data tugas tidak ditemukan."
        else -> "Permintaan tidak valid (${e.response.status.value})."
    }
    is ServerResponseException -> "Server sedang bermasalah (${e.response.status.value})."
    is HttpRequestTimeoutException,
    is ConnectTimeoutException,
    is SocketTimeoutException -> "Koneksi timeout. Coba lagi nanti."
    is JsonConvertException,
    is SerializationException -> "Format data dari server tidak sesuai."
    is IOException -> "Tidak ada koneksi internet atau server tidak terjangkau."
    else -> "Terjadi kesalahan: ${e.message ?: "tidak diketahui"}"
}

fun TugasDto.keTugas(): Tugas {
    val mk = when (idMataKuliah % 3) {
        1 -> MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3)
        2 -> MataKuliah("IF25-22015", "Basis Data", 3)
        else -> MataKuliah("IF25-22016", "Desain & Rekayasa Perangkat Lunak", 3)
    }
    val statusTugas = if (selesai) {
        StatusTugas.Selesai("Dari server")
    } else {
        StatusTugas.BelumDikerjakan
    }
    val hari = ((id - 1) % 28) + 1
    val tenggatStr = "2026-11-${hari.toString().padStart(2, '0')}"

    return Tugas(
        id = id,
        judul = judul,
        mataKuliah = mk,
        tenggat = tenggatStr,
        catatan = null,
        status = statusTugas
    )
}

class SumberTugasJaringan(
    private val api: TugasApi = TugasApi()
) : RepositoriTugas {
    override suspend fun ambilSemua(): List<Tugas> =
        api.ambilSemua().map { it.keTugas() }

    override suspend fun ambil(id: Int): Tugas =
        api.ambilSatu(id).keTugas()

    override suspend fun kirim(tugas: Tugas): Tugas {
        val dto = TugasDto(
            id = tugas.id,
            idMataKuliah = 1,
            judul = tugas.judul,
            selesai = tugas.status is StatusTugas.Selesai
        )
        return api.kirim(dto).keTugas()
    }

    override fun pantau(id: Int): Flow<Tugas> = flow {
        emit(ambil(id))
    }
}