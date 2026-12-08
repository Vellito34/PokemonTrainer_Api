package com.example.pokemontrainer_api.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokemontrainer_api.PokeTrainerApp
import com.example.pokemontrainer_api.data.ApiResult
import com.example.pokemontrainer_api.data.local.TokenManager
import com.example.pokemontrainer_api.data.remote.TrainerDto
import com.example.pokemontrainer_api.data.repository.TrainerRepository
import com.example.pokemontrainer_api.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Seccion 9.8
class TrainerListViewModel(
    private val repository: TrainerRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<TrainerDto>>> = _uiState.asStateFlow()

    // Mi id, para poner la etiqueta "Tú" en mi tarjeta
    val myTrainerId: StateFlow<Int?> = tokenManager.trainerId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        load()
    }

    // Tambien se usa en el boton Reintentar y en pull to refresh
    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getTrainers()) {
                is ApiResult.Success -> UiState.Success(result.data.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                TrainerListViewModel(app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}
