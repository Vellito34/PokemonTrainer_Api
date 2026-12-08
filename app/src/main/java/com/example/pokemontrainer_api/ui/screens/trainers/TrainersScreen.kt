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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pokemontrainer_api.ui.components.Pokebola

// Lista de entrenadores
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersScreen(
    onTrainerClick: (Int) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Entrenadores") }) }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TarjetaEntrenador("AK", "Ash Ketchum", "Kanto · 6 Pokémon", esTu = true, onClick = {onTrainerClick(1)})
            TarjetaEntrenador("MI", "Misty", "Kanto · 4 Pokémon", onClick = {onTrainerClick(2)})
            TarjetaEntrenador("BR", "Brock", "Kanto · 5 Pokémon", onClick = {onTrainerClick(3)})
            TarjetaEntrenador("MA", "May", "Hoenn · 3 Pokémon", onClick = {onTrainerClick(4)})
        }
    }
}

// Tarjeta de un entrenador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaEntrenador(iniciales: String, nombre: String, detalle: String, esTu: Boolean = false, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick,modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(iniciales, 44.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(nombre, style = MaterialTheme.typography.titleMedium)
                    if (esTu) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                "Tú",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(detalle, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                // mini pokebolas
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pokebola(tamano = 32.dp)
                    Pokebola(tamano = 32.dp)
                    Pokebola(tamano = 32.dp)
                    Text("+N", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrainersScreenPreview() {
    TrainersScreen(onTrainerClick = {})
}