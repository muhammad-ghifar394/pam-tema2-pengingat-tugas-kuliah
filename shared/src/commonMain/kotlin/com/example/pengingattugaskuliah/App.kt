package com.example.pengingattugaskuliah

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pengingattugaskuliah.di.dataModule
import com.example.pengingattugaskuliah.di.uiModule
import com.example.pengingattugaskuliah.db.DatabaseDriverFactory
import com.example.pengingattugaskuliah.platform.rememberAmbilFoto
import com.example.pengingattugaskuliah.platform.rememberPengingatNotifikasi
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun App(
    apiKey: String = "",
    driverFactory: DatabaseDriverFactory? = null
) {
    KoinApplication(
        application = {
            modules(dataModule, uiModule)
        }
    ) {
        MaterialTheme {

            // Mengambil ViewModel melalui Koin
            val tugasViewModel: TugasViewModel = koinViewModel {
                parametersOf(apiKey, driverFactory)
            }

            val pengambilFoto = rememberAmbilFoto()
            val pengingatNotifikasi = rememberPengingatNotifikasi()
            val state by tugasViewModel.uiState.collectAsState()
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route

            val tampilkanBottomBar = currentRoute in setOf(
                RuteDaftarTugas::class.qualifiedName,
                RuteStatistikTugas::class.qualifiedName,
                RuteTentangKelompok::class.qualifiedName
            )

            val tampilkanFab =
                currentRoute == RuteDaftarTugas::class.qualifiedName

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFF8F9FA)
            ) {
                Scaffold(
                    containerColor = Color(0xFFF8F9FA),
                    floatingActionButton = {
                        if (tampilkanFab) {
                            TombolTambahTugas(
                                onClick = {
                                    tugasViewModel.bukaForm()
                                    navController.navigate(RuteFormTugas)
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (tampilkanBottomBar) {
                            NavigationBar(containerColor = Color.White) {
                                menuBawahTugas.forEach { item ->
                                    NavigationBarItem(
                                        selected = currentRoute == item.routeId,
                                        onClick = {
                                            navController.navigate(item.rute) {
                                                popUpTo(RuteDaftarTugas) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {},
                                        label = {
                                            Text(item.label)
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedTextColor = Color(0xFF0A66C2),
                                            indicatorColor = Color(0xFFE7F0FA)
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = RuteDaftarTugas,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable<RuteDaftarTugas> {
                            LayarDaftarTugas(
                                keadaan = state.keadaan,
                                onCobaLagi = tugasViewModel::muatDaftar,
                                onBukaDetail = { id ->
                                    navController.navigate(
                                        RuteDetailTugas(tugasId = id)
                                    )
                                },
                                pesanSinkronisasi = state.pesanSinkronisasi,
                                sedangMenyegarkan = state.sedangMenyegarkan
                            )
                        }

                        composable<RuteFormTugas> {
                            LaunchedEffect(state.pesanKirim) {
                                if (state.pesanKirim == "Tugas terkirim") {
                                    tugasViewModel.resetPesanKirim()
                                    navController.popBackStack()
                                }
                            }

                            LayarFormTugas(
                                uiState = state,
                                onJudulBerubah = tugasViewModel::ubahJudul,
                                onMataKuliahBerubah = tugasViewModel::ubahMataKuliah,
                                onTenggatBerubah = tugasViewModel::ubahTenggat,
                                onAmbilFoto = {
                                    tugasViewModel.mintaLampiranFoto(pengambilFoto)
                                },
                                onHapusLampiran = tugasViewModel::hapusLampiranFoto,
                                onMintaSaran = tugasViewModel::mintaSaranAI,
                                onGunakanSaran = tugasViewModel::gunakanSaranAI,
                                onAbaikanSaran = tugasViewModel::abaikanSaranAI,
                                onUbahKategori = tugasViewModel::ubahKategori,
                                onUbahUrgensi = tugasViewModel::ubahUrgensi,
                                onSimpanDanKembali = tugasViewModel::simpanTugas,
                                onBatal = {
                                    tugasViewModel.tutupForm()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable<RuteDetailTugas> { entry ->
                            val ruteDetail = entry.toRoute<RuteDetailTugas>()
                            val tugasDipilih = state.daftarTugas.find {
                                it.id == ruteDetail.tugasId
                            }

                            LayarDetailTugas(
                                tugas = tugasDipilih,
                                pesanNotifikasi = state.pesanNotifikasi,
                                izinNotifikasiDitolak = state.izinNotifikasiDitolak,
                                onKirimPengingat = { tugas ->
                                    tugasViewModel.kirimPengingatTugas(
                                        tugas,
                                        pengingatNotifikasi
                                    )
                                },
                                onKembali = {
                                    tugasViewModel.resetPesanNotifikasi()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable<RuteStatistikTugas> {
                            LayarStatistikTugas(
                                daftarTugas = state.daftarTugas
                            )
                        }

                        composable<RuteTentangKelompok> {
                            LayarTentangKelompok()
                        }
                    }
                }
            }
        }
    }
}