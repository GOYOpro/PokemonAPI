package com.example.pokeapi.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokeapi.PokeTrainerApp
import com.example.pokeapi.data.ApiResult
import com.example.pokeapi.data.remote.dto.RegisterRequest
import com.example.pokeapi.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val REGIONES = listOf("Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Galar", "Paldea")

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false,
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) =
        _uiState.update { it.copy(name = name, fieldErrors = it.fieldErrors - "name", errorMessage = null) }

    fun onEmailChange(email: String) =
        _uiState.update { it.copy(email = email, fieldErrors = it.fieldErrors - "email", errorMessage = null) }

    fun onRegionChange(region: String) =
        _uiState.update { it.copy(region = region, fieldErrors = it.fieldErrors - "region", errorMessage = null) }

    fun onPasswordChange(password: String) =
        _uiState.update { it.copy(password = password, fieldErrors = it.fieldErrors - "password", errorMessage = null) }

    fun onPasswordConfirmationChange(passwordConfirmation: String) =
        _uiState.update {
            it.copy(
                passwordConfirmation = passwordConfirmation,
                fieldErrors = it.fieldErrors - "password_confirmation",
                errorMessage = null,
            )
        }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val name = state.name.trim()
        val email = state.email.trim()

        val errors = buildMap {
            if (name.isBlank()) put("name", "Campo vacío") else if (name.length > 255) put("name", "Máximo 255 caracteres")
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) put("email", "Escribe un correo válido")
            if (state.password.isBlank()) put("password", "Campo vacío")
            if (state.password != state.passwordConfirmation) put("password_confirmation", "Las contraseñas no coinciden")
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val request = RegisterRequest(
                name = name,
                email = email,
                password = state.password,
                passwordConfirmation = state.passwordConfirmation,
                region = state.region,
            )

            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                is ApiResult.Error -> _uiState.update {
                    val apiErrors = result.fieldErrors.mapValues { (_, msgs) -> msgs.first() }
                    it.copy(
                        isLoading = false,
                        fieldErrors = apiErrors,
                        errorMessage = if (apiErrors.isEmpty()) result.message else null,
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}
