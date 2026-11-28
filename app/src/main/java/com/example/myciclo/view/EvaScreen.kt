package com.example.myciclo.view

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.myciclo.data.model.FotoEva
import com.example.myciclo.data.model.PatronEva
import com.example.myciclo.ui.theme.*
import com.example.myciclo.utils.TomarFotoFrontal
import com.example.myciclo.utils.cargarMiniatura
import com.example.myciclo.utils.crearArchivoCaptura
import com.example.myciclo.utils.uriParaCamara
import com.example.myciclo.view.components.TarjetaMyCiclo
import com.example.myciclo.viewmodel.EvaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val FORMATO_FECHA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

@Composable
fun EvaScreen(viewModel: EvaViewModel, onIrAImagenes: () -> Unit) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var mostrarAviso by remember { mutableStateOf(false) }
    var accionPendiente by remember { mutableStateOf("camara") }

    var idFotoAmpliada by remember { mutableStateOf<Int?>(null) }
    val fotoAmpliada = uiState.fotos.firstOrNull { it.id == idFotoAmpliada }

    var rutaCaptura by rememberSaveable { mutableStateOf<String?>(null) }

    val camaraLauncher = rememberLauncherForActivityResult(TomarFotoFrontal()) { exito ->
        val archivo = rutaCaptura?.let { File(it) }
        if (exito && archivo != null && archivo.length() > 0) {
            viewModel.procesarCaptura(archivo)
        } else {
            archivo?.delete()
        }
        rutaCaptura = null
    }

    fun abrirCamara() {
        val archivo = crearArchivoCaptura(context)
        rutaCaptura = archivo.absolutePath
        try {
            camaraLauncher.launch(uriParaCamara(context, archivo))
        } catch (e: ActivityNotFoundException) {
            rutaCaptura = null
            viewModel.mostrarMensaje("No se encontró una app de cámara en el celular")
        }
    }

    val requestCameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            abrirCamara()
        } else {
            viewModel.mostrarMensaje("Necesitamos permiso de cámara para fotografiar el patrón")
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) viewModel.procesarGaleria(uri)
    }

    fun pedirCamara() {
        when (PackageManager.PERMISSION_GRANTED) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) -> abrirCamara()
            else -> requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    fun ejecutarAccion(accion: String) {
        if (accion == "camara") pedirCamara() else pickImageLauncher.launch("image/*")
    }

    fun intentarAccion(accion: String) {
        if (uiState.avisoVisto) {
            ejecutarAccion(accion)
        } else {
            accionPendiente = accion
            mostrarAviso = true
        }
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.mensajeMostrado()
        }
    }

    BackHandler(enabled = uiState.vistaPrevia != null) { viewModel.descartarFoto() }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    )
    {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "EVA",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Registro visual de tu patrón de saliva",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Crossfade(targetState = uiState.vistaPrevia, animationSpec = tween(durationMillis = 400), label = "vistaPrevia") { vistaPrevia ->
                if (vistaPrevia != null) {
                    TarjetaVistaPrevia(
                        imagen = vistaPrevia,
                        guardando = uiState.procesando,
                        patron = uiState.patronPendiente,
                        onSeleccionarPatron = viewModel::seleccionarPatronPendiente,
                        onRepetir = {
                            viewModel.descartarFoto()
                            pedirCamara()
                        },
                        onGuardar = { viewModel.guardarFoto() }
                    )
                } else {
                    TarjetaCaptura(
                        procesando = uiState.procesando,
                        onTomarFoto = { intentarAccion("camara") },
                        onElegirGaleria = { intentarAccion("galeria") }
                    )
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Button(
                onClick = onIrAImagenes,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = RosaMyCiclo),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Outlined.CloudDownload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver imágenes de referencia")
            }
        }

        if (uiState.fotos.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Tus registros (${uiState.fotos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }
            items(uiState.fotos, key = { it.id }) { foto ->
                MiniaturaFoto(foto = foto, onClick = { idFotoAmpliada = foto.id })
            }
        }
    }

    if (mostrarAviso) {
        AlertDialog(
            onDismissRequest = { mostrarAviso = false },
            icon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = RosaMyCiclo) },
            title = { Text("Esta foto se guarda solo en tu celular") },
            text = {
                Text(
                    "Tus fotos de EVA quedan en el almacenamiento privado de la app. " +
                        "Solo se suben a la nube si tú lo eliges, y no se analizan automáticamente."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarAviso = false
                    viewModel.marcarAvisoVisto()
                    ejecutarAccion(accionPendiente)
                }) { Text("Entendido", color = RosaMyCiclo) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAviso = false }) { Text("Cancelar", color = TextoSecundario) }
            },
            containerColor = Color.White
        )
    }

    fotoAmpliada?.let { foto ->
        DialogoFotoAmpliada(
            foto = foto,
            sincronizando = uiState.sincronizando,
            onSubirANube = { viewModel.subirANube(foto) },
            onQuitarDeNube = { viewModel.quitarDeNube(foto) },
            onSeleccionarPatron = { patron ->

                viewModel.actualizarPatron(foto, if (PatronEva.desdeTexto(foto.patron) == patron) null else patron)
            },
            onEliminar = {
                idFotoAmpliada = null
                viewModel.eliminarFoto(foto)
            },
            onCerrar = { idFotoAmpliada = null }
        )
    }
}

