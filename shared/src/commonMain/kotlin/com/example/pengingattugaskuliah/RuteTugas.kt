package com.example.pengingattugaskuliah

import kotlinx.serialization.Serializable

@Serializable
data object RuteDaftarTugas

@Serializable
data object RuteFormTugas

@Serializable
data class RuteDetailTugas(val tugasId: Int)

@Serializable
data object RuteStatistikTugas

@Serializable
data object RuteTentangKelompok

data class ItemMenuBawah(
    val rute: Any,
    val label: String,
    val routeId: String
)

val menuBawahTugas = listOf(
    ItemMenuBawah(RuteDaftarTugas, "Tugas", RuteDaftarTugas::class.qualifiedName.orEmpty()),
    ItemMenuBawah(RuteStatistikTugas, "Statistik", RuteStatistikTugas::class.qualifiedName.orEmpty()),
    ItemMenuBawah(RuteTentangKelompok, "Tentang", RuteTentangKelompok::class.qualifiedName.orEmpty())
)