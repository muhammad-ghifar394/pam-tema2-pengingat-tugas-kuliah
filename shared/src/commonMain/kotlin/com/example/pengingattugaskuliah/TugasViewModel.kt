package com.example.pengingattugaskuliah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pengingattugaskuliah.ai.AsistenTugas
import com.example.pengingattugaskuliah.ai.AsistenTugasPalsu
import com.example.pengingattugaskuliah.ai.SaranTugas
import com.example.pengingattugaskuliah.model.MataKuliah
import com.example.pengingattugaskuliah.model.StatusTugas
import com.example.pengingattugaskuliah.model.Tugas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TugasViewModel(
    private val asistenTugas: AsistenTugas = AsistenTugasPalsu()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TugasUiState())

    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    fun bukaForm() {
        _uiState.value = _uiState.value.copy(
            tampilkanForm = true,
            pesanError = null,
            saranAI = null
        )
    }

    fun tutupForm() {
        _uiState.value = _uiState.value.copy(
            tampilkanForm = false,
            pesanError = null,
            saranAI = null
        )
    }

    fun ubahJudul(nilai: String) {
        _uiState.value = _uiState.value.copy(
            judul = nilai,
            pesanError = null,
            saranAI = null
        )
    }

    fun ubahMataKuliah(nilai: String) {
        _uiState.value = _uiState.value.copy(
            mataKuliah = nilai,
            pesanError = null,
            saranAI = null
        )
    }

    fun ubahTenggat(nilai: String) {
        _uiState.value = _uiState.value.copy(
            tenggat = nilai,
            pesanError = null,
            saranAI = null
        )
    }

    fun mintaSaranAI() {
        val state = _uiState.value

        if (state.judul.isBlank() ||
            state.mataKuliah.isBlank() ||
            !validasiTanggal(state.tenggat)
        ) {
            _uiState.value = state.copy(
                pesanError = "Isi judul, mata kuliah, dan tenggat dengan benar sebelum meminta saran AI."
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
                    judul = state.judul,
                    mataKuliah = state.mataKuliah,
                    tenggat = state.tenggat
                )

                _uiState.value = _uiState.value.copy(
                    saranAI = hasil,
                    sedangMemintaSaran = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    sedangMemintaSaran = false,
                    pesanError = "Gagal mendapatkan rekomendasi AI: ${e.message}"
                )
            }
        }
    }

    fun gunakanSaranAI(saran: SaranTugas) {
        _uiState.value = _uiState.value.copy(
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

        if (state.judul.isBlank()) {
            _uiState.value = state.copy(
                pesanError = "Judul tugas wajib diisi."
            )
            return
        }

        if (state.mataKuliah.isBlank()) {
            _uiState.value = state.copy(
                pesanError = "Mata kuliah wajib diisi."
            )
            return
        }

        if (!validasiTanggal(state.tenggat)) {
            _uiState.value = state.copy(
                pesanError = "Tenggat harus berformat YYYY-MM-DD."
            )
            return
        }

        val idBaru = (state.daftarTugas.maxOfOrNull { it.id } ?: 0) + 1

        val tugasBaru = Tugas(
            id = idBaru,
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
            daftarTugas = (state.daftarTugas + tugasBaru)
                .sortedBy { it.tenggat },
            judul = "",
            mataKuliah = "",
            tenggat = "",
            pesanError = null,
            tampilkanForm = false,
            saranAI = null,
            sedangMemintaSaran = false
        )
    }

    private fun validasiTanggal(tanggal: String): Boolean {
        val polaTanggal = Regex("""\d{4}-\d{2}-\d{2}""")
        return polaTanggal.matches(tanggal.trim())
    }
}
