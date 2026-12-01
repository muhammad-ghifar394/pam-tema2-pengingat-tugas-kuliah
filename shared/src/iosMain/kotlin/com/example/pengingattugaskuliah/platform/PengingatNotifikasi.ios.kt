package com.example.pengingattugaskuliah.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

@Composable
actual fun rememberPengingatNotifikasi(): PengingatNotifikasi {
    return remember {
        PengingatNotifikasi { judulTugas, mataKuliah, tenggat, onHasil ->
            val center = UNUserNotificationCenter.currentNotificationCenter()
            center.requestAuthorizationWithOptions(
                options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound
            ) { diizinkan, error ->
                if (error != null) {
                    onHasil(
                        HasilNotifikasi.Gagal(
                            error.localizedDescription
                        )
                    )
                    return@requestAuthorizationWithOptions
                }

                if (!diizinkan) {
                    onHasil(HasilNotifikasi.IzinDitolak())
                    return@requestAuthorizationWithOptions
                }

                val konten = UNMutableNotificationContent().apply {
                    setTitle("Pengingat Tugas: $judulTugas")
                    setBody("$mataKuliah • Tenggat $tenggat")
                }
                val pemicu = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                    timeInterval = 1.0,
                    repeats = false
                )
                val permintaan = UNNotificationRequest.requestWithIdentifier(
                    identifier = "pengingat_${judulTugas.hashCode()}",
                    content = konten,
                    trigger = pemicu
                )
                center.addNotificationRequest(permintaan) { err ->
                    if (err != null) {
                        onHasil(HasilNotifikasi.Gagal(err.localizedDescription))
                    } else {
                        onHasil(
                            HasilNotifikasi.Terkirim(
                                "Notifikasi iOS dijadwalkan untuk \"$judulTugas\" (tenggat $tenggat)."
                            )
                        )
                    }
                }
            }
        }
    }
}
