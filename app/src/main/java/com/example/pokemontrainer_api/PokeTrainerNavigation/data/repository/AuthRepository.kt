package com.example.pokemontrainer_api.PokeTrainerNavigation.data.repository

import com.example.pokemontrainer_api.PokeTrainerNavigation.data.ApiResult
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.local.TokenManager
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.LoginRequest
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.PokeApiService
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.RegisterRequest
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.StorePokemonRequest
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.TrainerDto
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.UpdatePokemonRequest
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {

    // Para el Splash: true si ya hay token guardado (auto-login)
    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) {
            tokenManager.save(result.data.accessToken, result.data.trainer.id)
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }

    suspend fun register(request: RegisterRequest): ApiResult<TrainerDto> {
        val result = safeApiCall { api.register(request) }
        if (result is ApiResult.Success) {
            tokenManager.save(result.data.accessToken, result.data.trainer.id)
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }

    suspend fun logout() {
        safeApiCall { api.logout() }   // aunque falle, se borra la sesión local
        tokenManager.clear()
    }
}

/** Cambios que deben ver las pantallas que siguen vivas en el back stack. */
sealed interface PokemonChange {
    data object Saved : PokemonChange                 // creado o editado
    data class Released(val id: Int) : PokemonChange  // liberado
}

class PokemonRepository(private val api: PokeApiService) {
    private val _changes = MutableSharedFlow<PokemonChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<PokemonChange> = _changes.asSharedFlow()

    suspend fun getMyPokemon(page: Int = 1) = safeApiCall { api.getMyPokemon(page) }

    suspend fun getPokemon(id: Int) = safeApiCall { api.getPokemon(id).data }

    suspend fun create(body: StorePokemonRequest) =
        safeApiCall { api.createPokemon(body).data }
            .also { if (it is ApiResult.Success) _changes.tryEmit(PokemonChange.Saved) }

    suspend fun update(id: Int, body: UpdatePokemonRequest) =
        safeApiCall { api.updatePokemon(id, body).data }
            .also { if (it is ApiResult.Success) _changes.tryEmit(PokemonChange.Saved) }

    suspend fun delete(id: Int) =
        safeApiCall { api.deletePokemon(id) }
            .also { if (it is ApiResult.Success) _changes.tryEmit(PokemonChange.Released(id)) }
}
