package com.example.pokemontrainer_api.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokemontrainer_api.PokeTrainerApp
import com.example.pokemontrainer_api.data.ApiResult
import com.example.pokemontrainer_api.data.local.TokenManager
import com.example.pokemontrainer_api.data.remote.PokemonDto
import com.example.pokemontrainer_api.data.repository.PokemonChange
import com.example.pokemontrainer_api.data.repository.PokemonRepository
import com.example.pokemontrainer_api.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Seccion 9.6
class PokemonDetailViewModel(
    private val id: Int,
    private val repository: PokemonRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDto>> = _uiState.asStateFlow()

    // true si el Pokemon es mio (para mostrar Editar y Liberar)
    val isOwner: StateFlow<Boolean> = combine(_uiState, tokenManager.trainerId) { state, myId ->
        state is UiState.Success && state.data.userId == myId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // true cuando ya se libero (la pantalla regresa con goBack)
    private val _released = MutableStateFlow(false)
    val released: StateFlow<Boolean> = _released.asStateFlow()

    // Mensajes de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
        // Si se edito este Pokemon en la pantalla Editar, recargar y avisar
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change == PokemonChange.Saved) {
                    load()
                    _messages.emit("Cambios guardados")
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                // 404 -> "Este Pokémon ya no existe"
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    fun release() {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _released.value = true
                // 403 -> "No tienes permiso para esta acción"
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonDetailViewModel(id, app.container.pokemonRepository, app.container.tokenManager)
            }
        }
    }
}
