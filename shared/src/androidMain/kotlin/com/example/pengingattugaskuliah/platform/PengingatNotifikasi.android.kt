package com.example.pengingattugaskuliah.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private const val CHANNEL_PENGINGAT_ID = "pengingat_tugas_kuliah_channel"

private data class PermintaanNotifikasi(
    val judulTugas: String,
    val mataKuliah: String,
    val tenggat: String,
    val onHasil: (HasilNotifikasi) -> Unit
)

@Composable
actual fun rememberPengingatNotifikasi(): PengingatNotifikasi {
    val context = LocalContext.current
    val permintaanMenunggu = remember { mutableStateOf<PermintaanNotifikasi?>(null) }

    val peluncurIzin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        val permintaan = permintaanMenunggu.value
        permintaanMenunggu.value = null
        if (permintaan == null) return@rememberLauncherForActivityResult

        if (diizinkan) {
            tampilkanNotifikasiAndroid(context, permintaan)
        } else {
            permintaan.onHasil(HasilNotifikasi.IzinDitolak())
        }
    }

    return remember(context, peluncurIzin) {
        PengingatNotifikasi { judulTugas, mataKuliah, tenggat, onHasil ->
            val permintaan = PermintaanNotifikasi(judulTugas, mataKuliah, tenggat, onHasil)

            val perluIzinRuntime = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED

            if (perluIzinRuntime) {
                permintaanMenunggu.value = permintaan
                peluncurIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                tampilkanNotifikasiAndroid(context, permintaan)
            }
        }
    }
}

private fun tampilkanNotifikasiAndroid(
    context: Context,
    permintaan: PermintaanNotifikasi
) {
    try {
        val managerCompat = NotificationManagerCompat.from(context)
        if (!managerCompat.areNotificationsEnabled()) {
            permintaan.onHasil(HasilNotifikasi.IzinDitolak())
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_PENGINGAT_ID,
                "Pengingat Tugas Kuliah",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi pengingat tenggat tugas kuliah"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }

        val notifikasi = NotificationCompat.Builder(context, CHANNEL_PENGINGAT_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pengingat Tugas: ${permintaan.judulTugas}")
            .setContentText("${permintaan.mataKuliah} • Tenggat ${permintaan.tenggat}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val idNotifikasi = (permintaan.judulTugas.hashCode() and 0x7FFFFFFF) + 100
        managerCompat.notify(idNotifikasi, notifikasi)
        permintaan.onHasil(
            HasilNotifikasi.Terkirim(
                "Notifikasi pengingat dikirim untuk \"${permintaan.judulTugas}\" (tenggat ${permintaan.tenggat})."
            )
        )
    } catch (_: SecurityException) {
        permintaan.onHasil(HasilNotifikasi.IzinDitolak())
    } catch (e: Exception) {
        permintaan.onHasil(
            HasilNotifikasi.Gagal(
                e.message ?: "Gagal menampilkan notifikasi. Tugas tetap bisa dipantau di daftar."
            )
        )
    }
}
