package com.example.myciclo.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.example.myciclo.data.model.EstadoCiclo
import com.example.myciclo.data.model.ProbabilidadEmbarazo
import com.example.myciclo.ui.theme.*
import com.example.myciclo.view.components.LeyendaOrientativa
import com.example.myciclo.view.components.TarjetaMyCiclo
import com.example.myciclo.viewmodel.HomeUiState
import com.example.myciclo.viewmodel.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel, onIrACalendario: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Hola",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Este es tu resumen de hoy",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        when (val estado = uiState) {
            HomeUiState.Cargando -> Box(
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
            HomeUiState.SinCiclo -> EstadoVacioCiclo(onIrACalendario)
            is HomeUiState.ConCiclo -> {
                TarjetaRecomendacion(estado.estado, estado.recomendacion)
                TarjetaProbabilidad(estado.estado.probabilidad)
                TarjetaDiaCiclo(estado.estado)
            }
        }
    }
}

@Composable
private fun TarjetaRecomendacion(estado: EstadoCiclo, recomendacion: String) {
    TarjetaMyCiclo(titulo = "Recomendación del día", icono = Icons.Outlined.Lightbulb) {
        Surface(shape = RoundedCornerShape(50), color = RosaClaro) {
            Text(
                text = estado.fase.nombre,
                color = RosaFuerte,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = recomendacion,
            style = MaterialTheme.typography.bodyLarge,
            color = TextoPrincipal
        )
    }
}

@Composable
private fun TarjetaProbabilidad(probabilidad: ProbabilidadEmbarazo) {
    TarjetaMyCiclo(titulo = "Probabilidad de embarazo", icono = Icons.Outlined.FavoriteBorder) {
        Text(
            text = probabilidad.etiqueta,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colorProbabilidad(probabilidad)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProbabilidadEmbarazo.entries.forEach { nivel ->
                val activo = nivel == probabilidad
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (activo) colorProbabilidad(nivel) else Color(0xFFEDE6EA))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = nivel.etiqueta,
                        fontSize = 12.sp,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                        color = if (activo) TextoPrincipal else TextoSecundario
                    )
                }
            }
        }
        LeyendaOrientativa()
    }
}

@Composable
private fun TarjetaDiaCiclo(estado: EstadoCiclo) {
    TarjetaMyCiclo(titulo = "Tu ciclo", icono = Icons.Outlined.WaterDrop) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Día", fontSize = 20.sp, color = TextoSecundario)
            Text(
                text = "${estado.diaCiclo}",
                fontSize = 88.sp,
                lineHeight = 88.sp,
                fontWeight = FontWeight.Bold,
                color = RosaMyCiclo
            )
            Text(text = "de tu ciclo", fontSize = 20.sp, color = TextoPrincipal)
            Spacer(modifier = Modifier.height(16.dp))
            var iniciado by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { iniciado = true }
            val progreso by animateFloatAsState(
                targetValue = if (iniciado) estado.diaCiclo.toFloat() / estado.duracionCiclo else 0f,
                animationSpec = tween(durationMillis = 800),
                label = "progresoCiclo"
            )
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = RosaMyCiclo,
                trackColor = RosaClaro,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ciclo estimado de ${estado.duracionCiclo} días",
                fontSize = 12.sp,
                color = TextoSecundario
            )
        }
        LeyendaOrientativa()
    }
}

@Composable
private fun EstadoVacioCiclo(onIrACalendario: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(RosaClaro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = RosaMyCiclo,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Aún no registras tu ciclo",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Registra el inicio de tu último periodo en Calendario para ver tu recomendación, " +
                    "tu probabilidad de embarazo y el día de tu ciclo.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onIrACalendario,
                colors = ButtonDefaults.buttonColors(containerColor = RosaMyCiclo),
                shape = RoundedCornerShape(50)
            ) {
                Text("Ir a Calendario")
            }
        }
    }
}



private fun colorProbabilidad(nivel: ProbabilidadEmbarazo): Color = when (nivel) {
    ProbabilidadEmbarazo.BAJA -> VerdeBaja
    ProbabilidadEmbarazo.MEDIA -> AmbarMedia
    ProbabilidadEmbarazo.ALTA -> RosaFuerte
}
