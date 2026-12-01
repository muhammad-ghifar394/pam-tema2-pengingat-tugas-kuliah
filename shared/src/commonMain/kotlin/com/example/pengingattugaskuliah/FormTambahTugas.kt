package com.example.pengingattugaskuliah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pengingattugaskuliah.ai.SaranTugas

@Composable
fun FormTambahTugas(
    judul: String,
    mataKuliah: String,
    tenggat: String,
    pesanError: String?,
    bisaSimpan: Boolean = false,
    namaLampiranFoto: String? = null,
    pesanLampiran: String? = null,
    izinKameraDitolak: Boolean = false,
    onJudulBerubah: (String) -> Unit,
    onMataKuliahBerubah: (String) -> Unit,
    onTenggatBerubah: (String) -> Unit,
    onAmbilFoto: () -> Unit = {},
    onHapusLampiran: () -> Unit = {},
    onSimpan: () -> Unit,
    onBatal: () -> Unit,
    onMintaSaran: () -> Unit = {},
    saranAI: SaranTugas? = null,
    sedangMemintaSaran: Boolean = false,
    onGunakanSaran: (SaranTugas) -> Unit = {},
    onAbaikanSaran: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Tambah Tugas")

        KolomTeks(
            nilai = judul,
            label = "Judul tugas",
            onNilaiBerubah = onJudulBerubah
        )

        KolomTeks(
            nilai = mataKuliah,
            label = "Mata kuliah",
            onNilaiBerubah = onMataKuliahBerubah
        )

        KolomTeks(
            nilai = tenggat,
            label = "Tenggat (YYYY-MM-DD)",
            onNilaiBerubah = onTenggatBerubah
        )

<<<<<<< HEAD
        OutlinedButton(
            onClick = onMintaSaran,
            enabled = !sedangMemintaSaran &&
                    judul.isNotBlank() &&
                    mataKuliah.isNotBlank() &&
                    tenggat.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (sedangMemintaSaran) {
                    "AI sedang menganalisis..."
                } else {
                    "Minta Rekomendasi AI"
                }
            )
        }

        if (saranAI != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Rekomendasi AI")
                Text("Kategori: ${saranAI.kategori}")
                Text("Urgensi: ${saranAI.urgensi}")
                Text("Alasan: ${saranAI.alasan}")

                Button(
                    onClick = { onGunakanSaran(saranAI) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Gunakan Saran")
                }

                OutlinedButton(
                    onClick = onAbaikanSaran,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abaikan")
=======
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onAmbilFoto,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (namaLampiranFoto == null) "Ambil Foto Soal (Opsional)" else "Ganti Foto Soal")
            }
            if (namaLampiranFoto != null) {
                OutlinedButton(onClick = onHapusLampiran) {
                    Text("Hapus")
>>>>>>> origin/main
                }
            }
        }

<<<<<<< HEAD
=======
        if (pesanLampiran != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (izinKameraDitolak) Color(0xFFFFF3E0) else Color(0xFFE7F0FA)
                )
            ) {
                Text(
                    text = pesanLampiran,
                    color = if (izinKameraDitolak) Color(0xFF9A3412) else Color(0xFF0A66C2),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

>>>>>>> origin/main
        if (pesanError != null) {
            Text(
                text = pesanError,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = onSimpan,
            enabled = bisaSimpan,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan Tugas")
        }

        OutlinedButton(
            onClick = onBatal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Batal")
        }
    }
}
