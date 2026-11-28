package com.example.myciclo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myciclo.data.model.AppDatabase
import com.example.myciclo.repository.CicloRepositorio
import com.example.myciclo.repository.EvaRepositorio
import com.example.myciclo.repository.ConfiguracionRepositorio
import com.example.myciclo.ui.theme.MyCicloTheme
import com.example.myciclo.view.RegistroScreen
import com.example.myciclo.view.MainScreen
import com.example.myciclo.view.ImagenesScreen
import com.example.myciclo.viewmodel.CalendarioViewModel
import com.example.myciclo.viewmodel.ConfiguracionViewModel
import com.example.myciclo.viewmodel.EvaViewModel
import com.example.myciclo.viewmodel.HomeViewModel
import com.example.myciclo.viewmodel.MainViewModel
import com.example.myciclo.viewmodel.PerfilViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyCicloTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val context = LocalContext.current

                    val db = remember { AppDatabase.getDatabase(context) }
                    val cicloRepositorio = remember { CicloRepositorio(db.cicloDao()) }
                    val evaRepositorio = remember { EvaRepositorio(db.fotoEvaDao()) }
                    val configuracionRepositorio = remember { ConfiguracionRepositorio(db.configuracionDao()) }

                    val homeViewModel = remember { HomeViewModel(cicloRepositorio) }
                    val calendarioViewModel = remember { CalendarioViewModel(cicloRepositorio) }
                    val evaViewModel = remember { EvaViewModel(evaRepositorio, configuracionRepositorio, context) }
                    val configuracionViewModel = remember { ConfiguracionViewModel(configuracionRepositorio) }

                    val perfilViewModel: PerfilViewModel = viewModel()
                    val perfil by perfilViewModel.perfil.collectAsState()
                    val cargado by perfilViewModel.cargado.collectAsState()

                    if (!cargado) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFC04C8C)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    } else {
                        val startDestination = remember { if (perfil.onboardingCompletado) "inicio" else "registro" }

                        NavHost(navController = navController, startDestination = startDestination) {

                            composable("registro") {
                                RegistroScreen(
                                    viewModel = perfilViewModel,
                                    onRegistroExitoso = {
                                        navController.navigate("inicio") {
                                            popUpTo("registro") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("imagenes") {
                                ImagenesScreen(viewModel())
                            }

                            composable("inicio") {
                                val mainViewModel: MainViewModel = viewModel()

                                MainScreen(
                                    viewModel = mainViewModel,
                                    homeViewModel = homeViewModel,
                                    calendarioViewModel = calendarioViewModel,
                                    evaViewModel = evaViewModel,
                                    configuracionViewModel = configuracionViewModel,
                                    onCerrarSesion = {
                                        perfilViewModel.cerrarSesion()
                                        navController.navigate("registro") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    onIrAImagenes = { navController.navigate("imagenes") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}