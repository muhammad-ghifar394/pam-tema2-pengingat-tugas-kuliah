## Pertemuan 1. Membuat repo, mengisi tema, dan nama anggota

# Tema 2. Pengingat Tugas Kuliah

## Identitas Kelompok

| No. | Nama Anggota | NIM | Jabatan |
| :-: | :--- | :--- | :--- |
| 1 | Adhitya Warman | 124140007 | Ketua |
| 2 | Roy Kurniawan | 124140024 | Anggota |
| 3 | Muhammad Ghifar | 124140091 | Anggota |
| 4 | Reza Lesmana Julgi | 124140115 | Anggota |

## Dokumentasi

<img src="https://github.com/AW2606/fotodokumtugas/blob/df78344158af137167cd25af14f97d68b2c49e0a/DOKUM/PAM/Pertemuan1/Pert1.png" alt="Dokumentasi Pertemuan 1" width="200">


## Pertemuan 2. Model Data, Coroutines, dan Flow

Yang dibuat minggu ini:

- Model data `Tugas`, `MataKuliah`, dan sealed class `StatusTugas` (Belum Dikerjakan, Dikerjakan, Selesai) di `commonMain/model`.
- Sumber data palsu `SumberTugasPalsu` dengan `delay` dan `Flow` perubahan status di `commonMain/data`.
- Test kecil `SumberTugasPalsuTest` yang mencetak perubahan status ke konsol.

| Nama Anggota | Bagian |
| :--- | :--- |
| Adhitya Warman | Model data |
| Roy Kurniawan | Sumber data palsu |
| Muhammad Ghifar | Coroutines dan Flow |
| Reza Lesmana Julgi | Test / bukti berjalan |

Jalankan dengan `./gradlew :shared:jvmTest`, contoh keluarannya:

```
Sebelum collect
Belum dikerjakan
Dikerjakan 50%
Selesai, dikumpulkan 2026-10-26 21.00
Sesudah collect
```

