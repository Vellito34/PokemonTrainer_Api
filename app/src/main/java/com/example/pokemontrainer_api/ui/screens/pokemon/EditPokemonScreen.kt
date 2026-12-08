package com.example.pokemontrainer_api.ui.screens.pokemon

import com.example.pokemontrainer_api.ui.components.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog

@Composable
fun EditPokemonScreen(
    id: Int,
    onBack: () -> Unit,
    viewModel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.factory(id))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var preguntarDescartar by remember { mutableStateOf(false) }

    // Al guardar, regresa al detalle (que se recarga solo)
    LaunchedEffect(state.savedPokemonId) {
        if (state.savedPokemonId != null) onBack()
    }

    // Si hay cambios, "atras" pregunta antes de salir
    BackHandler(enabled = state.hasChanges) { preguntarDescartar = true }

    if (preguntarDescartar) {
        ConfirmDialog(
            titulo = "¿Descartar cambios?",
            mensaje = "Los cambios que hiciste no se guardarán.",
            textoConfirmar = "Descartar",
            onConfirm = {
                preguntarDescartar = false
                onBack()
            },
            onDismiss = { preguntarDescartar = false }
        )
    }

    if (state.original == null) {
        // Todavia cargando el Pokemon (o fallo)
        if (state.errorMessage != null) ErrorView(state.errorMessage!!, onRetry = onBack, textoBoton = "Volver")
        else LoadingView()
    } else {
        EditPokemonContent(
            state = state,
            onClose = { if (state.hasChanges) preguntarDescartar = true else onBack() },
            onNombreChange = viewModel::onNombreChange,
            onTipoChange = viewModel::onTipoChange,
            onNivelChange = viewModel::onNivelChange,
            onSaveClick = viewModel::save
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPokemonContent(
    state: PokemonFormUiState,
    onClose: () -> Unit,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSaveClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Pokémon") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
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

            OutlinedTextField(
                value = state.tipo,
                onValueChange = onTipoChange,
                isError = "tipo" in state.fieldError,
                supportingText = { Text(state.fieldError["tipo"] ?: "") },
                label = { Text("Tipo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta de nivel
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Nivel", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.width(8.dp))
                        Insignia("Nv. " + state.original?.nivel + " → " + state.nivel)
                    }
                    Slider(
                        value = state.nivel.toFloat(),
                        onValueChange = { onNivelChange(it.toInt()) },
                        valueRange = 1f..100f,
                        steps = 98
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onNivelChange(state.nivel - 1) }) { Text("−1") }
                        OutlinedButton(onClick = { onNivelChange(state.nivel + 1) }) { Text("+1") }
                        OutlinedButton(onClick = { onNivelChange(state.nivel + 5) }) { Text("+5") }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Error general (403, 422, sin red...)
            if (state.errorMessage != null) {
                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = onSaveClick,
                enabled = state.hasChanges && !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar cambios")
                }
            }
            if (state.hasChanges) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Tienes cambios sin guardar",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditPokemonScreenPreview() {
    EditPokemonContent(
        state = PokemonFormUiState(nombre = "Bulbasaur", tipo = "grass", nivel = 16),
        onClose = {},
        onNombreChange = {},
        onTipoChange = {},
        onNivelChange = {},
        onSaveClick = {}
    )
}