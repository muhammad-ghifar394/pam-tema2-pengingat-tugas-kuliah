package com.example.pengingattugaskuliah.ai

import com.example.pengingattugaskuliah.TugasViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AsistenTugasTest {

    private data class KasusUjiAI(
        val id: Int,
        val judul: String,
        val mataKuliah: String,
        val tenggat: String,
        val harapanKategori: String,
        val harapanUrgensi: String
    )

    private val sepuluhKasusUji = listOf(
        KasusUjiAI(1, "Laporan Praktikum UAS", "Pengembangan Aplikasi Mobile", "2026-12-02", "Akademik", "Tinggi"),
        KasusUjiAI(2, "Makalah Bab 2", "Rekayasa Perangkat Lunak", "2026-12-10", "Akademik", "Sedang"),
        KasusUjiAI(3, "Ringkasan Bacaan Opsional", "Sistem Operasi", "2026-12-20", "Akademik", "Rendah"),
        KasusUjiAI(4, "Pengisian KRS Semester Genap", "Administrasi Akademik", "Besok", "Administrasi", "Tinggi"),
        KasusUjiAI(5, "Pengajuan Surat Keterangan Aktif", "Administrasi Prodi", "2026-12-14", "Administrasi", "Sedang"),
        KasusUjiAI(6, "Rapat Evaluasi Panitia", "Organisasi Himpunan", "2026-12-09", "Organisasi", "Sedang"),
        KasusUjiAI(7, "Presentasi Final UKM", "Organisasi Mahasiswa", "Hari ini", "Organisasi", "Tinggi"),
        KasusUjiAI(8, "Jadwal Belajar Mandiri Kotlin", "Pribadi", "2026-12-22", "Pribadi", "Rendah"),
        KasusUjiAI(9, "Perpanjangan Berkas Beasiswa", "Administrasi Kemahasiswaan", "2026-12-12", "Administrasi", "Sedang"),
        KasusUjiAI(10, "Checklist Kebutuhan Umum", "Lainnya", "2026-12-19", "Lainnya", "Sedang")
    )

    @Test
    fun promptMemuatPeranKonteksFormatContohDanSkema() {
        val prompt = susunPromptTugas(
            judul = "Tugas Modul 9",
            mataKuliah = "Pengembangan Aplikasi Mobile",
            tenggat = "2026-12-05"
        )

        assertTrue(prompt.contains("PERAN:"))
        assertTrue(prompt.contains("KONTEKS:"))
        assertTrue(prompt.contains("FORMAT:"))
        assertTrue(prompt.contains("CONTOH:"))
        assertTrue(prompt.contains("Akademik"))
        assertTrue(prompt.contains("Tinggi"))
        assertTrue(prompt.contains("Tugas Modul 9"))
    }

    @Test
    fun parseJsonTerstrukturValidDanMenolakNilaiDiLuarSkema() {
        val validJson = """
            {
              "kategori": "Akademik",
              "urgensi": "Tinggi",
              "alasan": "Tenggat pengumpulan laporan sangat dekat."
            }
        """.trimIndent()

        val saran = parseSaranTugasJson(validJson)
        assertEquals("Akademik", saran.kategori)
        assertEquals("Tinggi", saran.urgensi)
        assertTrue(saran.alasan.isNotBlank())

        val kategoriSalahJson = """
            {
              "kategori": "Hiburan",
              "urgensi": "Tinggi",
              "alasan": "Di luar skema."
            }
        """.trimIndent()
        assertFailsWith<IllegalArgumentException> {
            parseSaranTugasJson(kategoriSalahJson)
        }
    }

    @Test
    fun evaluasiSepuluhKasusUjiSesuaiSkemaDanAkurat() = runTest {
        val asisten = AsistenTugasPalsu()
        var tepat = 0

        for (kasus in sepuluhKasusUji) {
            val hasil = asisten.sarankan(kasus.judul, kasus.mataKuliah, kasus.tenggat)
            assertTrue(hasil.kategori in SkemaSaran.kategori)
            assertTrue(hasil.urgensi in SkemaSaran.urgensi)
            assertTrue(hasil.alasan.isNotBlank())

            val cocok = hasil.kategori == kasus.harapanKategori &&
                hasil.urgensi == kasus.harapanUrgensi
            if (cocok) tepat++
            println("Kasus #${kasus.id}: ${hasil.kategori}/${hasil.urgensi} (harapan: ${kasus.harapanKategori}/${kasus.harapanUrgensi}) -> ${if (cocok) "COCOK" else "BEDA"}")
        }

        val akurasiPersen = tepat * 100 / sepuluhKasusUji.size
        println("Akurasi 10 kasus uji: $tepat/${sepuluhKasusUji.size} ($akurasiPersen%)")
        assertEquals(10, tepat)
    }

    @Test
    fun saranAiTidakTersimpanOtomatisDanBisaDikoreksiAtauDiabaikan() = runTest {
        val viewModel = TugasViewModel(asistenTugas = AsistenTugasPalsu())
        val jumlahTugasAwal = viewModel.uiState.value.daftarTugas.size

        viewModel.bukaForm()
        viewModel.ubahJudul("Laporan Praktikum UAS")
        viewModel.ubahMataKuliah("Pengembangan Aplikasi Mobile")
        viewModel.ubahTenggat("2026-12-02")
        viewModel.mintaSaranAI()

        val stateSetelahSaran = viewModel.uiState.first { it.saranAI != null }
        val saran = stateSetelahSaran.saranAI!!
        assertEquals("Akademik", saran.kategori)
        assertEquals("Tinggi", saran.urgensi)
        // Saran tidak tersimpan otomatis ke daftar tugas maupun field pilihan sebelum dikonfirmasi
        assertEquals(jumlahTugasAwal, stateSetelahSaran.daftarTugas.size)
        assertNull(stateSetelahSaran.kategoriDipilih)
        assertNull(stateSetelahSaran.urgensiDipilih)

        // Pengguna memakai saran lalu mengoreksi urgensi menjadi Sedang
        viewModel.gunakanSaranAI(saran)
        assertEquals("Akademik", viewModel.uiState.value.kategoriDipilih)
        assertEquals("Tinggi", viewModel.uiState.value.urgensiDipilih)

        viewModel.ubahUrgensi("Sedang")
        assertEquals("Sedang", viewModel.uiState.value.urgensiDipilih)

        // Pengguna juga bisa mengabaikan kartu saran AI
        viewModel.abaikanSaranAI()
        assertNull(viewModel.uiState.value.saranAI)
    }
}
