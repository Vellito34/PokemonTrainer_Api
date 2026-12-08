package com.example.pokemontrainer_api.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pokemontrainer_api.R

// Circulo con las iniciales del entrenador
@Composable
fun Avatar(
    iniciales: String,
    tamano: Dp = 44.dp,
    color: Color = colorResource(R.color.Rojo_Fuerte)
) {
    Surface(shape = CircleShape, color = color, modifier = Modifier.size(tamano)) {
        Box(contentAlignment = Alignment.Center) {
            Text(iniciales, color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
    }
}

// Pastillita amarilla para el nivel
@Composable
fun Insignia(texto: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = colorResource(R.color.Crema)
    ) {
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// Chip con el color del tipo
@Composable
fun TipoChip(texto: String, color: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = color) {
        Text(
            texto,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// "Ash Ketchum" -> "AK"
fun iniciales(nombre: String): String =
    nombre.split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }

// "2026-11-24T18:00:00+00:00" -> "24/11/2026"
fun formatearFecha(fecha: String?): String {
    if (fecha == null || fecha.length < 10) return "—"
    val partes = fecha.take(10).split("-")
    return partes[2] + "/" + partes[1] + "/" + partes[0]
}

// "2026-11-24T18:00:00+00:00" -> "11/2026"
fun formatearMes(fecha: String?): String {
    if (fecha == null || fecha.length < 7) return "—"
    val partes = fecha.take(10).split("-")
    return partes[1] + "/" + partes[0]
}