@Composable
private fun TarjetaCaptura(procesando: Boolean, onTomarFoto: () -> Unit, onElegirGaleria: () -> Unit) {
    TarjetaMyCiclo(titulo = "Fotografiar el patrón", icono = Icons.Outlined.Biotech) {
        Text(
            text = "Toma una foto de lo que ves en el microscopio de EVA. Podrás revisarla antes de guardarla.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoPrincipal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "¿No sabes cómo usarlo? En Perfil encontrarás un video tutorial.",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onTomarFoto,
            enabled = !procesando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RosaMyCiclo),
            shape = RoundedCornerShape(50)
        ) {
            if (procesando) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Abrir cámara frontal")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onElegirGaleria,
            enabled = !procesando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(50)
        ) {
            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = RosaMyCiclo)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Elegir de la galería", color = RosaMyCiclo)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Tus fotos se guardan solo en este celular", fontSize = 12.sp, color = TextoSecundario)
        }
    }
}

@Composable
private fun TarjetaVistaPrevia(
    imagen: ImageBitmap,
    guardando: Boolean,
    patron: PatronEva?,
    onSeleccionarPatron: (PatronEva) -> Unit,
    onRepetir: () -> Unit,
    onGuardar: () -> Unit
) {
    TarjetaMyCiclo(titulo = "Revisa tu foto", icono = Icons.Outlined.PhotoCamera) {
        Image(
            bitmap = imagen,
            contentDescription = "Vista previa de la foto tomada",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Se guardará con fecha de hoy, ${LocalDate.now().format(FORMATO_FECHA)}",
            fontSize = 12.sp,
            color = TextoSecundario
        )
        Spacer(modifier = Modifier.height(16.dp))
        SelectorPatron(seleccionado = patron, onSeleccionar = onSeleccionarPatron)
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onRepetir,
                enabled = !guardando,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, tint = RosaMyCiclo)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Repetir", color = RosaMyCiclo)
            }
            Button(
                onClick = onGuardar,
                enabled = !guardando,
                modifier = Modifier.weight(1f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RosaMyCiclo),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Outlined.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Guardar")
            }
        }
    }
}

