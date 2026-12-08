package com.example.pokemontrainer_api.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokemontrainer_api.PokeTrainerApp
import com.example.pokemontrainer_api.data.ApiResult
import com.example.pokemontrainer_api.data.remote.PokemonDto
import com.example.pokemontrainer_api.data.remote.StorePokemonRequest
import com.example.pokemontrainer_api.data.remote.UpdatePokemonRequest
import com.example.pokemontrainer_api.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Secciones 9.5 y 9.7: el mismo estado sirve para Capturar y para Editar
data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldError: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,      // cuando tiene valor, ya se guardo
    val original: PokemonDto? = null      // solo en Editar: como estaba antes
) {
    // Editar: true si algo cambio respecto al original
    val hasChanges: Boolean
        get() = original != null &&
                (nombre != original.nombre || tipo != original.tipo || nivel != original.nivel)
}

// pokemonId = null  -> Capturar (crear)
// pokemonId = 5     -> Editar el Pokemon 5
class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonFormUiState())
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        // En Editar, primero se cargan los datos actuales
        if (pokemonId != null) loadOriginal(pokemonId)
    }

    private fun loadOriginal(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> {
                    val p = result.data
                    _uiState.update {
                        it.copy(isLoading = false, original = p, nombre = p.nombre, tipo = p.tipo, nivel = p.nivel)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onNombreChange(value: String) {
        _uiState.update { it.copy(nombre = value, fieldError = it.fieldError - "nombre") }
    }

    fun onTipoChange(value: String) {
        _uiState.update { it.copy(tipo = value, fieldError = it.fieldError - "tipo") }
    }

    // Sirve para el Slider y para los botones -1 / +1 / +5
    fun onNivelChange(value: Int) {
        val nivel = value.coerceIn(1, 100)   // nunca menos de 1 ni mas de 100
        _uiState.update { it.copy(nivel = nivel, fieldError = it.fieldError - "nivel") }
    }

    fun save() {
        val state = _uiState.value
        if (state.isLoading) return

        // 1. Validacion local
        val errores = mutableMapOf<String, String>()
        if (state.nombre.isBlank()) errores["nombre"] = "El nombre es obligatorio"
        if (state.tipo.isBlank()) errores["tipo"] = "El tipo es obligatorio"
        if (state.nivel !in 1..100) errores["nivel"] = "El nivel debe estar entre 1 y 100"
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldError = errores) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // 2. Crear o editar
            val result = if (pokemonId == null) {
                repository.create(StorePokemonRequest(state.nombre.trim(), state.tipo.trim(), state.nivel))
            } else {
                // PATCH: solo se mandan los campos que cambiaron (los demas van en null)
                val original = state.original
                repository.update(
                    pokemonId,
                    UpdatePokemonRequest(
                        nombre = if (state.nombre != original?.nombre) state.nombre.trim() else null,
                        tipo = if (state.tipo != original?.tipo) state.tipo.trim() else null,
                        nivel = if (state.nivel != original?.nivel) state.nivel else null
                    )
                )
            }

            // 3. Resultado
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, savedPokemonId = result.data.id) }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            fieldError = result.fieldErrors.mapValues { e -> e.value.first() }
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonFormViewModel(pokemonId, app.container.pokemonRepository)
            }
        }
    }
}
