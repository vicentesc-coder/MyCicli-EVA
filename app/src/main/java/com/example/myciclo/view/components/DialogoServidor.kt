package com.example.myciclo.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myciclo.data.remote.MicroservicioInstance
import com.example.myciclo.ui.theme.RosaFuerte
import com.example.myciclo.ui.theme.VerdeBaja
import kotlinx.coroutines.launch

/** @author Vicente Sandoval */
@Composable
fun DialogoServidor(onCerrar: () -> Unit) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    var texto by remember {
        mutableStateOf(
            MicroservicioInstance.direccionGuardada(context)
                ?.removePrefix("http://")
                ?.removeSuffix("/")
                ?: ""
        )
    }
    var resultado by remember { mutableStateOf<String?>(null) }
    var conectado by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Servidor de imágenes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "IP pública de la EC2 donde corre el microservicio. Si no escribes puerto se usa el ${MicroservicioInstance.PUERTO}.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = texto,
                    onValueChange = {
                        texto = it
                        resultado = null
                    },
                    label = { Text("IP del servidor") },
                    placeholder = { Text("54.210.10.5") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    enabled = texto.isNotBlank(),
                    onClick = {
                        resultado = "Probando conexión…"
                        conectado = false
                        alcance.launch {
                            try {
                                val url = MicroservicioInstance.normalizarDireccion(texto)
                                MicroservicioInstance.api(url).listar().close()
                                resultado = "Conexión correcta con $url"
                                conectado = true
                            } catch (e: Exception) {
                                resultado = "No se pudo conectar: ${e.localizedMessage ?: e.javaClass.simpleName}"
                            }
                        }
                    }
                ) {
                    Text("Probar conexión")
                }
                resultado?.let {
                    Text(
                        it,
                        color = if (conectado) VerdeBaja else RosaFuerte,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = texto.isNotBlank(),
                onClick = {
                    MicroservicioInstance.guardarDireccion(context, texto)
                    onCerrar()
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}
