package com.example.pokemontrainer_api.ui.screens.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pokemontrainer_api.R

@Composable
fun Pokebola(tamano: Dp = 80.dp, modifier: Modifier = Modifier) {
    val colorRojo = colorResource(id = R.color.Rojo)

    Canvas(modifier = modifier.size(tamano)) {
        val radio = size.minDimension / 2
        val grosor = radio * 0.12f

        // parte roja
        drawArc(
            color = colorRojo,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            size = Size(size.width, size.height)
        )
        // mitad blanca
        drawArc(
            color = Color.White,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            size = Size(size.width, size.height)
        )
        // borde negro
        drawCircle(color = Color.Black, radius = radio - grosor / 2, style = Stroke(width = grosor))
        // linea del centro
        drawLine(
            color = Color.Black,
            start = Offset(0f, center.y),
            end = Offset(size.width, center.y),
            strokeWidth = grosor
        )
        // boton del centro
        drawCircle(color = Color.Black, radius = radio * 0.30f)
        drawCircle(color = Color.White, radius = radio * 0.18f)
    }
}
@Preview(showBackground = true)
@Composable
fun PokebolaPreview() {
    Pokebola()
}
