package com.example.pokemontrainer_api

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pokemontrainer_api.ui.screens.auth.LoginScreen
import com.example.pokemontrainer_api.ui.theme.PokemonTrainer_ApiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokemonTrainer_ApiTheme {
                // por ahora solo se muestra el diseño del login
                LoginScreen()
            }
        }
    }
}
