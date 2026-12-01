package com.example.pokeapi.data.repository

import com.example.pokeapi.data.ApiResult
import com.example.pokeapi.data.local.TokenManager
import com.example.pokeapi.data.remote.PokeApiService
import com.example.pokeapi.data.remote.dto.AuthResponse
import com.example.pokeapi.data.remote.dto.LoginRequest
import com.example.pokeapi.data.remote.dto.RegisterRequest
import com.example.pokeapi.data.remote.dto.TrainerDto
import com.example.pokeapi.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {

    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> =
        saveSession(safeApiCall { api.login(LoginRequest(email, password)) })

    suspend fun register(request: RegisterRequest): ApiResult<TrainerDto> =
        saveSession(safeApiCall { api.register(request) })

    suspend fun logout() {
        safeApiCall { api.logout() }
        tokenManager.clear()
    }

    private suspend fun saveSession(result: ApiResult<AuthResponse>): ApiResult<TrainerDto> {
        if (result is ApiResult.Success) tokenManager.save(result.data.accessToken, result.data.trainer.id)
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }
}
