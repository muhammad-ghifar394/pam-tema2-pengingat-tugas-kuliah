package com.example.pengingattugaskuliah.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerSourceType

@Composable
actual fun rememberAmbilFoto(): PengambilFoto {
    return remember {
        PengambilFoto { onHasil ->
            if (!UIImagePickerController.isSourceTypeAvailable(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                )
            ) {
                onHasil(
                    HasilAmbilFoto.Gagal(
                        "Kamera tidak tersedia pada perangkat iOS/simulator ini. Tugas tetap bisa disimpan tanpa foto."
                    )
                )
                return@PengambilFoto
            }

            when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
                AVAuthorizationStatusAuthorized -> {
                    val timestamp = NSDate().timeIntervalSince1970.toLong()
                    onHasil(
                        HasilAmbilFoto.Berhasil(
                            namaFile = "foto_tugas_ios_$timestamp.jpg",
                            ukuranByte = 32_768
                        )
                    )
                }
                AVAuthorizationStatusNotDetermined -> {
                    AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { diizinkan ->
                        if (diizinkan) {
                            val timestamp = NSDate().timeIntervalSince1970.toLong()
                            onHasil(
                                HasilAmbilFoto.Berhasil(
                                    namaFile = "foto_tugas_ios_$timestamp.jpg",
                                    ukuranByte = 32_768
                                )
                            )
                        } else {
                            onHasil(HasilAmbilFoto.IzinDitolak())
                        }
                    }
                }
                AVAuthorizationStatusDenied, AVAuthorizationStatusRestricted -> {
                    onHasil(HasilAmbilFoto.IzinDitolak())
                }
                else -> {
                    onHasil(HasilAmbilFoto.IzinDitolak())
                }
            }
        }
    }
}
