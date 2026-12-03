package com.example.pokeapi.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokeapi.PokeTrainerApp
import com.example.pokeapi.data.ApiResult
import com.example.pokeapi.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoggedIn: Boolean = false,
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email", errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, fieldErrors = it.fieldErrors - "password", errorMessage = null) }

    fun login() {
        val state = _uiState.value
        if (state.isLoading) return


        val email = state.email.trim()
        val localErrors = buildMap {
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) put("email", "Escribe un correo válido")
            if (state.password.isBlank()) put("password", "Escribe tu contraseña")
        }
        if (localErrors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = localErrors) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = authRepository.login(email, state.password)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }

                is ApiResult.Error -> _uiState.update {
                    if (result.code == 422) {
                        it.copy(isLoading = false, fieldErrors = result.fieldErrors.mapValues { (_, msgs) -> msgs.first() })
                    } else {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                LoginViewModel(app.container.authRepository)
            }
        }
    }
}
