package com.example.pengingattugaskuliah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pengingattugaskuliah.data.SumberTugasJaringan
import com.example.pengingattugaskuliah.data.pesanUntuk
import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TugasViewModel(
    private val sumber: SumberTugasJaringan = SumberTugasJaringan()
) : ViewModel() {

    constructor() : this(SumberTugasJaringan())

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    init {
        muatDaftar()
    }

    fun muatDaftar() {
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
    }

    private fun cekBisaSimpan(judul: String, mataKuliah: String, tenggat: String): Boolean {
        return judul.isNotBlank() && mataKuliah.isNotBlank() && validasiTanggal(tenggat)
    }

    fun bukaForm() {
        val state = _uiState.value
        _uiState.value = state.copy(
            tampilkanForm = true,
            pesanError = null,
            pesanKirim = null,
            sedangMengirim = false,
            bisaSimpan = cekBisaSimpan(state.judul, state.mataKuliah, state.tenggat)
        )
    }

    fun tutupForm() {
        _uiState.value = _uiState.value.copy(
            tampilkanForm = false,
            pesanError = null,
            pesanKirim = null,
            sedangMengirim = false
        )
    }

    fun resetPesanKirim() {
        _uiState.value = _uiState.value.copy(pesanKirim = null)
    }

    fun ubahJudul(nilai: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            judul = nilai,
            pesanError = null,
            bisaSimpan = cekBisaSimpan(nilai, state.mataKuliah, state.tenggat)
        )
    }

    fun ubahMataKuliah(nilai: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            mataKuliah = nilai,
            pesanError = null,
            bisaSimpan = cekBisaSimpan(state.judul, nilai, state.tenggat)
        )
    }

    fun ubahTenggat(nilai: String) {
        val state = _uiState.value
        _uiState.value = state.copy(
            tenggat = nilai,
            pesanError = null,
            bisaSimpan = cekBisaSimpan(state.judul, state.mataKuliah, nilai)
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
            catatan = null,
            status = StatusTugas.BelumDikerjakan
        )

        _uiState.value = state.copy(
            sedangMengirim = true,
            pesanError = null,
            pesanKirim = null
        )

        viewModelScope.launch {
            try {
                val hasilServer = sumber.kirim(tugasBaru)
                val idFinal = if (_uiState.value.daftarTugas.any { it.id == hasilServer.id }) {
                    idSementara
                } else {
                    hasilServer.id
                }
                val tugasTersimpan = tugasBaru.copy(id = idFinal)
                val daftarTerbaru = (_uiState.value.daftarTugas + tugasTersimpan)
                    .sortedBy { it.tenggat }

                _uiState.value = _uiState.value.copy(
                    keadaan = KeadaanDaftar.Berhasil(daftarTerbaru),
                    daftarTugas = daftarTerbaru,
                    judul = "",
                    mataKuliah = "",
                    tenggat = "",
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