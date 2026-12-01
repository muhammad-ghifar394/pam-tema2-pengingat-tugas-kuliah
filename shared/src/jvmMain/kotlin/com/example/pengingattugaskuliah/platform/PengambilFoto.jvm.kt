package com.example.pengingattugaskuliah.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter
import javax.swing.SwingUtilities

@Composable
actual fun rememberAmbilFoto(): PengambilFoto {
    return remember {
        PengambilFoto { onHasil ->
            SwingUtilities.invokeLater {
                try {
                    val dialog = FileDialog(
                        null as Frame?,
                        "Pilih Foto Lampiran Tugas",
                        FileDialog.LOAD
                    ).apply {
                        file = "*.jpg;*.jpeg;*.png;*.webp"
                        filenameFilter = FilenameFilter { _, nama ->
                            val lower = nama.lowercase()
                            lower.endsWith(".jpg") ||
                                lower.endsWith(".jpeg") ||
                                lower.endsWith(".png") ||
                                lower.endsWith(".webp")
                        }
                        isVisible = true
                    }

                    val direktori = dialog.directory
                    val namaFile = dialog.file
                    if (direktori == null || namaFile == null) {
                        onHasil(HasilAmbilFoto.Dibatalkan)
                    } else {
                        val berkas = File(direktori, namaFile)
                        if (!berkas.exists()) {
                            onHasil(
                                HasilAmbilFoto.Gagal(
                                    "File gambar tidak ditemukan. Tugas tetap bisa disimpan tanpa foto."
                                )
                            )
                        } else {
                            onHasil(
                                HasilAmbilFoto.Berhasil(
                                    namaFile = berkas.name,
                                    ukuranByte = berkas.length()
                                        .coerceAtMost(Int.MAX_VALUE.toLong())
                                        .toInt()
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    onHasil(
                        HasilAmbilFoto.Gagal(
                            e.message ?: "Gagal membuka pemilih foto desktop. Tugas tetap bisa disimpan tanpa foto."
                        )
                    )
                }
            }
        }
    }
}
