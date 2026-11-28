package com.example.pengingattugaskuliah.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TugasDto(
    val id: Int = 0,
    @SerialName("userId")
    val idMataKuliah: Int = 1,
    @SerialName("title")
    val judul: String,
    @SerialName("completed")
    val selesai: Boolean = false
)