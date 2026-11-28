package com.example.pengingattugaskuliah.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneNotNull
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory
import com.example.pengingattugaskuliah.db.TugasDatabase
import com.example.pengingattugaskuliah.db.TugasLokal
import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class DrafFormTugas(
    val judul: String = "",
    val mataKuliah: String = "",
    val tenggat: String = ""
)

fun TugasLokal.keTugas(): Tugas {
    val statusTugas = when (statusTipe) {
        "DIKERJAKAN" -> StatusTugas.Dikerjakan(statusProgres.toInt())
        "SELESAI" -> StatusTugas.Selesai(statusDikumpulkanPada ?: "")
        else -> StatusTugas.BelumDikerjakan
    }
    return Tugas(
        id = id.toInt(),
        judul = judul,
        mataKuliah = MataKuliah(
            kode = kodeMataKuliah,
            nama = namaMataKuliah,
            sks = sksMataKuliah.toInt()
        ),
        tenggat = tenggat,
        catatan = catatan,
        status = statusTugas
    )
}

class SumberTugasOffline(
    private val database: TugasDatabase,
    private val jaringan: SumberTugasJaringan = SumberTugasJaringan(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : Sumber<Tugas> {

    constructor(
        driverFactory: DatabaseDriverFactory,
        jaringan: SumberTugasJaringan = SumberTugasJaringan()
    ) : this(TugasDatabase(driverFactory.createDriver()), jaringan)

    private val tugasQueries = database.tugasLokalQueries
    private val drafQueries = database.drafTugasQueries

    fun pantauSemua(): Flow<List<Tugas>> =
        tugasQueries.semua()
            .asFlow()
            .mapToList(dispatcher)
            .map { daftar -> daftar.map { it.keTugas() } }

    suspend fun ambilSemuaLokal(): List<Tugas> = withContext(dispatcher) {
        tugasQueries.semua().executeAsList().map { it.keTugas() }
    }

    suspend fun segarkan() {
        val dariServer = jaringan.ambilSemua()
        withContext(dispatcher) {
            database.transaction {
                tugasQueries.hapusSemua()
                dariServer.forEach { simpanTanpaTransaksi(it) }
            }
        }
    }

    suspend fun kirim(tugas: Tugas): Tugas = jaringan.kirim(tugas)

    suspend fun simpanLokal(tugas: Tugas) {
        withContext(dispatcher) {
            simpanTanpaTransaksi(tugas)
        }
    }

    override suspend fun ambil(id: Int): Tugas {
        val lokal = withContext(dispatcher) {
            tugasQueries.byId(id.toLong()).executeAsOneOrNull()?.keTugas()
        }
        if (lokal != null) return lokal

        val dariServer = jaringan.ambil(id)
        simpanLokal(dariServer)
        return dariServer
    }

    override fun pantau(id: Int): Flow<Tugas> =
        tugasQueries.byId(id.toLong())
            .asFlow()
            .mapToOneNotNull(dispatcher)
            .map { it.keTugas() }

    suspend fun ambilDraf(): DrafFormTugas? = withContext(dispatcher) {
        drafQueries.ambil().executeAsOneOrNull()?.let {
            DrafFormTugas(
                judul = it.judul,
                mataKuliah = it.mataKuliah,
                tenggat = it.tenggat
            )
        }
    }

    suspend fun simpanDraf(judul: String, mataKuliah: String, tenggat: String) {
        withContext(dispatcher) {
            drafQueries.simpan(judul, mataKuliah, tenggat)
        }
    }

    suspend fun hapusDraf() {
        withContext(dispatcher) {
            drafQueries.hapus()
        }
    }

    private fun simpanTanpaTransaksi(tugas: Tugas) {
        val statusTipe: String
        val statusProgres: Long
        val statusDikumpulkanPada: String?

        when (val status = tugas.status) {
            is StatusTugas.BelumDikerjakan -> {
                statusTipe = "BELUM"
                statusProgres = 0L
                statusDikumpulkanPada = null
            }
            is StatusTugas.Dikerjakan -> {
                statusTipe = "DIKERJAKAN"
                statusProgres = status.progres.toLong()
                statusDikumpulkanPada = null
            }
            is StatusTugas.Selesai -> {
                statusTipe = "SELESAI"
                statusProgres = 100L
                statusDikumpulkanPada = status.dikumpulkanPada
            }
        }

        tugasQueries.simpan(
            id = tugas.id.toLong(),
            judul = tugas.judul,
            kodeMataKuliah = tugas.mataKuliah.kode,
            namaMataKuliah = tugas.mataKuliah.nama,
            sksMataKuliah = tugas.mataKuliah.sks.toLong(),
            tenggat = tugas.tenggat,
            catatan = tugas.catatan,
            statusTipe = statusTipe,
            statusProgres = statusProgres,
            statusDikumpulkanPada = statusDikumpulkanPada
        )
    }
}