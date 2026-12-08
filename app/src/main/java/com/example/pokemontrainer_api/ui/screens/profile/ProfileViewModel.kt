package com.example.pokemontrainer_api.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokemontrainer_api.PokeTrainerApp
import com.example.pokemontrainer_api.data.ApiResult
import com.example.pokemontrainer_api.data.local.TokenManager
import com.example.pokemontrainer_api.data.remote.TrainerDto
import com.example.pokemontrainer_api.data.remote.UpdateTrainerRequest
import com.example.pokemontrainer_api.data.repository.AuthRepository
import com.example.pokemontrainer_api.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Seccion 9.10
data class ProfileUiState(
    val trainer: TrainerDto? = null,    // como esta guardado en el servidor
    val name: String = "",
    val email: String = "",
    val region: String = "",
    val isLoading: Boolean = true,      // cargando el perfil
    val isSaving: Boolean = false,      // guardando cambios
    val fieldError: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val sessionClosed: Boolean = false  // true -> la navegacion manda a Login
) {
    // El boton "Guardar cambios" solo se habilita si algo cambio
    val hasChanges: Boolean
        get() = trainer != null &&
                (name != trainer.name || email != trainer.email || region != trainer.region)
}

class ProfileViewModel(
    private val trainerRepository: TrainerRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // Mensajes de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Mi id esta guardado en DataStore desde el login
            val myId = tokenManager.trainerId.first()
            if (myId == null) {
                _uiState.update { it.copy(sessionClosed = true) }
                return@launch
            }

            when (val result = trainerRepository.getTrainer(myId)) {
                is ApiResult.Success -> {
                    val t = result.data
                    _uiState.update {
                        it.copy(isLoading = false, trainer = t, name = t.name, email = t.email, region = t.region)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldError = it.fieldError - "name") }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldError = it.fieldError - "email") }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(region = value) }
    }

    // PATCH: solo se mandan los campos que cambiaron
    fun save() {
        val state = _uiState.value
        val trainer = state.trainer ?: return
        if (state.isSaving || !state.hasChanges) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val body = UpdateTrainerRequest(
                name = if (state.name != trainer.name) state.name.trim() else null,
                email = if (state.email != trainer.email) state.email.trim() else null,
                region = if (state.region != trainer.region) state.region else null
            )

            when (val result = trainerRepository.update(trainer.id, body)) {
                is ApiResult.Success -> {
                    val t = result.data
                    _uiState.update {
                        it.copy(isSaving = false, trainer = t, name = t.name, email = t.email, region = t.region)
                    }
                    _messages.emit("Perfil actualizado")
                }
                is ApiResult.Error -> {
                    // 422 email duplicado -> error debajo del email
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = result.message,
                            fieldError = result.fieldErrors.mapValues { e -> e.value.first() }
                        )
                    }
                }
            }
        }
    }

    // Aunque falle la peticion (sin red), el AuthRepository borra el token local
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    fun deleteAccount() {
        val trainer = _uiState.value.trainer ?: return
        viewModelScope.launch {
            when (val result = trainerRepository.delete(trainer.id)) {
                is ApiResult.Success -> {
                    _messages.emit("Tu cuenta y tus Pokémon fueron eliminados")
                    tokenManager.clear()
                    _uiState.update { it.copy(sessionClosed = true) }
                }
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                ProfileViewModel(
                    app.container.trainerRepository,
                    app.container.authRepository,
                    app.container.tokenManager
                )
            }
        }
    }
}
