package com.example.pengingattugaskuliah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pengingattugaskuliah.ai.AsistenTugas
import com.example.pengingattugaskuliah.ai.AsistenTugasPalsu
import com.example.pengingattugaskuliah.ai.SaranTugas
import com.example.pengingattugaskuliah.data.SumberTugasJaringan
import com.example.pengingattugaskuliah.data.SumberTugasOffline
import com.example.pengingattugaskuliah.data.pesanUntuk
import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import com.example.pengingattugaskuliah.platform.HasilAmbilFoto
import com.example.pengingattugaskuliah.platform.HasilNotifikasi
import com.example.pengingattugaskuliah.platform.PengambilFoto
import com.example.pengingattugaskuliah.platform.PengingatNotifikasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.pengingattugaskuliah.data.RepositoriTugas

class TugasViewModel(
    private val sumber: RepositoriTugas = SumberTugasJaringan(),
    private val sumberOffline: SumberTugasOffline? = null,
    private val asistenTugas: AsistenTugas = AsistenTugasPalsu()
) : ViewModel() {

    constructor() : this(SumberTugasJaringan(), null, AsistenTugasPalsu())

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    init {
        if (sumberOffline != null) {
            mulaiPantauLokal(sumberOffline)
            muatDrafLokal(sumberOffline)
        }
        muatDaftar()
    }

    private fun mulaiPantauLokal(offline: SumberTugasOffline) {
        viewModelScope.launch {
            offline.pantauSemua().collect { daftarLokal ->
                if (daftarLokal.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        keadaan = KeadaanDaftar.Berhasil(daftarLokal),
                        daftarTugas = daftarLokal
                    )
                }
            }
        }
    }

    private fun muatDrafLokal(offline: SumberTugasOffline) {
        viewModelScope.launch {
            val draf = offline.ambilDraf() ?: return@launch
            val state = _uiState.value
            if (state.judul.isBlank() && state.mataKuliah.isBlank() && state.tenggat.isBlank()) {
                _uiState.value = state.copy(
                    judul = draf.judul,
                    mataKuliah = draf.mataKuliah,
                    tenggat = draf.tenggat,
                    bisaSimpan = cekBisaSimpan(draf.judul, draf.mataKuliah, draf.tenggat)
                )
            }
        }
    }

    fun muatDaftar() {
        val offline = sumberOffline
        if (offline == null) {
            _uiState.value = _uiState.value.copy(keadaan = KeadaanDaftar.Memuat)
            viewModelScope.launch {
                try {
                    val hasil = sumber.ambilSemua()
                    _uiState.value = _uiState.value.copy(
                        keadaan = if (hasil.isEmpty()) KeadaanDaftar.Kosong else KeadaanDaftar.Berhasil(hasil),
                        daftarTugas = hasil
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        keadaan = KeadaanDaftar.Gagal(pesanUntuk(e))
                    )
                }
            }
            return
        }

        val sudahAdaDataLokal = _uiState.value.daftarTugas.isNotEmpty()
        _uiState.value = _uiState.value.copy(
            keadaan = if (sudahAdaDataLokal) _uiState.value.keadaan else KeadaanDaftar.Memuat,
            sedangMenyegarkan = true,
            pesanSinkronisasi = null
        )

        viewModelScope.launch {
            try {
                offline.segarkan()
                val daftarTerbaru = offline.ambilSemuaLokal()
                _uiState.value = _uiState.value.copy(
                    keadaan = if (daftarTerbaru.isEmpty()) KeadaanDaftar.Kosong else KeadaanDaftar.Berhasil(daftarTerbaru),
                    daftarTugas = daftarTerbaru,
                    sedangMenyegarkan = false,
                    pesanSinkronisasi = null
                )
            } catch (e: Exception) {
                val daftarLokal = offline.ambilSemuaLokal()
                if (daftarLokal.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        keadaan = KeadaanDaftar.Berhasil(daftarLokal),
                        daftarTugas = daftarLokal,
                        sedangMenyegarkan = false,
                        pesanSinkronisasi = "Mode offline: menampilkan ${daftarLokal.size} tugas dari penyimpanan lokal."
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        keadaan = KeadaanDaftar.Gagal(pesanUntuk(e)),
                        sedangMenyegarkan = false,
                        pesanSinkronisasi = null
                    )
                }
            }
        }
    }

    private fun cekBisaSimpan(judul: String, mataKuliah: String, tenggat: String): Boolean {
        return judul.isNotBlank() && mataKuliah.isNotBlank() && validasiTanggal(tenggat)
    }

    private fun simpanDrafOtomatis(judul: String, mataKuliah: String, tenggat: String) {
        val offline = sumberOffline ?: return
        viewModelScope.launch {
            if (judul.isBlank() && mataKuliah.isBlank() && tenggat.isBlank()) {
                offline.hapusDraf()
            } else {
                offline.simpanDraf(judul, mataKuliah, tenggat)
            }
        }
    }

    fun bukaForm() {
        val state = _uiState.value
        _uiState.value = state.copy(
            tampilkanForm = true,
            pesanError = null,
            pesanKirim = null,
            sedangMengirim = false,
            saranAI = null,
            bisaSimpan = cekBisaSimpan(state.judul, state.mataKuliah, state.tenggat)
        )
    }

    fun tutupForm() {
        _uiState.value = _uiState.value.copy(
            tampilkanForm = false,
            pesanError = null,
            pesanKirim = null,
            sedangMengirim = false,
            saranAI = null,
            sedangMemintaSaran = false
        )
    }

    fun resetPesanKirim() {
        _uiState.value = _uiState.value.copy(pesanKirim = null)
    }

    fun mintaLampiranFoto(pengambilFoto: PengambilFoto) {
        pengambilFoto.ambil { hasil ->
            prosesHasilFoto(hasil)
        }
    }

    fun prosesHasilFoto(hasil: HasilAmbilFoto) {
        when (hasil) {
            is HasilAmbilFoto.Berhasil -> {
                val ukuranKb = (hasil.ukuranByte / 1024).coerceAtLeast(1)
                _uiState.value = _uiState.value.copy(
                    namaLampiranFoto = hasil.namaFile,
                    ukuranLampiranFotoByte = hasil.ukuranByte,
                    pesanLampiran = "Foto terlampir: ${hasil.namaFile} (~$ukuranKb KB).",
                    izinKameraDitolak = false
                )
            }
            is HasilAmbilFoto.IzinDitolak -> {
                _uiState.value = _uiState.value.copy(
                    pesanLampiran = hasil.pesan,
                    izinKameraDitolak = true
                )
            }
            HasilAmbilFoto.Dibatalkan -> {
                _uiState.value = _uiState.value.copy(
                    pesanLampiran = "Pengambilan foto dibatalkan. Tugas tetap bisa disimpan tanpa foto.",
                    izinKameraDitolak = false
                )
            }
            is HasilAmbilFoto.Gagal -> {
                _uiState.value = _uiState.value.copy(
                    pesanLampiran = hasil.pesan,
                    izinKameraDitolak = false
                )
            }
        }
    }

    fun hapusLampiranFoto() {
        _uiState.value = _uiState.value.copy(
            namaLampiranFoto = null,
            ukuranLampiranFotoByte = null,
            pesanLampiran = null,
            izinKameraDitolak = false
        )
    }

    fun kirimPengingatTugas(tugas: Tugas, pengingat: PengingatNotifikasi) {
        pengingat.kirimPengingat(
            judulTugas = tugas.judul,
            mataKuliah = tugas.mataKuliah.nama,
            tenggat = tugas.tenggat
        ) { hasil ->
            prosesHasilNotifikasi(hasil)
        }
    }

    fun prosesHasilNotifikasi(hasil: HasilNotifikasi) {
        when (hasil) {
            is HasilNotifikasi.Terkirim -> {
                _uiState.value = _uiState.value.copy(
                    pesanNotifikasi = hasil.pesan,
                    izinNotifikasiDitolak = false
                )
            }
            is HasilNotifikasi.IzinDitolak -> {
                _uiState.value = _uiState.value.copy(
                    pesanNotifikasi = hasil.pesan,
                    izinNotifikasiDitolak = true
                )
            }
            is HasilNotifikasi.Gagal -> {
                _uiState.value = _uiState.value.copy(
                    pesanNotifikasi = hasil.pesan,
                    izinNotifikasiDitolak = false
                )
            }
        }
    }

    fun resetPesanNotifikasi() {
        _uiState.value = _uiState.value.copy(
            pesanNotifikasi = null,
            izinNotifikasiDitolak = false
        )
    }

    fun ubahJudul(nilai: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            judul = nilai,
            pesanError = null,
            saranAI = null,
            bisaSimpan = cekBisaSimpan(nilai, state.mataKuliah, state.tenggat)
        )
        simpanDrafOtomatis(nilai, state.mataKuliah, state.tenggat)
    }

    fun ubahMataKuliah(nilai: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            mataKuliah = nilai,
            pesanError = null,
            saranAI = null,
            bisaSimpan = cekBisaSimpan(state.judul, nilai, state.tenggat)
        )
        simpanDrafOtomatis(state.judul, nilai, state.tenggat)
    }

    fun ubahTenggat(nilai: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            tenggat = nilai,
            pesanError = null,
            saranAI = null,
            bisaSimpan = cekBisaSimpan(state.judul, state.mataKuliah, nilai)
        )
        simpanDrafOtomatis(state.judul, state.mataKuliah, nilai)
    }

    fun ubahKategori(kategori: String?) {
        _uiState.value = _uiState.value.copy(
            kategoriDipilih = kategori,
            pesanError = null
        )
    }

    fun ubahUrgensi(urgensi: String?) {
        _uiState.value = _uiState.value.copy(
            urgensiDipilih = urgensi,
            pesanError = null
        )
    }

    fun mintaSaranAI() {
        val state = _uiState.value

        if (state.judul.isBlank() ||
            state.mataKuliah.isBlank() ||
            !validasiTanggal(state.tenggat)
        ) {
            _uiState.value = state.copy(
                pesanError = "Isi judul, mata kuliah, dan tenggat (YYYY-MM-DD) sebelum meminta saran AI."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                sedangMemintaSaran = true,
                pesanError = null,
                saranAI = null
            )

            try {
                val hasil = asistenTugas.sarankan(
                    judul = state.judul.trim(),
                    mataKuliah = state.mataKuliah.trim(),
                    tenggat = state.tenggat.trim()
                )

                _uiState.value = _uiState.value.copy(
                    saranAI = hasil,
                    sedangMemintaSaran = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    sedangMemintaSaran = false,
                    pesanError = "Gagal mendapatkan saran AI: ${e.message ?: "kesalahan tidak diketahui"}"
                )
            }
        }
    }

    fun gunakanSaranAI(saran: SaranTugas) {
        _uiState.value = _uiState.value.copy(
            kategoriDipilih = saran.kategori,
            urgensiDipilih = saran.urgensi,
            saranAI = saran,
            pesanError = null
        )
    }

    fun abaikanSaranAI() {
        _uiState.value = _uiState.value.copy(
            saranAI = null
        )
    }

    fun simpanTugas() {
        val state = _uiState.value
        if (state.sedangMengirim) return

        if (state.judul.isBlank()) {
            _uiState.value = state.copy(pesanError = "Judul tugas wajib diisi.")
            return
        }

        if (state.mataKuliah.isBlank()) {
            _uiState.value = state.copy(pesanError = "Mata kuliah wajib diisi.")
            return
        }

        if (!validasiTanggal(state.tenggat)) {
            _uiState.value = state.copy(pesanError = "Tenggat harus berformat YYYY-MM-DD.")
            return
        }

        val bagianCatatan = buildList {
            state.kategoriDipilih?.takeIf { it.isNotBlank() }?.let { add("Kategori: $it") }
            state.urgensiDipilih?.takeIf { it.isNotBlank() }?.let { add("Urgensi: $it") }
            state.namaLampiranFoto?.takeIf { it.isNotBlank() }?.let { add("Lampiran foto: $it") }
        }
        val catatanGabungan = bagianCatatan.takeIf { it.isNotEmpty() }?.joinToString(" | ")

        val idSementara = (state.daftarTugas.maxOfOrNull { it.id } ?: 0) + 1
        val tugasBaru = Tugas(
            id = idSementara,
            judul = state.judul.trim(),
            mataKuliah = MataKuliah(
                kode = "MK-BARU",
                nama = state.mataKuliah.trim(),
                sks = 3
            ),
            tenggat = state.tenggat.trim(),
            catatan = catatanGabungan,
            status = StatusTugas.BelumDikerjakan
        )

        _uiState.value = state.copy(
            sedangMengirim = true,
            pesanError = null,
            pesanKirim = null
        )

        viewModelScope.launch {
            try {
                val hasilServer = sumberOffline?.kirim(tugasBaru) ?: sumber.kirim(tugasBaru)
                val idFinal = if (_uiState.value.daftarTugas.any { it.id == hasilServer.id }) {
                    idSementara
                } else {
                    hasilServer.id
                }
                val tugasTersimpan = tugasBaru.copy(id = idFinal)
                sumberOffline?.simpanLokal(tugasTersimpan)
                sumberOffline?.hapusDraf()

                val daftarTerbaru = (_uiState.value.daftarTugas + tugasTersimpan)
                    .distinctBy { it.id }
                    .sortedBy { it.tenggat }

                _uiState.value = _uiState.value.copy(
                    keadaan = KeadaanDaftar.Berhasil(daftarTerbaru),
                    daftarTugas = daftarTerbaru,
                    judul = "",
                    mataKuliah = "",
                    tenggat = "",
                    namaLampiranFoto = null,
                    ukuranLampiranFotoByte = null,
                    pesanLampiran = null,
                    izinKameraDitolak = false,
                    saranAI = null,
                    sedangMemintaSaran = false,
                    kategoriDipilih = null,
                    urgensiDipilih = null,
                    pesanError = null,
                    pesanKirim = "Tugas terkirim",
                    sedangMengirim = false,
                    tampilkanForm = false,
                    bisaSimpan = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    sedangMengirim = false,
                    pesanError = pesanUntuk(e),
                    pesanKirim = null
                )
            }
        }
    }

    private fun validasiTanggal(tanggal: String): Boolean {
        val polaTanggal = Regex("""\d{4}-\d{2}-\d{2}""")
        return polaTanggal.matches(tanggal.trim())
    }
}