## Dokumentasi
![Image Alt](https://github.com/AW2606/fotodokumtugas/blob/306be806e3176316e191b77e8d986c41721e1383/DOKUM/PAM/Pertemuan2/dokum.png)

## Pertemuan 3. Layar Daftar untuk Tema Kelompok

Yang dibuat minggu ini:

- Layar daftar menggunakan `LazyColumn` yang menampilkan data tugas dari `daftarTugasPalsu`.
- Komponen `CardTugas` untuk menampilkan informasi tugas (judul, mata kuliah, tenggat, dan catatan) beserta label status dari sealed class `StatusTugas`.
- Fungsi `olahDaftarTugas` di `PengolahanTugas.kt` untuk mengurutkan tugas sebelum ditampilkan berdasarkan tenggat waktu (`sortedBy`).
- Komponen `TombolTambahTugas` sebagai tombol aksi utama (Floating Action Button / FAB) pada `Scaffold`.
- Penambahan data dummy di `DataTugasPalsu.kt` menjadi 10 item tugas.

| Nama Anggota | Bagian |
| :--- | :--- |
| Adhitya Warman | Logika pengolahan data (`PengolahanTugas.kt`) dan integrasi layar utama (`App.kt`) |
| Roy Kurniawan | Penyiapan 10 data tugas dummy di `DataTugasPalsu.kt` |
| Muhammad Ghifar | Pembuatan composable `CardTugas.kt` |
| Reza Lesmana Julgi | Pembuatan FAB `AksiTugas.kt` dan dokumentasi |

## Dokumentasi
![Image Alt](https://github.com/AW2606/fotodokumtugas/blob/1b07e37eb86fde05b57a7885fdf0e28cc4cfb2c4/DOKUM/PAM/pertemuan3/dokum.jpeg)

## Pertemuan 4. State dan MVVM

### Yang dibuat minggu ini:

- Pembuatan form tambah tugas untuk memasukkan judul tugas, mata kuliah, dan tenggat waktu.
- Pembuatan komponen `KolomTeks.kt` sebagai input reusable yang bersifat stateless.
- Pengelolaan state aplikasi menggunakan `TugasUiState.kt`.
- Implementasi `TugasViewModel.kt` menggunakan `MutableStateFlow` dan `StateFlow`.
- Validasi input untuk memastikan judul dan mata kuliah tidak kosong.
- Integrasi form dengan `App.kt` agar tugas baru dapat ditambahkan ke daftar melalui tombol Simpan.
- Pengujian proses penambahan tugas dan validasi input pada `commonTest`.

### Pembagian Tugas Kelompok

| Nama Anggota | Bagian |
|---|---|
| Muhammad Ghifar | Pengelolaan state UI (`TugasUiState.kt`) dan ViewModel (`TugasViewModel.kt`) |
| Reza Lesmana Julgi | Pembuatan komponen input (`KolomTeks.kt`) dan form tambah tugas (`FormTambahTugas.kt`) |
| Adhitya Warman | Integrasi form dan ViewModel pada `App.kt`, serta tombol tambah (`AksiTugas.kt`) |
| Roy Kurniawan | Pengujian pada `commonTest` dan dokumentasi |

### Dokumentasi

**1. Form Tambah Tugas**

![Image Alt](https://github.com/AW2606/fotodokumtugas/blob/f2321afc8c2c2bbf926852099b49f9cc4c792273/DOKUM/PAM/pertemuan4/sebelum.png)

**2. Daftar Tugas Setelah Data Ditambahkan**

![Image Alt](https://github.com/AW2606/fotodokumtugas/blob/f2321afc8c2c2bbf926852099b49f9cc4c792273/DOKUM/PAM/pertemuan4/sesudah.png)

### Hasil Pengerjaan

Checkpoint Pertemuan 4 mengembangkan aplikasi Pengingat Tugas Kuliah dengan menerapkan konsep state dan MVVM. State dan logika penambahan tugas dikelola melalui ViewModel, sedangkan tampilan menggunakan komponen Compose yang reusable. Pengguna dapat mengisi form dan menambahkan tugas ke daftar. Pengujian dilakukan untuk memeriksa validasi input dan proses penambahan tugas.

## Pertemuan 5. Navigasi Antar Layar

### Yang dibuat minggu ini:

- Pembuatan rute bertipe (`@Serializable`) di `RuteTugas.kt` untuk daftar tugas, form tambah tugas, detail tugas, statistik, dan tentang aplikasi.
- Pemasangan `NavHost` dan menu bawah (`NavigationBar`) di `App.kt` dengan pengaturan `popUpTo` (`saveState = true`), `launchSingleTop = true`, dan `restoreState = true` agar perpindahan tab tidak menumpuk back stack.
- Pembuatan layar detail tugas yang membaca argumen `tugasId` melalui `toRoute<RuteDetailTugas>()`, serta layar statistik dan tentang kelompok.

### Peta Navigasi

- Tab **Daftar Tugas** (`RuteDaftarTugas`) -> tombol tambah (+) ke **Form Tambah Tugas** (`RuteFormTugas`), lalu kembali ke daftar saat simpan atau batal (`popBackStack()`).
- Tab **Daftar Tugas** (`RuteDaftarTugas`) -> klik `CardTugas` ke **Detail Tugas** (`RuteDetailTugas(tugasId)`), lalu kembali ke daftar (`popBackStack()`).
- Tab **Statistik** (`RuteStatistikTugas`) -> menampilkan ringkasan jumlah tugas per status.
- Tab **Tentang** (`RuteTentangKelompok`) -> menampilkan informasi tema, platform, dan anggota kelompok.

| Rute (`@Serializable`) | Layar / Tujuan | Argumen | Menu Bawah | Catatan Alur |
| :--- | :--- | :--- | :---: | :--- |
| `RuteDaftarTugas` | Daftar Tugas | - | Ya | Halaman awal, menampilkan daftar tugas urut tenggat dan tombol tambah |
| `RuteFormTugas` | Form Tambah Tugas | - | Tidak | Menambah tugas baru lewat `TugasViewModel`, kembali dengan `popBackStack()` |
| `RuteDetailTugas(tugasId)` | Detail Tugas | `tugasId: Int` | Tidak | Dibuka dari item tugas memakai `toRoute`, menampilkan detail dan status tugas |
| `RuteStatistikTugas` | Statistik Tugas | - | Ya | Menampilkan jumlah tugas berdasarkan status (Belum dikerjakan, Dikerjakan, Selesai) |
| `RuteTentangKelompok` | Tentang Aplikasi | - | Ya | Menampilkan tema, platform (`getPlatform().name`), dan daftar anggota kelompok |

## Pertemuan 6. Networking REST API dengan Ktor

### Alamat API yang Digunakan

Base URL: `https://jsonplaceholder.typicode.com`

| Method | Endpoint | Fungsi di `TugasApi` | Keterangan |
| :--- | :--- | :--- | :--- |
| `GET` | `/todos` | `ambilSemua()` | Mengambil seluruh daftar tugas dari server |
| `GET` | `/todos/{id}` | `ambilSatu(id)` | Mengambil detail satu tugas berdasarkan ID |
| `POST` | `/todos` | `kirim(tugas)` | Mengirim data tugas baru dalam format JSON |

### Yang dibuat minggu ini:

- Pemasangan Ktor Client (`ContentNegotiation` dan `kotlinx-serialization-json`) beserta engine untuk masing-masing platform, dan penambahan izin `INTERNET` di `AndroidManifest.xml`.
- Pembuatan `TugasDto.kt` dan fungsi `keTugas()` untuk mengubah data JSON dari API menjadi model `Tugas`.
- Pembuatan fungsi `buatClient()` dan kelas `TugasApi` di `TugasApi.kt` untuk operasi `GET` semua, `GET` satu, dan `POST`.
- Pembuatan `SumberTugasJaringan` dan fungsi `pesanUntuk(e)` di `SumberTugasJaringan.kt` untuk menangani error jaringan, timeout, HTTP, dan serialisasi.
- Penerapan empat keadaan layar (`Memuat`, `Berhasil`, `Gagal` dengan tombol Coba Lagi, dan `Kosong`) di `TugasUiState.kt`, `TugasViewModel.kt`, dan `LayarNavigasiTugas.kt`, serta pengiriman form ke API.
- Pengujian unit untuk API, repository jaringan, dan ViewModel di `commonTest` (`./gradlew :shared:jvmTest`).

## Pertemuan 7. Penyimpanan Lokal dan Offline-first

### Yang dibuat minggu ini:

- Pemasangan SQLDelight 2.0.2 pada proyek serta pembuatan skema tabel `TugasLokal` dan `DrafTugas`.
- Pembuatan `expect`/`actual` `DatabaseDriverFactory` untuk platform Android, JVM (Desktop), dan iOS.
- Pembuatan `SumberTugasOffline` di `commonMain/data` untuk menyimpan data tugas ke database lokal, menyegarkan data dari jaringan, memantau perubahan data lewat `Flow`, dan menyimpan draf form secara otomatis.
- Integrasi `SumberTugasOffline` ke `TugasUiState`, `TugasViewModel`, `LayarNavigasiTugas`, `App.kt`, serta entry point tiap platform (`MainActivity.kt`, `desktopApp/main.kt`, dan `MainViewController.kt`).
- Pengujian daftar tugas dalam Mode Pesawat setelah aplikasi ditutup dan dibuka ulang untuk memastikan data tetap tampil dari penyimpanan lokal.

### Dokumentasi Mode Pesawat

![Dokumentasi Mode Pesawat Pertemuan 7](docs/pertemuan7-mode-pesawat.png)

## Pertemuan 8. Fitur Platform (Kamera & Notifikasi Pengingat)

### Yang dibuat minggu ini:

1. **Interface / `expect` di `commonMain` lengkap dengan versi fake**:
- `PengambilFoto` (`rememberAmbilFoto()`, `HasilAmbilFoto`, dan `PengambilFotoFake`) di `shared/src/commonMain/kotlin/.../platform/PengambilFoto.kt`.
- `PengingatNotifikasi` (`rememberPengingatNotifikasi()`, `HasilNotifikasi`, dan `PengingatNotifikasiFake`) di `shared/src/commonMain/kotlin/.../platform/PengingatNotifikasi.kt`.
2. **Implementasi per platform (`actual`)**:
- **Android (`androidMain`)**: mengambil foto soal via `ActivityResultContracts.TakePicturePreview` setelah izin `CAMERA` disetujui, serta mengirim notifikasi lokal via `NotificationManagerCompat` setelah izin `POST_NOTIFICATIONS` disetujui (Android 13+).
- **Desktop (`jvmMain`)**: memilih berkas gambar lampiran via `java.awt.FileDialog` dan mengirim notifikasi desktop via `java.awt.SystemTray`.
- **iOS (`iosMain`)**: pemeriksaan/permintaan izin kamera via `AVCaptureDevice` dan penjadwalan notifikasi lokal via `UNUserNotificationCenter`.
3. **Deklarasi izin di dua tempat & diminta saat tombol ditekan**:
- `androidApp/src/main/AndroidManifest.xml`: `CAMERA`, `POST_NOTIFICATIONS`, serta `<uses-feature android:name="android.hardware.camera" android:required="false" />`.
- `iosApp/iosApp/Info.plist`: `NSCameraUsageDescription` dan `NSPhotoLibraryUsageDescription`.
- Izin runtime tidak diminta saat aplikasi dibuka, melainkan saat pengguna menekan tombol **Ambil Foto Soal (Opsional)** di form atau **Aktifkan Pengingat Notifikasi** di layar detail tugas.
4. **Jalur saat izin ditolak**:
- Jika izin kamera ditolak, muncul pesan pemberitahuan di form dan pengguna **tetap bisa menyimpan tugas tanpa foto lampiran**.
- Jika izin notifikasi ditolak, muncul pesan pemberitahuan di detail tugas dan pengguna **tetap bisa memantau seluruh tugas di daftar tugas** (termasuk saat offline).
5. **Pengujian unit**:
- `FiturPlatformTest` di `commonTest` menguji jalur berhasil maupun izin ditolak memakai `PengambilFotoFake` dan `PengingatNotifikasiFake`.

### Checklist Checkpoint Minggu 8

| Kriteria | Status | Implementasi |
| :--- | :---: | :--- |
| 1. Fitur platform tema (`expect`/`actual` atau interface) | Selesai | `PengambilFoto` (`rememberAmbilFoto`) & `PengingatNotifikasi` (`rememberPengingatNotifikasi`) beserta fake di `commonMain/platform` |
| 2. Berjalan di dua platform | Selesai | Android (`androidApp` + `androidMain`) dan Desktop (`desktopApp` + `jvmMain`), ditambah target `iosMain` |
| 3. Izin diminta saat dibutuhkan & aplikasi tetap jalan saat ditolak | Selesai | Izin `CAMERA` dan `POST_NOTIFICATIONS` diminta saat tombol ditekan; saat ditolak, tugas tetap bisa disimpan tanpa foto dan dipantau tanpa notifikasi |

### Cara Menjalankan & Menguji

- **Unit test (`commonTest` via JVM)**: `./gradlew :shared:jvmTest`
- **Build APK Android**: `./gradlew :androidApp:assembleDebug`
- **Jalankan Desktop**: `./gradlew :desktopApp:run`

## Pertemuan 9. Integrasi Fitur AI (Gemini Structured JSON)

### Yang dibuat minggu ini:

1. **Prompt tema (`PromptTugas.kt`)**:
   - Menyusun prompt terstruktur berisi **PERAN**, **KONTEKS** (judul, mata kuliah, tenggat), daftar nilai yang diperbolehkan, **FORMAT** JSON 3 field (`kategori`, `urgensi`, `alasan`), **CONTOH**, dan **ATURAN** di `shared/src/commonMain/kotlin/.../ai/PromptTugas.kt`.
2. **Skema, data class, & panggilan Gemini JSON (`SkemaSaran.kt`, `SaranTugas.kt`, `AsistenGemini.kt`)**:
   - `SaranTugas` (`@Serializable`) dan `SkemaSaran` mendefinisikan nilai valid untuk `kategori` (`Akademik`, `Administrasi`, `Organisasi`, `Pribadi`, `Lainnya`) dan `urgensi` (`Rendah`, `Sedang`, `Tinggi`).
   - `AsistenGemini` melakukan satu panggilan ke endpoint `gemini-2.5-flash:generateContent` dengan `responseMimeType = "application/json"` dan `responseSchema` eksplisit, lalu mem-parse serta memvalidasi keluaran JSON langsung ke `SaranTugas` melalui `parseSaranTugasJson()`.
   - Versi fake `AsistenTugasPalsu` disediakan untuk pengujian terisolasi di `commonTest`.
3. **Saran AI yang bisa dikoreksi & tidak tersimpan otomatis (`FormTambahTugas.kt`, `TugasViewModel.kt`, `App.kt`)**:
   - Hasil analisis tampil pada kartu berlabel **Saran AI** dengan tombol **Gunakan Saran** dan **Abaikan**, dan tidak otomatis menyimpan tugas.
   - Pengguna dapat mengoreksi pilihan **Kategori Tugas** dan **Tingkat Urgensi** melalui `FilterChip` sebelum menekan tombol **Simpan Tugas**.
4. **Keamanan kunci API (`local.properties`)**:
   - Kunci `GEMINI_API_KEY` dibaca dari `local.properties` ke `BuildConfig.GEMINI_API_KEY` pada `androidApp/build.gradle.kts` (serta dimuat dari `local.properties` / variabel lingkungan pada `desktopApp/main.kt`).
   - File `local.properties` masuk daftar `.gitignore` dan tidak tersimpan dalam riwayat commit Git.
   - Contoh konfigurasi di `local.properties`:
     ```properties
     GEMINI_API_KEY=masukkan_api_key_gemini_anda
     ```

### Tabel 10 Kasus Uji & Akurasi

Diperbarui setiap prompt berubah (terverifikasi otomatis lewat `AsistenTugasTest` pada `./gradlew :shared:jvmTest`):

| No | Judul Tugas | Mata Kuliah | Tenggat | Target Kategori | Target Urgensi | Hasil | Status |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| 1 | Laporan Praktikum UAS | Pengembangan Aplikasi Mobile | 2026-12-02 | Akademik | Tinggi | Akademik / Tinggi | Cocok |
| 2 | Makalah Bab 2 | Rekayasa Perangkat Lunak | 2026-12-10 | Akademik | Sedang | Akademik / Sedang | Cocok |
| 3 | Ringkasan Bacaan Opsional | Sistem Operasi | 2026-12-20 | Akademik | Rendah | Akademik / Rendah | Cocok |
| 4 | Pengisian KRS Semester Genap | Administrasi Akademik | Besok | Administrasi | Tinggi | Administrasi / Tinggi | Cocok |
| 5 | Pengajuan Surat Keterangan Aktif | Administrasi Prodi | 2026-12-14 | Administrasi | Sedang | Administrasi / Sedang | Cocok |
| 6 | Rapat Evaluasi Panitia | Organisasi Himpunan | 2026-12-09 | Organisasi | Sedang | Organisasi / Sedang | Cocok |
| 7 | Presentasi Final UKM | Organisasi Mahasiswa | Hari ini | Organisasi | Tinggi | Organisasi / Tinggi | Cocok |
| 8 | Jadwal Belajar Mandiri Kotlin | Pribadi | 2026-12-22 | Pribadi | Rendah | Pribadi / Rendah | Cocok |
| 9 | Perpanjangan Berkas Beasiswa | Administrasi Kemahasiswaan | 2026-12-12 | Administrasi | Sedang | Administrasi / Sedang | Cocok |
| 10 | Checklist Kebutuhan Umum | Lainnya | 2026-12-19 | Lainnya | Sedang | Lainnya / Sedang | Cocok |

**Ringkasan Akurasi**: `10 / 10` kasus cocok (**100%** valid sesuai skema `SkemaSaran`).

### Checklist Checkpoint Minggu 9

| Kriteria | Status | Implementasi |
| :--- | :---: | :--- |
| 1. Satu panggilan Gemini keluaran JSON sesuai skema | Selesai | `AsistenGemini.kt` mengirim `responseMimeType = "application/json"` + `responseSchema` dan mem-parse ke `SaranTugas` |
| 2. Hasil tampil sebagai saran yang bisa diubah / diabaikan | Selesai | Kartu berlabel **Saran AI** di `FormTambahTugas.kt` dengan tombol **Gunakan Saran**, **Abaikan**, dan chip koreksi kategori/urgensi (tidak simpan otomatis) |
| 3. Kunci di `local.properties`, tidak ada di riwayat commit | Selesai | `GEMINI_API_KEY` dibaca dari `local.properties` (diabaikan di `.gitignore`), riwayat commit bersih dari API key |

## Pertemuan 10. Testing, Dependency Injection, dan Debugging

### Yang dibuat minggu ini

1. **Fake Repository dan Fake AI**
   - Pembuatan interface `RepositoriTugas` sebagai kontrak sumber data tugas.
   - Pembuatan `RepositoriTugasPalsu` untuk menggantikan sumber data asli selama pengujian.
   - Penggunaan `AsistenTugasPalsu` agar pengujian fitur AI tidak membutuhkan koneksi API Gemini.

2. **Unit Testing**
   - Pengujian ViewModel untuk memeriksa validasi, penyimpanan tugas, perubahan state, dan penanganan proses asynchronous.
   - Pengujian sumber data palsu, sumber jaringan, API, fitur platform, dan fitur AI.
   - Pengujian jaringan menggunakan Ktor MockEngine agar tidak bergantung pada server eksternal.

3. **UI Testing**
   - `FormTugasUiTest`: menguji validasi form tambah tugas.
   - `DaftarTugasUiTest`: menguji tampilan daftar tugas.
   - `SaranAIUiTest`: menguji tampilan dan interaksi kartu saran AI.
   - Pengujian dilakukan menggunakan `runComposeUiTest`.

4. **Dependency Injection dengan Koin**
   - Pembuatan `dataModule` untuk menyediakan dependensi data.
   - Pembuatan `uiModule` untuk menyediakan `TugasViewModel`.
   - Penggunaan `koinViewModel` untuk memperoleh ViewModel melalui Koin.
   - Pembuatan modul uji yang menggantikan repository dan AI asli dengan implementasi fake.
   - Pengujian perakitan `TugasViewModel` melalui `KoinModuleTest`.

### Hasil Pengujian

Pengujian dilakukan menggunakan Gradle pada target JVM/Desktop.

Perintah menjalankan seluruh test:

```bash
./gradlew :shared:jvmTest
```

Perintah menjalankan ulang seluruh test:

```bash
./gradlew :shared:jvmTest --rerun-tasks
```

**Ringkasan hasil pengujian:**

| Jenis Pengujian | Jumlah | Status |
|---|---:|---|
| Unit Test | 23 | Berhasil |
| UI Test | 3 | Berhasil |
| Total | **26** | **Berhasil** |

| Indikator | Hasil |
|---|---:|
| Tests | 26 |
| Failures | 0 |
| Skipped | 0 |
| Success Rate | **100%** |

### Dokumentasi Hasil Pengujian

![Hasil Pengujian Pertemuan 10](docs/pertemuan10-test-results.png)

### Kesimpulan

Checkpoint Pertemuan 10 berhasil diselesaikan dengan menerapkan unit testing, UI testing, fake dependency, dan dependency injection menggunakan Koin. Seluruh 26 pengujian pada target JVM berhasil dijalankan tanpa kegagalan.