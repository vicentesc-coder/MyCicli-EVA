package com.example.myciclo.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myciclo.data.model.CalculadoraCiclo
import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.EstadoCiclo
import com.example.myciclo.data.model.FaseCiclo
import com.example.myciclo.ui.theme.GrisSinDatos
import com.example.myciclo.ui.theme.MagentaFertil
import com.example.myciclo.ui.theme.RojoMenstrual
import com.example.myciclo.ui.theme.RosaFolicular
import com.example.myciclo.ui.theme.RosaLutea
import com.example.myciclo.ui.theme.RosaMyCiclo
import com.example.myciclo.ui.theme.TextoPrincipal
import com.example.myciclo.ui.theme.TextoSecundario
import com.example.myciclo.ui.theme.VinoOvulacion
import com.example.myciclo.viewmodel.CalendarioViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as EstiloFecha
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val ESPANOL = Locale.forLanguageTag("es-ES")
private val FORMATO_DIA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ESPANOL)

/** @author Vicente Sandoval */
@Composable
fun CalendarioScreen(viewModel: CalendarioViewModel) {
    val ciclos by viewModel.ciclos.collectAsState()
    val ultimoCiclo = ciclos.firstOrNull()

    val hoy = LocalDate.now()
    var mesActual by remember { mutableStateOf(YearMonth.now()) }
    var fechaElegida by remember { mutableStateOf(hoy) }
    var mostrarDialogo by remember { mutableStateOf(false) }

    val estados = (1..mesActual.lengthOfMonth()).map { dia ->
        if (ciclos.isEmpty()) null else viewModel.estadoParaFecha(mesActual.atDay(dia))
    }

    fun cambiarMes(nuevoMes: YearMonth) {
        mesActual = nuevoMes
        fechaElegida = if (nuevoMes == YearMonth.from(hoy)) hoy else nuevoMes.atDay(1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Calendario",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Toca un día para ver su fase",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { cambiarMes(mesActual.minusMonths(1)) }) {
                        Text("<", fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    }
                    Text(
                        text = "${mesActual.month.getDisplayName(EstiloFecha.FULL, ESPANOL).replaceFirstChar { it.uppercase() }} ${mesActual.year}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    IconButton(onClick = { cambiarMes(mesActual.plusMonths(1)) }) {
                        Text(">", fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    RuedaMes(
                        estados = estados,
                        diaHoy = if (YearMonth.from(hoy) == mesActual) hoy.dayOfMonth else null,
                        diaElegido = if (YearMonth.from(fechaElegida) == mesActual) fechaElegida.dayOfMonth else null,
                        onElegirDia = { dia -> fechaElegida = mesActual.atDay(dia) }
                    )
                    CentroRueda(
                        estado = viewModel.estadoParaFecha(fechaElegida).takeIf { ciclos.isNotEmpty() },
                        fecha = fechaElegida,
                        esHoy = fechaElegida == hoy
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LeyendaCalendario()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { mostrarDialogo = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = RosaMyCiclo),
            shape = RoundedCornerShape(50)
        ) {
            Icon(Icons.Outlined.EditCalendar, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Marcar inicio de período el ${fechaElegida.dayOfMonth}")
        }
    }

    if (mostrarDialogo) {
        DialogoInicioPeriodo(
            fecha = fechaElegida,
            cicloSugerido = ultimoCiclo,
            onDismiss = { mostrarDialogo = false },
            onGuardar = { duracionCiclo, duracionPeriodo ->
                viewModel.registrarInicioPeriodo(fechaElegida, duracionCiclo, duracionPeriodo)
                mostrarDialogo = false
            }
        )
    }
}

/** @author Vicente Sandoval */
@Composable
private fun RuedaMes(
    estados: List<EstadoCiclo?>,
    diaHoy: Int?,
    diaElegido: Int?,
    onElegirDia: (Int) -> Unit
) {
    val medidorTexto = rememberTextMeasurer()
    val totalDias = estados.size
    val paso = 360f / totalDias

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(totalDias) {
                detectTapGestures { toque ->
                    val angulo = Math.toDegrees(
                        atan2(toque.y - size.height / 2f, toque.x - size.width / 2f).toDouble()
                    ) + 90.0
                    val anguloPositivo = (angulo + 360.0) % 360.0
                    onElegirDia((anguloPositivo / paso).toInt() + 1)
                }
            }
    ) {
        val grosorMes = size.minDimension * 0.11f
        val grosorCiclo = size.minDimension * 0.07f
        val radioMes = size.minDimension / 2f - grosorMes * 0.7f
        val radioCiclo = radioMes - grosorMes / 2f - grosorCiclo / 2f - size.minDimension * 0.012f

        estados.forEachIndexed { indice, estado ->
            val dia = indice + 1
            val inicio = -90f + indice * paso
            val color = colorFase(estado)
            val elegido = dia == diaElegido

            dibujarSegmento(radioMes, inicio, paso, if (elegido) grosorMes * 1.3f else grosorMes, color)
            dibujarSegmento(radioCiclo, inicio, paso, grosorCiclo, color.copy(alpha = 0.3f))

            val posicionMes = puntoEnCirculo(radioMes, inicio + paso / 2f)
            if (dia == diaHoy) {
                drawCircle(color = Color.White, radius = grosorMes * 0.42f, center = posicionMes)
            }
            dibujarNumero(
                medidorTexto,
                dia.toString(),
                posicionMes,
                if (dia == diaHoy) TextoPrincipal else colorTexto(estado),
                12.sp,
                elegido || dia == diaHoy
            )

            if (estado != null) {
                dibujarNumero(
                    medidorTexto,
                    estado.diaCiclo.toString(),
                    puntoEnCirculo(radioCiclo, inicio + paso / 2f),
                    TextoSecundario,
                    8.sp,
                    false
                )
            }
        }
    }
}

private fun DrawScope.dibujarSegmento(radio: Float, inicio: Float, paso: Float, grosor: Float, color: Color) {
    drawArc(
        color = color,
        startAngle = inicio + 0.7f,
        sweepAngle = paso - 1.4f,
        useCenter = false,
        topLeft = Offset(center.x - radio, center.y - radio),
        size = Size(radio * 2f, radio * 2f),
        style = Stroke(width = grosor)
    )
}

private fun DrawScope.puntoEnCirculo(radio: Float, anguloGrados: Float): Offset {
    val angulo = Math.toRadians(anguloGrados.toDouble())
    return Offset(center.x + radio * cos(angulo).toFloat(), center.y + radio * sin(angulo).toFloat())
}

private fun DrawScope.dibujarNumero(
    medidor: TextMeasurer,
    texto: String,
    posicion: Offset,
    color: Color,
    tamano: TextUnit,
    negrita: Boolean
) {
    val resultado = medidor.measure(
        text = texto,
        style = TextStyle(color = color, fontSize = tamano, fontWeight = if (negrita) FontWeight.Bold else FontWeight.Medium)
    )
    drawText(
        textLayoutResult = resultado,
        topLeft = Offset(posicion.x - resultado.size.width / 2f, posicion.y - resultado.size.height / 2f)
    )
}

/** @author Vicente Sandoval */
@Composable
private fun CentroRueda(estado: EstadoCiclo?, fecha: LocalDate, esHoy: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(0.48f)
    ) {
        Text(
            text = if (esHoy) "HOY" else fecha.format(FORMATO_DIA),
            style = MaterialTheme.typography.labelMedium,
            color = RosaMyCiclo,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (estado == null) {
            Text("Sin registro", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextoPrincipal)
            Text(
                "Marca el inicio de tu período",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = "Día ${estado.diaCiclo}",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )
            Text(
                text = if (esDiaOvulacion(estado)) "Ovulación estimada" else estado.fase.nombre,
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Prob. embarazo: ${estado.probabilidad.etiqueta}",
                style = MaterialTheme.typography.labelSmall,
                color = TextoSecundario
            )
        }
    }
}

/** @author Vicente Sandoval */
@Composable
private fun LeyendaCalendario() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
        Row {
            LeyendaItem(color = RojoMenstrual, texto = "Menstrual", modifier = Modifier.weight(1f))
            LeyendaItem(color = RosaFolicular, texto = "Folicular", modifier = Modifier.weight(1f))
            LeyendaItem(color = MagentaFertil, texto = "Fértil", modifier = Modifier.weight(1f))
        }
        Row {
            LeyendaItem(color = VinoOvulacion, texto = "Ovulación", modifier = Modifier.weight(1f))
            LeyendaItem(color = RosaLutea, texto = "Lútea", modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
        }
        Text(
            text = "Anillo exterior: día del mes · anillo interior: día de tu ciclo",
            style = MaterialTheme.typography.labelSmall,
            color = TextoSecundario
        )
    }
}

/** @author Vicente Sandoval */
@Composable
private fun LeyendaItem(color: Color, texto: String, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = texto, color = TextoSecundario, style = MaterialTheme.typography.labelMedium)
    }
}

