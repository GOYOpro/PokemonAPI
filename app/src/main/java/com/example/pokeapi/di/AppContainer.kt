package com.example.pokeapi.di

import android.content.Context
import com.example.pokeapi.data.local.TokenManager
import com.example.pokeapi.data.remote.NetworkModule
import com.example.pokeapi.data.repository.AuthRepository
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.data.repository.TrainerRepository

// Inyección manual de dependencias
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val trainerRepository = TrainerRepository(api)
    val pokemonRepository = PokemonRepository(api)
}
