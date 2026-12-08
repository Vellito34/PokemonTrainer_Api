package com.example.pokemontrainer_api.ui.screens.pokemon

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size

import com.example.pokemontrainer_api.ui.components.*
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokemontrainer_api.ui.components.Pokebola

@Composable
fun CreatePokemonScreen(
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.factory(null))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Cuando ya se guardo, abre el detalle del nuevo Pokemon
    LaunchedEffect(state.savedPokemonId) {
        val id = state.savedPokemonId
        if (id != null) onSaved(id)
    }

    CreatePokemonContent(
        state = state,
        onBack = onBack,
        onNombreChange = viewModel::onNombreChange,
        onTipoChange = viewModel::onTipoChange,
        onNivelChange = viewModel::onNivelChange,
        onSaveClick = viewModel::save
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePokemonContent(
    state: PokemonFormUiState,
    onBack: () -> Unit,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSaveClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Capturar Pokémon") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Vista previa
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pokebola(tamano = 64.dp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(if (state.nombre.isBlank()) "Nuevo Pokémon" else state.nombre, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Insignia("Nv. " + state.nivel)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Nombre
            OutlinedTextField(
                value = state.nombre,
                onValueChange = onNombreChange,
                isError = "nombre" in state.fieldError,
                supportingText = { Text(state.fieldError["nombre"] ?: "") },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Aviso
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "El tipo y la imagen se completan desde PokeAPI",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Tipo
            OutlinedTextField(
                value = state.tipo,
                onValueChange = onTipoChange,
                isError = "tipo" in state.fieldError,
                supportingText = { Text(state.fieldError["tipo"] ?: "") },
                label = { Text("Tipo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                SuggestionChip(onClick = { onTipoChange("fire") }, label = { Text("fire") })
                SuggestionChip(onClick = { onTipoChange("water") }, label = { Text("water") })
                SuggestionChip(onClick = { onTipoChange("grass") }, label = { Text("grass") })
                SuggestionChip(onClick = { onTipoChange("electric") }, label = { Text("electric") })
                SuggestionChip(onClick = { onTipoChange("psychic") }, label = { Text("psychic") })
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Nivel
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Nivel", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Insignia("Nv. " + state.nivel)
            }
            Slider(
                value = state.nivel.toFloat(),
                onValueChange = { onNivelChange(it.toInt()) },
                valueRange = 1f..100f,
                steps = 98
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Error general (sin red, 422...)
            if (state.errorMessage != null) {
                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // La peticion puede tardar ~3 s porque el servidor consulta PokeAPI
            Button(
                onClick = onSaveClick,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Capturar")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreatePokemonScreenPreview() {
    CreatePokemonContent(
        state = PokemonFormUiState(),
        onBack = {}, onNombreChange = {}, onTipoChange = {}, onNivelChange = {}, onSaveClick = {}
    )
}