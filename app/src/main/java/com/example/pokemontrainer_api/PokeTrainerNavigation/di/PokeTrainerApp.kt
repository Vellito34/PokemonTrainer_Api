package com.example.pokemontrainer_api.PokeTrainerNavigation.di

import android.app.Application

class PokeTrainerApp : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}