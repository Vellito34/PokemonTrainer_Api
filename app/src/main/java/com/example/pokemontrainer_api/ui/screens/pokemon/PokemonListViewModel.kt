package com.example.pokemontrainer_api.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokemontrainer_api.PokeTrainerApp
import com.example.pokemontrainer_api.data.ApiResult
import com.example.pokemontrainer_api.data.remote.PokemonDto
import com.example.pokemontrainer_api.data.repository.PokemonChange
import com.example.pokemontrainer_api.data.repository.PokemonRepository
import com.example.pokemontrainer_api.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonListViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PokemonDto>>> = _uiState.asStateFlow()

    // true mientras se recarga con pull-to-refresh o el boton de recargar
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    PokemonChange.Saved -> load()
                    is PokemonChange.Released -> removeLocal(change.id)
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getMyPokemon()) {
                is ApiResult.Success -> UiState.Success(result.data.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    // Recarga sin borrar la lista que ya se ve (no pasa por Loading)
    fun refresh() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            when (val result = repository.getMyPokemon()) {
                is ApiResult.Success -> _uiState.value = UiState.Success(result.data.data)
                is ApiResult.Error -> _messages.emit(result.message)
            }
            _isRefreshing.value = false
        }
    }

    fun release(pokemon: PokemonDto) {
        viewModelScope.launch {
            when (val result = repository.delete(pokemon.id)) {
                is ApiResult.Success -> _messages.emit(pokemon.nombre + " fue liberado")
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    private fun removeLocal(id: Int) = _uiState.update { state ->
        if (state is UiState.Success) UiState.Success(state.data.filterNot { it.id == id }) else state
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonListViewModel(app.container.pokemonRepository)
            }
        }
    }
}
