package com.example.pokemontrainer_api.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Destinos de la app (por ahora solo login y registro)
@Serializable
data object Login : NavKey

@Serializable
data object Register : NavKey
