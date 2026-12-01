package com.example.pokeapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pokeapi.ui.navigation.PokeTrainerNavigation
import com.example.pokeapi.ui.theme.PokeAPiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PokeTrainerApp).container
        setContent {
            PokeAPiTheme { PokeTrainerNavigation(container) }
        }
    }
}
