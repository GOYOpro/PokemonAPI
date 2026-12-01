package com.example.pokeapi.ui.navigation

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
import com.example.pokeapi.di.AppContainer
import com.example.pokeapi.ui.components.PokeTrainerNavigationBar
import com.example.pokeapi.ui.screens.auth.LoginScreen
import com.example.pokeapi.ui.screens.auth.RegisterScreen
import com.example.pokeapi.ui.screens.pokemon.PokemonDetailScreen
import com.example.pokeapi.ui.screens.pokemon.PokemonFormScreen
import com.example.pokeapi.ui.screens.pokemon.PokemonListScreen
import com.example.pokeapi.ui.screens.profile.ProfileScreen
import com.example.pokeapi.ui.screens.splash.SplashScreen
import com.example.pokeapi.ui.screens.trainers.TrainerDetailScreen
import com.example.pokeapi.ui.screens.trainers.TrainerListScreen

@Composable
fun PokeTrainerNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register)) navigator.replaceAll(Login)
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (currentTab != null) PokeTrainerNavigationBar(selected = currentTab, onSelect = navigator::switchTab)
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<Splash> {
                    SplashScreen(onResult = { logged -> navigator.replaceAll(if (logged) MyPokemon else Login) })
                }
               2 entry<Login> {
                    LoginScreen(
                        onLoggedIn = { navigator.replaceAll(MyPokemon) },
                        onRegisterClick = { navigator.navigate(Register) },
                    )
                }
                entry<Register> {
                    RegisterScreen(onBack = { navigator.goBack() }, onRegistered = { navigator.replaceAll(MyPokemon) })
                }
                entry<MyPokemon> {
                    PokemonListScreen(
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onAddClick = { navigator.navigate(CreatePokemon) },
                    )
                }
                entry<CreatePokemon> {
                    PokemonFormScreen(
                        pokemonId = null,
                        onBack = { navigator.goBack() },
                        onSaved = { id -> navigator.replaceTop(PokemonDetail(id)) },
                    )
                }
                entry<PokemonDetail> { key ->
                    PokemonDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onEdit = { navigator.navigate(EditPokemon(key.id)) },
                        onTrainerClick = { trainerId -> navigator.navigate(TrainerDetail(trainerId)) },
                    )
                }
                entry<EditPokemon> { key ->
                    PokemonFormScreen(pokemonId = key.id, onBack = { navigator.goBack() }, onSaved = { navigator.goBack() })
                }
                entry<Trainers> {
                    TrainerListScreen(onTrainerClick = { id -> navigator.navigate(TrainerDetail(id)) })
                }
                entry<TrainerDetail> { key ->
                    TrainerDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onEditProfile = { navigator.switchTab(TopLevelDestination.PROFILE) },
                    )
                }
                entry<Profile> {
                    ProfileScreen(onSessionClosed = { navigator.replaceAll(Login) })
                }
            },
        )
    }
}
