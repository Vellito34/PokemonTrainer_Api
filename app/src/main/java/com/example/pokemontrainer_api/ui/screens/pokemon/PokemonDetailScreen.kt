package com.example.pokemontrainer_api.ui.screens.pokemon

import coil.compose.AsyncImage

import com.example.pokemontrainer_api.ui.components.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokemontrainer_api.R
import com.example.pokemontrainer_api.data.remote.PokemonDto
import com.example.pokemontrainer_api.ui.UiState
import com.example.pokemontrainer_api.ui.components.Pokebola
import androidx.compose.material3.AlertDialog

@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(id))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOwner by viewModel.isOwner.collectAsStateWithLifecycle()
    val released by viewModel.released.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmarLiberar by remember { mutableStateOf(false) }

    // Mensajes (Cambios guardados, error 403...)
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    // Al liberar, regresa (la lista se actualiza sola)
    LaunchedEffect(released) {
        if (released) onBack()
    }

    if (confirmarLiberar) {
        ConfirmDialog(
            titulo = "¿Liberar a este Pokémon?",
            mensaje = "Se eliminará de tu equipo.",
            textoConfirmar = "Liberar",
            onConfirm = {
                confirmarLiberar = false
                viewModel.release()
            },
            onDismiss = { confirmarLiberar = false }
        )
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                UiState.Loading -> LoadingView()
                is UiState.Error ->
                    if (s.code == 404) ErrorView("Este Pokémon ya no existe", onRetry = onBack, textoBoton = "Volver")
                    else ErrorView(s.message, onRetry = viewModel::load)
                is UiState.Success -> PokemonDetailContent(
                    pokemon = s.data,
                    isOwner = isOwner,
                    onBack = onBack,
                    onEdit = onEdit,
                    onRelease = { confirmarLiberar = true },
                    onTrainerClick = onTrainerClick
                )
            }
        }
    }
}

// Solo diseño: recibe el Pokemon ya cargado
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(
    pokemon: PokemonDto,
    isOwner: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRelease: () -> Unit,
    onTrainerClick: (Int) -> Unit
) {
    // Color del primer tipo
    val colorTipo = colorDeTipo(pokemon.tipos.firstOrNull() ?: "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Encabezado con degradado del color del tipo
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colorTipo.copy(alpha = 0.2f),
                            colorTipo.copy(alpha = 0.1f)
                        )
                    ),
                    RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(bottom = 24.dp)
        ) {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    // Editar y Liberar solo si el Pokemon es mio
                    if (isOwner) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = onRelease) {
                            Icon(Icons.Filled.Delete, contentDescription = "Liberar")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
            // Imagen grande
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(168.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    // Si no hay sprite (Pokemon inventado) se muestra la Pokebola
                    if (pokemon.spriteUrl != null) {
                        AsyncImage(
                            model = pokemon.spriteUrl,
                            contentDescription = pokemon.nombre,
                            modifier = Modifier.size(140.dp)
                        )
                    } else {
                        Pokebola(tamano = 120.dp)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(pokemon.nombre, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pokemon.tipos.forEach { tipo ->
                    TipoChip(nombreDeTipo(tipo), colorDeTipo(tipo))
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Tarjeta de nivel
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Nivel", style = MaterialTheme.typography.labelLarge)
                    Text("" + pokemon.nivel + " / 100", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { pokemon.nivel / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Datos
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    overlineContent = { Text("Entrenador") },
                    headlineContent = { Text(pokemon.trainer?.name ?: "—") },
                    leadingContent = { Avatar(iniciales(pokemon.trainer?.name ?: "?"), 40.dp) },
                    trailingContent = {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { onTrainerClick(pokemon.userId) }
                )
                HorizontalDivider()
                ListItem(
                    overlineContent = { Text("Región") },
                    headlineContent = { Text(pokemon.trainer?.region ?: "—") },
                    leadingContent = { Icon(Icons.Filled.Place, contentDescription = null) }
                )
                HorizontalDivider()
                ListItem(
                    overlineContent = { Text("Capturado") },
                    headlineContent = { Text(formatearFecha(pokemon.createdAt)) },
                    leadingContent = { Icon(Icons.Filled.DateRange, contentDescription = null) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PokemonDetailScreenPreview() {
    PokemonDetailContent(
        pokemon = PokemonDto(id = 1, userId = 1, nombre = "Bulbasaur", tipo = "grass,poison", nivel = 5, spriteUrl = null),
        isOwner = true,
        onBack = {}, onEdit = {}, onRelease = {}, onTrainerClick = {}
    )}