package com.example.pokemontrainer_api.ui.screens.trainers

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pokemontrainer_api.data.remote.TrainerDto
import com.example.pokemontrainer_api.ui.UiState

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

// Pantalla principal: tiene el ViewModel
@Composable
fun TrainersScreen(
    onTrainerClick: (Int) -> Unit,
    viewModel: TrainerListViewModel = viewModel(factory = TrainerListViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val myId by viewModel.myTrainerId.collectAsStateWithLifecycle()

    TrainersContent(
        state = state,
        myId = myId,
        onTrainerClick = onTrainerClick,
        onRetry = viewModel::load
    )
}

// Solo diseño: lista de entrenadores
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersContent(
    state: UiState<List<TrainerDto>>,
    myId: Int?,
    onTrainerClick: (Int) -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Entrenadores") }) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(state.message, onRetry = onRetry)
                is UiState.Success -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { it.id }) { t ->
                        TarjetaEntrenador(
                            iniciales = iniciales(t.name),
                            nombre = t.name,
                            detalle = t.region + " · " + (t.pokemonCount ?: t.pokemon?.size ?: 0) + " Pokémon",
                            esTu = t.id == myId,
                            sprites = t.pokemon.orEmpty().map { it.spriteUrl },
                            onClick = { onTrainerClick(t.id) }
                        )
                    }
                }
            }
        }
    }
}

// Tarjeta de un entrenador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaEntrenador(
    iniciales: String,
    nombre: String,
    detalle: String,
    esTu: Boolean = false,
    sprites: List<String?> = emptyList(),
    onClick: () -> Unit
) {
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
                // Hasta 4 mini sprites y "+N" si tiene mas
                if (sprites.isEmpty()) {
                    Text("Aún sin Pokémon", style = MaterialTheme.typography.labelMedium)
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        sprites.take(4).forEach { url ->
                            if (url != null) {
                                AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(32.dp))
                            } else {
                                Pokebola(tamano = 32.dp)
                            }
                        }
                        if (sprites.size > 4) {
                            Text("+" + (sprites.size - 4), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrainersScreenPreview() {
    TrainersContent(
        state = UiState.Success(
            listOf(
                TrainerDto(id = 1, name = "Ash Ketchum", email = "ash@mail.com", region = "Kanto", pokemonCount = 6),
                TrainerDto(id = 2, name = "Misty", email = "misty@mail.com", region = "Kanto", pokemonCount = 0)
            )
        ),
        myId = 1,
        onTrainerClick = {},
        onRetry = {}
    )
}