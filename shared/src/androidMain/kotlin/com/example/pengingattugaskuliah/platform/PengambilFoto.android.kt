package com.example.pengingattugaskuliah.platform

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberAmbilFoto(): PengambilFoto {
    val context = LocalContext.current
    val callbackMenunggu = remember { mutableStateOf<((HasilAmbilFoto) -> Unit)?>(null) }

    val peluncurKamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val callback = callbackMenunggu.value
        callbackMenunggu.value = null
        if (callback == null) return@rememberLauncherForActivityResult

        if (bitmap == null) {
            callback(HasilAmbilFoto.Dibatalkan)
        } else {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            val bytes = stream.toByteArray()
            callback(
                HasilAmbilFoto.Berhasil(
                    namaFile = "foto_tugas_${System.currentTimeMillis()}.jpg",
                    ukuranByte = bytes.size
                )
            )
        }
    }

    val bukaKameraAman: () -> Unit = {
        try {
            peluncurKamera.launch(null)
        } catch (_: ActivityNotFoundException) {
            val callback = callbackMenunggu.value
            callbackMenunggu.value = null
            callback?.invoke(
                HasilAmbilFoto.Gagal(
                    "Aplikasi kamera tidak ditemukan di perangkat ini. Tugas tetap bisa disimpan tanpa foto."
                )
            )
        } catch (e: Exception) {
            val callback = callbackMenunggu.value
            callbackMenunggu.value = null
            callback?.invoke(
                HasilAmbilFoto.Gagal(
                    e.message ?: "Gagal membuka kamera. Tugas tetap bisa disimpan tanpa foto."
                )
            )
        }
    }

    val peluncurIzin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (diizinkan) {
            bukaKameraAman()
        } else {
            val callback = callbackMenunggu.value
            callbackMenunggu.value = null
            callback?.invoke(HasilAmbilFoto.IzinDitolak())
        }
    }

    return remember(context, peluncurKamera, peluncurIzin) {
        PengambilFoto { onHasil ->
            callbackMenunggu.value = onHasil
            val sudahDiizinkan = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

            if (sudahDiizinkan) {
                bukaKameraAman()
            } else {
                peluncurIzin.launch(Manifest.permission.CAMERA)
            }
        }
    }
}
