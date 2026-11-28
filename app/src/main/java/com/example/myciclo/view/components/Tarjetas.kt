package com.example.myciclo.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myciclo.ui.theme.RosaClaro
import com.example.myciclo.ui.theme.RosaMyCiclo
import com.example.myciclo.ui.theme.TextoPrincipal
import com.example.myciclo.ui.theme.TextoSecundario

@Composable
fun TarjetaMyCiclo(
    titulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RosaClaro),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icono, contentDescription = null, tint = RosaMyCiclo, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            contenido()
        }
    }
}

@Composable
fun LeyendaOrientativa(modifier: Modifier = Modifier) {
    Row(modifier = modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Outlined.Info,
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Orientativo, no reemplaza una evaluación profesional",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TextoSecundario
        )
    }
}
