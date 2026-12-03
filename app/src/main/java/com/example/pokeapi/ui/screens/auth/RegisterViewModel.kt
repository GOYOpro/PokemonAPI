package com.example.pokeapi.ui.screens.auth

import android.util.Patterns
import androidx.core.text.buildSpannedString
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

val Region = listOf("Kanto", "jotho", "Hoeen", "Sinnoh", "Unova", "Kalos", "Alola")

data class RegisterUistate(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoadig: Boolean = false,
    val errorMenssage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegister: Boolean = false
)

class RegisterViewModel (private val authRepository: AuthRepository): ViewModel()
{
    private val _uiState = MutableStateFlow(RegisterUistate())
    val uiSatet: StateFlow<RegisterUistate> = _uiState.asStateFlow()

    fun onNameChange(name : String) =
        _uiState.update {
             it.copy(name = name, fieldErrors = it.fieldErrors - "name", errorMenssage = null)
        }

    fun onEmailChange(email: String) =
        _uiState.update{
             it.copy(email = email, fieldErrors = it.fieldErrors - "email", errorMenssage = null)
        }

    fun onRegioChange(region: String) =
        _uiState.update {it.copy(region = region, fieldErrors = it.fieldErrors - "region", errorMenssage = null)
        }

    fun onPasswordChange(password: String) =
        _uiState.update {it.copy(password = password, fieldErrors = it.fieldErrors - "password", errorMenssage = null)
        }

    fun onPasswordConfirmationChnge(passwodConfirmation: String) =
        _uiState.update { it.copy(passwordConfirmation = passwodConfirmation, fieldErrors = it.fieldErrors - "password confirmation", errorMenssage = null)
        }

    fun register()
    {
        val state = _uiState.value

        val name = state.name.trim()
        val email = state.email.trim()

        val errors = buildMap {
            if(name.isBlank()) put("name", "Campo vacio") else if(name.length > 255) put("name","Maximo de 255 caracteres")
            if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {put("email", "Escribe un correo valido")}
            if(state.password.isBlank()) { put("password", "Campo vacio")}
            if(state.password != state.passwordConfirmation){put("password_confirmation","No coincide")}
        }

        if(errors.isNotEmpty()){
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isLoadig = true, errorMenssage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val request = RegisterRequest(
                name = name,
                email = email,
                password = state.password,
                passwordConfirmation = state.passwordConfirmation,
                region = state.region
            )

            when(val result = authRepository.register(request)){
                is ApiResult.Success -> _uiState.update { it.copy(isLoadig = false, isRegister = true) }
                is ApiResult.Error -> _uiState.update {
                    val errors = result.fieldErrors.mapValues { (_, msgs) -> msgs.first() }
                    it.copy(
                        isLoadig = false,
                        fieldErrors = errors,
                        errorMenssage  = if (errors.isEmpty()) result.message else null,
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
