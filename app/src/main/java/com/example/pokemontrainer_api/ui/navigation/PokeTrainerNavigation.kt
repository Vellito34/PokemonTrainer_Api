package com.example.pokemontrainer_api.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.pokemontrainer_api.di.AppContainer
import com.example.pokemontrainer_api.ui.components.PokeTrainerNavigationBar
import com.example.pokemontrainer_api.ui.screens.auth.LoginScreen
import com.example.pokemontrainer_api.ui.screens.auth.RegisterScreen
import com.example.pokemontrainer_api.ui.screens.pokemon.CreatePokemonScreen
import com.example.pokemontrainer_api.ui.screens.pokemon.EditPokemonScreen
import com.example.pokemontrainer_api.ui.screens.pokemon.PokemonDetailScreen
import com.example.pokemontrainer_api.ui.screens.pokemon.PokemonListScreen
import com.example.pokemontrainer_api.ui.screens.profile.ProfileScreen
import com.example.pokemontrainer_api.ui.screens.splash.SplashScreen
import com.example.pokemontrainer_api.ui.screens.trainers.TrainerDetailScreen
import com.example.pokemontrainer_api.ui.screens.trainers.TrainersScreen
import kotlinx.coroutines.flow.first

@Composable
fun PokeTrainerNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register))
            navigator.remplaceAll(Login)
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (currentTab != null) PokeTrainerNavigationBar(
                selected = currentTab,
                onSelect = navigator::switchTab
            )
        },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<Splash> {
                    SplashScreen()
                    // Por ahora la decision se toma aqui. Despues se pasa al SplashViewModel.
                    LaunchedEffect(Unit) {
                        val logged = container.authRepository.isLoggedIn.first()
                        navigator.remplaceAll(if (logged) MyPokemon else Login)
                    }
                }
                entry<Login> {
                    LoginScreen(
                        onLoggedIn = { navigator.remplaceAll(MyPokemon) },
                        onRegisterClick = { navigator.navigate(Register) }
                    )
                }
                entry<Register> {
                    RegisterScreen(onBack = { navigator.goBack() }, onRegistered = {
                        navigator.remplaceAll(
                            MyPokemon
                        )
                    })
                }
                entry<MyPokemon> {
                    PokemonListScreen(
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onAddClick = { navigator.navigate(CreatePokemon) }
                    )
                }
                entry<CreatePokemon> {
                    CreatePokemonScreen(
                        onBack = { navigator.goBack() }
                    )
                }
                entry<PokemonDetail> { key ->
                    PokemonDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onEdit = { navigator.navigate(EditPokemon(key.id)) },
                        onTrainerClick = { trainerId ->
                            navigator.navigate(TrainerDetail(trainerId))
                        }
                    )
                }
                entry<EditPokemon> { key ->
                    EditPokemonScreen(
                        id = key.id,
                        onBack = { navigator.goBack() }
                    )
                }
                entry<Trainers> {
                    TrainersScreen(onTrainerClick = {id -> navigator.navigate(TrainerDetail(id))
                    })
                }
                entry<TrainerDetail> { key ->
                    TrainerDetailScreen(
                        id = key.id,
                        onBack = {navigator.goBack()},
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onEditProfile = { navigator.switchTab(TopLevelDestination.PROFILE)}
                    )
                }
                entry<Profile> {
                    ProfileScreen(onSessionClosed = {navigator.remplaceAll(Login)})
                }
            }
        )
    }
}