@Composable
private fun MiniaturaFoto(foto: FotoEva, onClick: () -> Unit) {
    val miniatura by produceState<ImageBitmap?>(null, foto.ruta) {
        value = withContext(Dispatchers.IO) { cargarMiniatura(foto.ruta, 300)?.asImageBitmap() }
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(RosaClaro)
        ) {
            miniatura?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Foto EVA del ${LocalDate.parse(foto.fecha).format(FORMATO_FECHA)}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (foto.idNube != null) {
                Icon(
                    Icons.Outlined.CloudDone,
                    contentDescription = "En la nube",
                    tint = VerdeBaja,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .padding(3.dp)
                        .size(14.dp)
                )
            }
            PatronEva.desdeTexto(foto.patron)?.let { patron ->
                Text(
                    text = patron.etiqueta,
                    fontSize = 9.sp,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colorPatron(patron))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Text(
            text = LocalDate.parse(foto.fecha).format(FORMATO_FECHA),
            fontSize = 11.sp,
            color = TextoPrincipal,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DialogoFotoAmpliada(
    foto: FotoEva,
    sincronizando: Boolean,
    onSubirANube: () -> Unit,
    onQuitarDeNube: () -> Unit,
    onSeleccionarPatron: (PatronEva) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: () -> Unit
) {
    var confirmarEliminar by remember { mutableStateOf(false) }
    val imagen by produceState<ImageBitmap?>(null, foto.ruta) {
        value = withContext(Dispatchers.IO) { cargarMiniatura(foto.ruta, 1080)?.asImageBitmap() }
    }
    Dialog(onDismissRequest = onCerrar) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = LocalDate.parse(foto.fecha).format(FORMATO_FECHA),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoPrincipal
                )
                Spacer(modifier = Modifier.height(12.dp))
                imagen?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Foto EVA ampliada",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    )
                } ?: CircularProgressIndicator(color = RosaMyCiclo)
                Spacer(modifier = Modifier.height(16.dp))
                SelectorPatron(seleccionado = PatronEva.desdeTexto(foto.patron), onSeleccionar = onSeleccionarPatron)
                Spacer(modifier = Modifier.height(12.dp))
                BotonNube(
                    enNube = foto.idNube != null,
                    sincronizando = sincronizando,
                    onSubir = onSubirANube,
                    onQuitar = onQuitarDeNube
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { confirmarEliminar = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = null, tint = ColorEliminar)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Eliminar", color = ColorEliminar)
                    }
                    TextButton(onClick = onCerrar) { Text("Cerrar", color = RosaMyCiclo) }
                }
            }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("¿Eliminar esta foto?") },
            text = { Text("Se borrará del celular y no se puede recuperar.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminar = false
                    onEliminar()
                }) { Text("Eliminar", color = ColorEliminar) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar", color = TextoSecundario) }
            },
            containerColor = Color.White
        )
    }
}

/** @author Vicente Sandoval */
@Composable
private fun BotonNube(enNube: Boolean, sincronizando: Boolean, onSubir: () -> Unit, onQuitar: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (enNube) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = VerdeBaja, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Guardada en la nube", color = VerdeBaja, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        OutlinedButton(
            onClick = if (enNube) onQuitar else onSubir,
            enabled = !sincronizando,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (enNube) ColorEliminar else RosaMyCiclo),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sincronizando) {
                CircularProgressIndicator(color = RosaMyCiclo, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (enNube) "Eliminando…" else "Subiendo…")
            } else {
                Icon(if (enNube) Icons.Outlined.CloudOff else Icons.Outlined.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (enNube) "Quitar de la nube" else "Subir a la nube")
            }
        }
    }
}

@Composable
private fun SelectorPatron(seleccionado: PatronEva?, onSeleccionar: (PatronEva) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "¿Qué patrón ves? (opcional)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PatronEva.entries.forEach { patron ->
                val activo = patron == seleccionado
                val colorFondo by animateColorAsState(
                    targetValue = if (activo) colorPatron(patron) else Color(0xFFF1EBEE),
                    animationSpec = tween(durationMillis = 300),
                    label = "colorPatron"
                )
                Text(
                    text = patron.etiquetaCorta,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                    color = if (activo) Color.White else TextoPrincipal,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(colorFondo)
                        .clickable { onSeleccionar(patron) }
                        .padding(vertical = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = seleccionado?.descripcion ?: "Marca el patrón para llevar registro de tus días más fértiles.",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TextoSecundario
        )
    }
}

private val ColorEliminar = Color(0xFFC62828)

private fun colorPatron(patron: PatronEva): Color = when (patron) {
    PatronEva.SIN_PATRON -> VerdeBaja
    PatronEva.PARCIAL -> AmbarMedia
    PatronEva.HELECHO -> RosaFuerte
}