private fun esDiaOvulacion(estado: EstadoCiclo): Boolean =
    estado.diaCiclo == CalculadoraCiclo.diaOvulacion(estado.duracionCiclo)

private fun colorFase(estado: EstadoCiclo?): Color = when {
    estado == null -> GrisSinDatos
    esDiaOvulacion(estado) -> VinoOvulacion
    estado.fase == FaseCiclo.MENSTRUAL -> RojoMenstrual
    estado.fase == FaseCiclo.FOLICULAR -> RosaFolicular
    estado.fase == FaseCiclo.FERTIL -> MagentaFertil
    else -> RosaLutea
}

private fun colorTexto(estado: EstadoCiclo?): Color = when {
    estado == null -> TextoSecundario
    estado.fase == FaseCiclo.FOLICULAR && !esDiaOvulacion(estado) -> TextoPrincipal
    else -> Color.White
}

@Composable
private fun DialogoInicioPeriodo(
    fecha: LocalDate,
    cicloSugerido: Ciclo?,
    onDismiss: () -> Unit,
    onGuardar: (duracionCiclo: Int, duracionPeriodo: Int) -> Unit
) {
    var duracionCiclo by remember { mutableStateOf((cicloSugerido?.duracionCiclo ?: 28).toString()) }
    var duracionPeriodo by remember { mutableStateOf((cicloSugerido?.duracionPeriodo ?: 5).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Inicio de período: $fecha") },
        text = {
            Column {
                Text(
                    "Se registrará esta fecha como el inicio de tu período. Esto actualizará tu día de ciclo y tu probabilidad de embarazo en Inicio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = duracionCiclo,
                    onValueChange = { duracionCiclo = it.filter(Char::isDigit) },
                    label = { Text("Duración del ciclo (días)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = duracionPeriodo,
                    onValueChange = { duracionPeriodo = it.filter(Char::isDigit) },
                    label = { Text("Duración del período (días)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onGuardar(
                    duracionCiclo.toIntOrNull()?.coerceAtLeast(1) ?: 28,
                    duracionPeriodo.toIntOrNull()?.coerceAtLeast(1) ?: 5
                )
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
