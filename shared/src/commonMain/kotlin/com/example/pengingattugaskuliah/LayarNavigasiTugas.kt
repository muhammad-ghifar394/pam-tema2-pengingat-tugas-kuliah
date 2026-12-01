package com.example.pengingattugaskuliah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pengingattugaskuliah.ai.SaranTugas
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import com.example.pengingattugaskuliah.model.label

private val biruAksen = Color(0xFF0A66C2)

@Composable
fun LayarDaftarTugas(
    keadaan: KeadaanDaftar,
    onCobaLagi: () -> Unit,
    onBukaDetail: (Int) -> Unit,
    pesanSinkronisasi: String? = null,
    sedangMenyegarkan: Boolean = false,
    modifier: Modifier = Modifier
) {
    when (keadaan) {
        KeadaanDaftar.Memuat -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = biruAksen)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Memuat daftar tugas...")
            }
        }
        is KeadaanDaftar.Gagal -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = keadaan.pesan,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onCobaLagi,
                    colors = ButtonDefaults.buttonColors(containerColor = biruAksen)
                ) {
                    Text("Coba lagi")
                }
            }
        }
        KeadaanDaftar.Kosong -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Belum ada daftar tugas.")
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onCobaLagi,
                    colors = ButtonDefaults.buttonColors(containerColor = biruAksen)
                ) {
                    Text("Muat ulang")
                }
            }
        }
        is KeadaanDaftar.Berhasil -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "PENGINGAT TUGAS KULIAH",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Tugas (${keadaan.daftar.size} item)",
                            style = MaterialTheme.typography.titleMedium,
                            color = biruAksen
                        )
                        OutlinedButton(
                            onClick = onCobaLagi,
                            enabled = !sedangMenyegarkan
                        ) {
                            Text(if (sedangMenyegarkan) "Menyegarkan..." else "Segarkan")
                        }
                    }
                    if (pesanSinkronisasi != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F0FA))
                        ) {
                            Text(
                                text = pesanSinkronisasi,
                                color = biruAksen,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                items(
                    items = olahDaftarTugas(keadaan.daftar),
                    key = { tugas -> tugas.id }
                ) { tugas ->
                    CardTugas(
                        tugas = tugas,
                        onKlik = { onBukaDetail(tugas.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun LayarFormTugas(
    uiState: TugasUiState,
    onJudulBerubah: (String) -> Unit,
    onMataKuliahBerubah: (String) -> Unit,
    onTenggatBerubah: (String) -> Unit,
    onAmbilFoto: () -> Unit = {},
    onHapusLampiran: () -> Unit = {},
    onMintaSaran: () -> Unit = {},
    onGunakanSaran: (SaranTugas) -> Unit = {},
    onAbaikanSaran: () -> Unit = {},
    onUbahKategori: (String?) -> Unit = {},
    onUbahUrgensi: (String?) -> Unit = {},
    onSimpanDanKembali: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Tambah Tugas Baru",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = biruAksen
        )
        FormTambahTugas(
            judul = uiState.judul,
            mataKuliah = uiState.mataKuliah,
            tenggat = uiState.tenggat,
            pesanError = uiState.pesanError,
            bisaSimpan = uiState.bisaSimpan && !uiState.sedangMengirim,
            namaLampiranFoto = uiState.namaLampiranFoto,
            pesanLampiran = uiState.pesanLampiran,
            izinKameraDitolak = uiState.izinKameraDitolak,
            onJudulBerubah = onJudulBerubah,
            onMataKuliahBerubah = onMataKuliahBerubah,
            onTenggatBerubah = onTenggatBerubah,
            onAmbilFoto = onAmbilFoto,
            onHapusLampiran = onHapusLampiran,
            onMintaSaran = onMintaSaran,
            saranAI = uiState.saranAI,
            sedangMemintaSaran = uiState.sedangMemintaSaran,
            kategoriDipilih = uiState.kategoriDipilih,
            urgensiDipilih = uiState.urgensiDipilih,
            onUbahKategori = onUbahKategori,
            onUbahUrgensi = onUbahUrgensi,
            onGunakanSaran = onGunakanSaran,
            onAbaikanSaran = onAbaikanSaran,
            onSimpan = onSimpanDanKembali,
            onBatal = onBatal
        )
        if (uiState.sedangMengirim) {
            Text("Mengirim tugas ke server...", color = biruAksen)
        }
    }
}

@Composable
fun LayarDetailTugas(
    tugas: Tugas?,
    onKembali: () -> Unit,
    pesanNotifikasi: String? = null,
    izinNotifikasiDitolak: Boolean = false,
    onKirimPengingat: (Tugas) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Detail Tugas",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = biruAksen
        )
        if (tugas == null) {
            Text("Data tugas tidak ditemukan.")
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tugas.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("ID Tugas: ${tugas.id}")
                    Text("Mata kuliah: ${tugas.mataKuliah.nama} (${tugas.mataKuliah.kode})")
                    Text("Tenggat: ${tugas.tenggat}")
                    Text("Status: ${tugas.status.label()}")
                    Text("Catatan: ${tugas.catatan ?: "-"}")
                }
            }
            OutlinedButton(
                onClick = { onKirimPengingat(tugas) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Aktifkan Pengingat Notifikasi")
            }
            if (pesanNotifikasi != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (izinNotifikasiDitolak) Color(0xFFFFF3E0) else Color(0xFFE7F0FA)
                    )
                ) {
                    Text(
                        text = pesanNotifikasi,
                        color = if (izinNotifikasiDitolak) Color(0xFF9A3412) else biruAksen,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        Button(
            onClick = onKembali,
            colors = ButtonDefaults.buttonColors(containerColor = biruAksen)
        ) {
            Text("< Kembali")
        }
    }
}

@Composable
fun LayarStatistikTugas(
    daftarTugas: List<Tugas>,
    modifier: Modifier = Modifier
) {
    val belum = daftarTugas.count { it.status is StatusTugas.BelumDikerjakan }
    val dikerjakan = daftarTugas.count { it.status is StatusTugas.Dikerjakan }
    val selesai = daftarTugas.count { it.status is StatusTugas.Selesai }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Statistik Tugas",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = biruAksen
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total tugas: ${daftarTugas.size}")
                Spacer(modifier = Modifier.height(6.dp))
                Text("Belum dikerjakan: $belum")
                Text("Sedang dikerjakan: $dikerjakan")
                Text("Selesai: $selesai")
            }
        }
    }
}

@Composable
fun LayarTentangKelompok(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Tentang Aplikasi",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = biruAksen
        )
        Text("Tema: Pengingat Tugas Kuliah")
        Text("Platform: ${getPlatform().name}")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Anggota Kelompok:", fontWeight = FontWeight.Bold)
        Text("1. Adhitya Warman - 124140007")
        Text("2. Roy Kurniawan - 124140024")
        Text("3. Muhammad Ghifar - 124140091")
        Text("4. Reza Lesmana Julgi - 124140115")
    }
}