package com.example.pokemontrainer_api.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokemontrainer_api.PokeTrainerApp
import com.example.pokemontrainer_api.data.ApiResult
import com.example.pokemontrainer_api.data.remote.RegisterRequest
import com.example.pokemontrainer_api.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Seccion 9.3
data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldError: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldError = it.fieldError - "name") }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldError = it.fieldError - "email") }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(region = value) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, fieldError = it.fieldError - "password") }
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.update {
            it.copy(passwordConfirmation = value, fieldError = it.fieldError - "password_confirmation")
        }
    }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        // 1. Validacion local
        val errores = mutableMapOf<String, String>()
        if (state.name.isBlank()) errores["name"] = "Escribe tu nombre"
        if (state.name.length > 255) errores["name"] = "Máximo 255 caracteres"
        if (!Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) errores["email"] = "Correo no válido"
        if (state.password.isBlank()) errores["password"] = "Escribe una contraseña"
        if (state.password != state.passwordConfirmation) {
            errores["password_confirmation"] = "Las contraseñas no coinciden"
        }
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldError = errores) }
            return
        }

        // 2. Llamar a la API (201 devuelve el token, igual que el login)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val request = RegisterRequest(
                name = state.name.trim(),
                email = state.email.trim(),
                password = state.password,
                passwordConfirmation = state.passwordConfirmation,
                region = state.region
            )

            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                }
                is ApiResult.Error -> {
                    // 422 "The email has already been taken." aparece debajo del email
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
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}
