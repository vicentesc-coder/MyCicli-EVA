package com.example.myciclo.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myciclo.viewmodel.CalendarioViewModel
import com.example.myciclo.viewmodel.ConfiguracionViewModel
import com.example.myciclo.viewmodel.EvaViewModel
import com.example.myciclo.viewmodel.HomeViewModel
import com.example.myciclo.viewmodel.MainViewModel
import com.example.myciclo.viewmodel.PerfilViewModel

private const val INDICE_CALENDARIO = 1

data class BottomNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    homeViewModel: HomeViewModel,
    calendarioViewModel: CalendarioViewModel,
    evaViewModel: EvaViewModel,
    configuracionViewModel: ConfiguracionViewModel,
    onCerrarSesion: () -> Unit,
    onIrAImagenes: () -> Unit
) {
    val itemSeleccionado by viewModel.itemSeleccionado.collectAsState()
    val mostrarAjustes by viewModel.mostrarAjustes.collectAsState()

    val colorFondoApp = Color(0xFFC04C8C)

    val items = listOf(
        BottomNavItem("Inicio", Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem("Calendario", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
        BottomNavItem("EVA", Icons.Filled.Biotech, Icons.Outlined.Biotech),
        BottomNavItem("Perfil", Icons.Filled.Person, Icons.Outlined.Person)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorFondoApp,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { viewModel.abrirAjustes() }) {
                    Icon(
                        imageVector = if (mostrarAjustes) Icons.Filled.Settings else Icons.Outlined.Settings,
                        contentDescription = "Ajustes",
                        tint = Color.White
                    )
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(30.dp))
            ) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = !mostrarAjustes && itemSeleccionado == index,
                            onClick = { viewModel.seleccionarItem(index) },
                            icon = {
                                Icon(
                                    imageVector = if (!mostrarAjustes && itemSeleccionado == index) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colorFondoApp,
                                selectedTextColor = colorFondoApp,
                                indicatorColor = Color(0xFFF3D5E6),
                                unselectedIconColor = Color.DarkGray,
                                unselectedTextColor = Color.DarkGray
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            val pantalla = if (mostrarAjustes) "Configuración" else items[itemSeleccionado].title

            Crossfade(targetState = pantalla, animationSpec = tween(durationMillis = 300), label = "pantallas") { actual ->
                when (actual) {
                    "Configuración" -> {
                        BackHandler { viewModel.cerrarAjustes() }
                        ConfiguracionScreen(viewModel = configuracionViewModel, onCerrarSesion = onCerrarSesion)
                    }
                    "Inicio" -> HomeScreen(
                        viewModel = homeViewModel,
                        onIrACalendario = { viewModel.seleccionarItem(INDICE_CALENDARIO) })
                    "Calendario" -> CalendarioScreen(viewModel = calendarioViewModel)
                    "EVA" -> EvaScreen(viewModel = evaViewModel, onIrAImagenes = onIrAImagenes)
                    "Perfil" -> {
                        val perfilViewModel: PerfilViewModel = viewModel()
                        PerfilScreen(viewModel = perfilViewModel)
                    }
                    else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Pantalla: $actual",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
            }
        }
    }
}
