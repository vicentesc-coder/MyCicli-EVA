package com.example.myciclo.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myciclo.ui.theme.TextoPrincipal
import com.example.myciclo.viewmodel.PerfilViewModel
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myciclo.R

@Composable
fun PerfilScreen(viewModel: PerfilViewModel) {
    val scrollState = rememberScrollState()

    val perfil by viewModel.perfil.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                val nombreUsuario = if (perfil.nombre.isNotBlank()) perfil.nombre else "Usuaria"

                Text(
                    text = "¡Bienvenida, $nombreUsuario!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC04C8C)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Estamos felices de acompañarte en el registro y control de tu bienestar. Aquí podrás consultar videos y resolver algunas pequeñas dudas.",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Video Tutorial",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC04C8C)
                )
                Spacer(modifier = Modifier.height(12.dp))

                val context = LocalContext.current

                val exoPlayer = remember {
                    ExoPlayer.Builder(context).build().apply {

                        val mediaItem = MediaItem.fromUri("android.resource://${context.packageName}/${R.raw.tutorial}")
                        setMediaItem(mediaItem)
                        prepare()
                    }
                }

                DisposableEffect(context) {
                    onDispose {
                        exoPlayer.release()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.HelpOutline,
                        contentDescription = null,
                        tint = Color(0xFFC04C8C)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Preguntas Frecuentes (FAQ)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC04C8C)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                FaqItem(
                    pregunta = "¿Cómo registro un nuevo ciclo?",
                    respuesta = "Puedes ir a la pestaña de Calendario y seleccionar la fecha de inicio para guardar tu registro de manera automática."
                )

                Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray)

                FaqItem(
                    pregunta = "¿Para qué sirve EVA?",
                    respuesta = "EVA te permite realizar evaluaciones fotográficas y hacer un seguimiento detallado de tus patrones de bienestar."
                )

                Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray)

                FaqItem(
                    pregunta = "¿Mis datos están seguros?",
                    respuesta = "Sí, toda la información que registras se almacena de forma local y segura en la base de datos interna de tu dispositivo."
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun FaqItem(pregunta: String, respuesta: String) {
    var expandido by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pregunta,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { expandido = !expandido }) {
                Icon(
                    imageVector = if (expandido) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expandir",
                    tint = Color(0xFFC04C8C)
                )
            }
        }

        if (expandido) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = respuesta,
                fontSize = 13.sp,
                color = Color.DarkGray,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }
    }
}