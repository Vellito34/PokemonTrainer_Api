package com.example.pokemontrainer_api.di

import android.content.Context
import com.example.pokemontrainer_api.data.local.TokenManager
import com.example.pokemontrainer_api.data.remote.NetworkModule
import com.example.pokemontrainer_api.data.repository.AuthRepository
import com.example.pokemontrainer_api.data.repository.PokemonRepository
import com.example.pokemontrainer_api.data.repository.TrainerRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api,tokenManager)
    val trainerRepository = TrainerRepository(api)
    val pokemonRepository = PokemonRepository(api)
}