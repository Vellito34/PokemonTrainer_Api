package com.example.pokemontrainer_api.ui.screens.trainers

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pokemontrainer_api.data.remote.PokemonDto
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

// Pantalla principal: tiene el ViewModel
@Composable
fun TrainerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    viewModel: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.factory(id))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isMe by viewModel.isMe.collectAsStateWithLifecycle()

    when (val s = state) {
        UiState.Loading -> LoadingView()
        is UiState.Error ->
            if (s.code == 404) ErrorView("Entrenador no encontrado", onRetry = onBack, textoBoton = "Volver")
            else ErrorView(s.message, onRetry = viewModel::load)
        is UiState.Success -> TrainerDetailContent(
            trainer = s.data,
            isMe = isMe,
            onBack = onBack,
            onPokemonClick = onPokemonClick,
            onEditProfile = onEditProfile
        )
    }
}

// Solo diseño: perfil publico de un entrenador ya cargado
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailContent(
    trainer: TrainerDto,
    isMe: Boolean,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(trainer.name) },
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
            Avatar(iniciales(trainer.name), 88.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(trainer.name, style = MaterialTheme.typography.headlineSmall)
            AssistChip(
                onClick = {},
                label = { Text(trainer.region) },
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
                        Text("" + (trainer.pokemon?.size ?: 0), style = MaterialTheme.typography.titleLarge)
                        Text("Pokémon", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(formatearMes(trainer.createdAt), style = MaterialTheme.typography.titleLarge)
                        Text("Entrenador desde", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Solo si este entrenador soy yo
            if (isMe) {
                FilledTonalButton(onClick = onEditProfile) {
                    Text("Editar perfil")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Equipo (2 columnas)
            Text(
                "Equipo",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            val equipo = trainer.pokemon.orEmpty()
            if (equipo.isEmpty()) {
                Text("Aún sin Pokémon", style = MaterialTheme.typography.bodyMedium)
            }
            // Cuadricula de 2 columnas: se toman los Pokemon de 2 en 2
            equipo.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    fila.forEach { p ->
                        MiniPokemon(
                            nombre = p.nombre,
                            nivel = "Nv. " + p.nivel,
                            spriteUrl = p.spriteUrl,
                            onClick = { onPokemonClick(p.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Si la fila tiene solo 1, se rellena el hueco
                    if (fila.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

// Tarjetita de un pokemon para la cuadricula
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniPokemon(
    nombre: String,
    nivel: String,
    spriteUrl: String? = null,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ElevatedCard(onClick = onClick, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            if (spriteUrl != null) {
                AsyncImage(model = spriteUrl, contentDescription = nombre, modifier = Modifier.size(96.dp))
            } else {
                Pokebola(tamano = 72.dp)
            }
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
    TrainerDetailContent(
        trainer = TrainerDto(
            id = 1, name = "Ash Ketchum", email = "ash@mail.com", region = "Kanto",
            pokemon = listOf(
                PokemonDto(id = 1, userId = 1, nombre = "Pikachu", tipo = "electric", nivel = 25, spriteUrl = null),
                PokemonDto(id = 2, userId = 1, nombre = "Bulbasaur", tipo = "grass", nivel = 5, spriteUrl = null)
            )
        ),
        isMe = true,
        onBack = {}, onPokemonClick = {}, onEditProfile = {}
    )
}