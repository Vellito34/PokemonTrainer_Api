package com.example.pokemontrainer_api

import android.app.Application
import com.example.pokemontrainer_api.di.AppContainer

class PokeTrainerApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
