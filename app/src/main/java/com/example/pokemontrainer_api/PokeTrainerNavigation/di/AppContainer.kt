package com.example.pokemontrainer_api.PokeTrainerNavigation.di

import android.content.Context
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.local.TokenManager
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.remote.NetworkModule
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.repository.AuthRepository
import com.example.pokemontrainer_api.PokeTrainerNavigation.data.repository.PokemonRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api,tokenManager)
    val trainerRepository = TrainerRepository(api)
    val pokemonRepository = PokemonRepository(api)
}