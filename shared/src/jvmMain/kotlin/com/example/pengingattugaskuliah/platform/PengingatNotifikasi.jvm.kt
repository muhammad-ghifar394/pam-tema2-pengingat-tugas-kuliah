package com.example.pengingattugaskuliah.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Color
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage

private object TrayPengingatDesktop {
    private var trayIcon: TrayIcon? = null

    @Synchronized
    fun kirim(judul: String, pesan: String): Boolean {
        if (!SystemTray.isSupported()) return false
        val tray = SystemTray.getSystemTray()
        val ikon = trayIcon ?: run {
            val gambar = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB).apply {
                val g = createGraphics()
                g.color = Color(0x0A, 0x66, 0xC2)
                g.fillOval(1, 1, 14, 14)
                g.dispose()
            }
            TrayIcon(gambar, "Pengingat Tugas Kuliah").apply {
                isImageAutoSize = true
                tray.add(this)
                trayIcon = this
            }
        }
        ikon.displayMessage(judul, pesan, TrayIcon.MessageType.INFO)
        return true
    }
}

@Composable
actual fun rememberPengingatNotifikasi(): PengingatNotifikasi {
    return remember {
        PengingatNotifikasi { judulTugas, mataKuliah, tenggat, onHasil ->
            try {
                val berhasil = TrayPengingatDesktop.kirim(
                    judul = "Pengingat Tugas: $judulTugas",
                    pesan = "$mataKuliah • Tenggat $tenggat"
                )
                if (berhasil) {
                    onHasil(
                        HasilNotifikasi.Terkirim(
                            "Notifikasi desktop dikirim untuk \"$judulTugas\" (tenggat $tenggat)."
                        )
                    )
                } else {
                    onHasil(
                        HasilNotifikasi.IzinDitolak(
                            "Notifikasi sistem desktop tidak tersedia. Tugas tetap tersimpan dan bisa dipantau di daftar tugas."
                        )
                    )
                }
            } catch (e: Exception) {
                onHasil(
                    HasilNotifikasi.Gagal(
                        e.message ?: "Gagal mengirim notifikasi desktop. Tugas tetap tersimpan di daftar."
                    )
                )
            }
        }
    }
}
