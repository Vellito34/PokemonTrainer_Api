package com.example.pokemontrainer_api.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokemontrainer_api.data.remote.PokemonDto

// Tarjeta de un Pokemon para la lista de Mi equipo
@Composable
fun PokemonCard(pokemon: PokemonDto, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Imagen: si no hay sprite se muestra la pokebola
            if (pokemon.spriteUrl != null) {
                AsyncImage(
                    model = pokemon.spriteUrl,
                    contentDescription = pokemon.nombre,
                    modifier = Modifier.size(72.dp)
                )
            } else {
                Pokebola(tamano = 72.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(pokemon.nombre, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    pokemon.tipos.forEach { tipo ->
                        TipoChip(nombreDeTipo(tipo), colorDeTipo(tipo))
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Insignia("Nv. " + pokemon.nivel)
                LinearProgressIndicator(
                    progress = { pokemon.nivel / 100f },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }
        }
    }
}

// Color de cada tipo (tabla 8.2 de la practica)
fun colorDeTipo(tipo: String): Color = when (tipo) {
    "fire" -> Color(0xFFF08030)
    "water" -> Color(0xFF6890F0)
    "grass" -> Color(0xFF78C850)
    "electric" -> Color(0xFFF8D030)
    "poison" -> Color(0xFFA040A0)
    "normal" -> Color(0xFFA8A878)
    "psychic" -> Color(0xFFF85888)
    "ice" -> Color(0xFF98D8D8)
    "fighting" -> Color(0xFFC03028)
    "ground" -> Color(0xFFE0C068)
    "flying" -> Color(0xFFA890F0)
    "bug" -> Color(0xFFA8B820)
    "rock" -> Color(0xFFB8A038)
    "ghost" -> Color(0xFF705898)
    "dragon" -> Color(0xFF7038F8)
    "dark" -> Color(0xFF705848)
    "steel" -> Color(0xFFB8B8D0)
    "fairy" -> Color(0xFFEE99AC)
    else -> Color(0xFF9E9E9E)
}

// Nombre en español de cada tipo
fun nombreDeTipo(tipo: String): String = when (tipo) {
    "fire" -> "Fuego"
    "water" -> "Agua"
    "grass" -> "Planta"
    "electric" -> "Eléctrico"
    "poison" -> "Veneno"
    "normal" -> "Normal"
    "psychic" -> "Psíquico"
    "ice" -> "Hielo"
    "fighting" -> "Lucha"
    "ground" -> "Tierra"
    "flying" -> "Volador"
    "bug" -> "Bicho"
    "rock" -> "Roca"
    "ghost" -> "Fantasma"
    "dragon" -> "Dragón"
    "dark" -> "Siniestro"
    "steel" -> "Acero"
    "fairy" -> "Hada"
    else -> tipo
}
