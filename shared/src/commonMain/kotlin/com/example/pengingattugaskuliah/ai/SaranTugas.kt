package com.example.pengingattugaskuliah.ai

import kotlinx.serialization.Serializable

@Serializable
data class SaranTugas(
    val kategori: String,
    val urgensi: String,
    val alasan: String
)
