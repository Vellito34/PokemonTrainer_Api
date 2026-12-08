package com.example.pokemontrainer_api.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import com.example.pokemontrainer_api.data.remote.PokemonDto
import com.example.pokemontrainer_api.ui.UiState
import com.example.pokemontrainer_api.ui.components.ConfirmDialog
import com.example.pokemontrainer_api.ui.components.EmptyView
import com.example.pokemontrainer_api.ui.components.ErrorView
import com.example.pokemontrainer_api.ui.components.LoadingView
import com.example.pokemontrainer_api.ui.components.PokemonCard

// Pantalla principal: tiene el ViewModel
@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: PokemonListViewModel = viewModel(factory = PokemonListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Pokemon que se quiere liberar (null = no hay dialogo abierto)
    var porLiberar by remember { mutableStateOf<PokemonDto?>(null) }

    // Mensajes ("X fue liberado", errores...)
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    // Confirmar siempre antes de liberar (seccion 9.4)
    val pokemon = porLiberar
    if (pokemon != null) {
        ConfirmDialog(
            titulo = "¿Liberar a " + pokemon.nombre + "?",
            mensaje = "Se eliminará de tu equipo.",
            textoConfirmar = "Liberar",
            onConfirm = {
                porLiberar = null
                viewModel.release(pokemon)
            },
            onDismiss = { porLiberar = null }
        )
    }

    PokemonListContent(
        state = state,
        isRefreshing = isRefreshing,
        snackbarHostState = snackbarHostState,
        onPokemonClick = onPokemonClick,
        onAddClick = onAddClick,
        onReleaseRequest = { porLiberar = it },
        onRefresh = viewModel::refresh,
        onRetry = viewModel::load
    )
}

// Solo diseño: lista de mis Pokemon
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContent(
    state: UiState<List<PokemonDto>>,
    isRefreshing: Boolean,
    snackbarHostState: SnackbarHostState,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onReleaseRequest: (PokemonDto) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mi equipo")
                        // Subtitulo "N Pokemon capturados"
                        if (state is UiState.Success) {
                            Text(
                                "" + state.data.size + " Pokémon capturados",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Recargar")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Capturar") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        // Deslizar hacia abajo vuelve a cargar la lista
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(state.message, onRetry = onRetry)
                is UiState.Success ->
                    if (state.data.isEmpty()) EmptyView("Aún no has capturado ningún Pokémon")
                    else LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.data, key = { it.id }) { pokemon ->
                            PokemonSwipeItem(
                                pokemon = pokemon,
                                onClick = { onPokemonClick(pokemon.id) },
                                onSwipe = { onReleaseRequest(pokemon) }
                            )
                        }
                    }
            }
        }
    }
}

// Tarjeta que se puede deslizar a la izquierda para liberar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonSwipeItem(
    pokemon: PokemonDto,
    onClick: () -> Unit,
    onSwipe: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    // Cuando se desliza completo: abre el dialogo y la tarjeta regresa a su lugar.
    // Solo desaparece si el usuario confirma (lo quita el ViewModel).
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onSwipe()
            dismissState.reset()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,   // solo hacia la izquierda
        backgroundContent = {
            // Fondo rojo con el bote de basura
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
                    .padding(end = 24.dp)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Liberar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    ) {
        PokemonCard(pokemon, onClick = onClick)
    }
}

@Preview(showBackground = true)
@Composable
fun PokemonListScreenPreview() {
    PokemonListContent(
        state = UiState.Success(
            listOf(
                PokemonDto(id = 1, userId = 1, nombre = "Bulbasaur", tipo = "grass,poison", nivel = 5, spriteUrl = null),
                PokemonDto(id = 2, userId = 1, nombre = "Pikachu", tipo = "electric", nivel = 25, spriteUrl = null)
            )
        ),
        isRefreshing = false,
        snackbarHostState = remember { SnackbarHostState() },
        onPokemonClick = {}, onAddClick = {}, onReleaseRequest = {}, onRefresh = {}, onRetry = {}
    )
}
