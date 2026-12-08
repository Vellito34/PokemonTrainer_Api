package com.example.pokemontrainer_api.ui.screens.trainers

import com.example.pokemontrainer_api.ui.components.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pokemontrainer_api.ui.components.Pokebola

// Perfil publico de un entrenador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailScreen(
    id: Int = 0,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ash Ketchum") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Encabezado
            Avatar("AK", 88.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Ash Ketchum", style = MaterialTheme.typography.headlineSmall)
            AssistChip(
                onClick = {},
                label = { Text("Kanto") },
                leadingIcon = { Icon(Icons.Filled.Place, contentDescription = null) }
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Estadisticas
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("6", style = MaterialTheme.typography.titleLarge)
                        Text("Pokémon", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("12/2026", style = MaterialTheme.typography.titleLarge)
                        Text("Entrenador desde", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(onClick = onEditProfile) {
                Text("Editar perfil")
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Equipo (2 columnas)
            Text(
                "Equipo",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniPokemon("Pikachu", "Nv. 25", Modifier.weight(1f))
                MiniPokemon("Charmander", "Nv. 12", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniPokemon("Bulbasaur", "Nv. 5", Modifier.weight(1f))
                MiniPokemon("Squirtle", "Nv. 9", Modifier.weight(1f))
            }
        }
    }
}

// Tarjetita de un pokemon para la cuadricula
@Composable
fun MiniPokemon(nombre: String, nivel: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Pokebola(tamano = 72.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(nombre, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Insignia(nivel)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrainerDetailScreenPreview() {
    TrainerDetailScreen(onBack = {}, onEditProfile = {}, onPokemonClick = {})
}