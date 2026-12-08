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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Seccion 9.9: el equipo viene dentro de trainer.pokemon
class TrainerDetailViewModel(
    private val id: Int,
    private val repository: TrainerRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TrainerDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<TrainerDto>> = _uiState.asStateFlow()

    // true si este entrenador soy yo (para mostrar "Editar perfil")
    val isMe: StateFlow<Boolean> = combine(_uiState, tokenManager.trainerId) { state, myId ->
        state is UiState.Success && state.data.id == myId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getTrainer(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                // 404 -> "Entrenador no encontrado"
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                TrainerDetailViewModel(id, app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}
