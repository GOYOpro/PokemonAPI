package com.example.pokeapi

import android.app.Application
import com.example.pokeapi.di.AppContainer

// Application: crea el AppContainer
class PokeTrainerApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
