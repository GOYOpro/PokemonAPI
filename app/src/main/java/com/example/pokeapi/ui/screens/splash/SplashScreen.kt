package com.example.pokeapi.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CatchingPokemon
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokeapi.R
import com.example.pokeapi.ui.theme.PokeAPiTheme

/** Rojo más oscuro para el final del degradado. */
private val SplashDarkRed = Color(0xFF8E0000)

/**
 * Pantalla raíz: observa la sesión y avisa a la navegación.
 * true → MyPokemon · false → Login (lo decide PokeTrainerNavigation).
 */
@Composable
fun SplashScreen(
    onResult: (Boolean) -> Unit,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModel.Factory),
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) {
        isLoggedIn?.let(onResult) // null = todavía leyendo DataStore
    }

    SplashContent()
}

/** Solo dibuja (sin ViewModel), para poder usarla en el @Preview. */
@Composable
fun SplashContent(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.primary, SplashDarkRed))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(132.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.CatchingPokemon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(96.dp),
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displaySmall,
                color = colors.onPrimary,
            )
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(48.dp))

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(0.5f),
                color = colors.onPrimary,
                trackColor = colors.onPrimary.copy(alpha = 0.3f),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_checking),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SplashPreview() {
    PokeAPiTheme(dynamicColor = false) { SplashContent() }
}
